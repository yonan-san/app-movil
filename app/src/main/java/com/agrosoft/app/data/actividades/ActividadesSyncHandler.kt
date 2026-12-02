package com.agrosoft.app.data.actividades

import com.agrosoft.app.core.network.AgrosoftJson
import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.sync.OutboxDao
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome

/**
 * Envía al servidor lo que el técnico hizo sin internet, en el orden en que lo hizo (crear o editar y,
 * después, completar y evidencias).
 *
 * - Sin red o con error del servidor (5xx): se detiene y se reintenta.
 * - Si el servidor rechaza una edición o un cierre (4xx): no se pierde nada. La actividad vuelve a la
 *   última versión que el servidor confirmó, queda marcada como rechazada con el motivo y se avisa al técnico.
 * - Una creación rechazada se conserva en el teléfono para corregirla o descartarla.
 * - El backend no tiene clave de idempotencia: si una creación ya se intentó y no se supo el resultado,
 *   antes de reenviarla se busca si el servidor ya la tiene.
 */
class ActividadesSyncHandler(
    private val api: ActividadesApi,
    private val dao: ActividadesDao,
    private val outboxDao: OutboxDao,
    private val files: EvidenceFiles,
    private val caller: ApiCaller,
    private val notifier: SyncNotifier,
) : SyncHandler {

    override val module = ActividadesRepository.MODULE

    override suspend fun send(entry: OutboxEntity): SyncOutcome = when (entry.operation) {
        ActividadesRepository.OP_CREATE -> create(entry)
        ActividadesRepository.OP_UPDATE -> update(entry)
        ActividadesRepository.OP_COMPLETE -> complete(entry)
        ActividadesRepository.OP_EVIDENCE -> evidence(entry)
        else -> SyncOutcome.Rejected("Operación desconocida: ${entry.operation}")
    }

    // --- Crear ---

    private suspend fun create(entry: OutboxEntity): SyncOutcome {
        val localId = entry.localId ?: return SyncOutcome.Rejected(MSG_NO_TARGET)
        val local = dao.get(localId) ?: return SyncOutcome.Success // la descartó el usuario
        val body = AgrosoftJson.decodeFromString(CrearActividadBody.serializer(), entry.payload)

        val dto = (if (entry.attempts > 0) findAlreadyCreated(entry.userId, body) else null)
            ?: when (val r = caller.call { api.crear(body) }) {
                is ApiResult.Success -> r.value
                is ApiResult.Failure -> return outcomeOf(r.error) { message ->
                    dao.upsert(local.copy(syncState = SyncState.REJECTED.name, syncError = message))
                    notifier.rejected(local.nombre, message)
                    SyncOutcome.Rejected(message)
                }
            }

        dao.remapId(localId, dto.id)
        outboxDao.remapLocalId(entry.userId, module, localId, dto.id)
        // La respuesta de crear no trae los responsables: se conservan los que el técnico eligió.
        settle(entry, dto, fallbackResponsables = local.responsables)
        return SyncOutcome.Success
    }

    /** Un intento anterior pudo llegar al servidor sin que se supiera: se busca la actividad antes de duplicarla. */
    private suspend fun findAlreadyCreated(userId: Int, body: CrearActividadBody): ActividadDto? {
        val list = (caller.call { api.actividades() } as? ApiResult.Success)?.value ?: return null
        val known = dao.syncedIds().toSet()
        return list.firstOrNull {
            it.creadoPorUsuarioId == userId.toLong() && it.nombre == body.nombre &&
                it.cultivoId == body.cultivoId && it.id !in known
        }
    }

    // --- Editar ---

    private suspend fun update(entry: OutboxEntity): SyncOutcome {
        val id = entry.localId?.takeIf { it > 0 } ?: return SyncOutcome.Rejected(MSG_DEPENDS)
        val body = AgrosoftJson.decodeFromString(ActualizarActividadBody.serializer(), entry.payload)
        return when (val r = caller.call { api.actualizar(id, body) }) {
            is ApiResult.Success -> {
                settle(entry, r.value)
                SyncOutcome.Success
            }
            is ApiResult.Failure -> outcomeOf(r.error) { message ->
                revertToServerVersion(id, message)
                SyncOutcome.Success
            }
        }
    }

    // --- Completar ---

    private suspend fun complete(entry: OutboxEntity): SyncOutcome {
        val id = entry.localId?.takeIf { it > 0 } ?: return SyncOutcome.Rejected(MSG_DEPENDS)
        return when (val r = caller.call { api.completar(id, CompletarBody()) }) {
            is ApiResult.Success -> {
                settle(entry, r.value)
                SyncOutcome.Success
            }
            is ApiResult.Failure -> outcomeOf(r.error) { message ->
                if (message.contains(ALREADY_COMPLETED, ignoreCase = true)) {
                    // Un intento anterior sí llegó al servidor: ya está completada, no hay nada más que hacer.
                    markCompletedLocally(entry, id)
                } else {
                    revertToServerVersion(id, message)
                }
                SyncOutcome.Success
            }
        }
    }

    // --- Evidencias ---

    private suspend fun evidence(entry: OutboxEntity): SyncOutcome {
        val activityId = entry.localId?.takeIf { it > 0 } ?: return SyncOutcome.Rejected(MSG_DEPENDS)
        val payload = AgrosoftJson.decodeFromString(EvidenciaPayload.serializer(), entry.payload)
        val local = dao.getEvidence(payload.evidenciaId) ?: return SyncOutcome.Success // la descartó el usuario

        val images = payload.fotos.mapNotNull(files::readDataUrl)
        if (images.size != payload.fotos.size) return rejectEvidence(local, activityId, MSG_MISSING_PHOTO)

        val dto = (if (entry.attempts > 0) findAlreadySent(activityId, payload) else null)
            ?: when (val r = caller.call { api.crearEvidencia(activityId, EvidenciaBody(payload.descripcion, images.ifEmpty { null })) }) {
                is ApiResult.Success -> r.value
                is ApiResult.Failure -> return outcomeOf(r.error) { message ->
                    rejectEvidence(local, activityId, message)
                }
            }

        dao.deleteEvidence(local.id)
        dao.upsertEvidence(
            local.copy(
                id = dto.id,
                actividadId = activityId,
                fecha = dto.createdAt,
                syncState = SyncState.SYNCED.name,
                syncError = null,
                ownerId = null,
            )
        )
        return SyncOutcome.Success
    }

    private suspend fun findAlreadySent(activityId: Long, payload: EvidenciaPayload): EvidenciaDto? {
        val list = (caller.call { api.evidencias(activityId) } as? ApiResult.Success)?.value ?: return null
        val known = dao.evidencesOf(activityId).map { it.id }.toSet()
        return list.firstOrNull {
            it.id !in known && it.descripcion == payload.descripcion && it.imagenes.size == payload.fotos.size
        }
    }

    private suspend fun rejectEvidence(local: EvidenciaEntity, activityId: Long, message: String): SyncOutcome {
        dao.upsertEvidence(local.copy(syncState = SyncState.REJECTED.name, syncError = message))
        notifier.rejected(dao.get(activityId)?.nombre.orEmpty(), message)
        return SyncOutcome.Success
    }

    // --- Comunes ---

    /** El servidor aceptó la operación: la actividad toma sus datos, salvo que aún esperen otras operaciones. */
    private suspend fun settle(entry: OutboxEntity, dto: ActividadDto, fallbackResponsables: String? = null) {
        val current = dao.get(dto.id) ?: return
        val server = dto.toEntity().let {
            if (dto.responsables.isEmpty() && fallbackResponsables != null) it.copy(responsables = fallbackResponsables) else it
        }
        val others = outboxDao.countOthers(entry.userId, module, dto.id, entry.id, ActividadesRepository.OP_EVIDENCE)
        if (others == 0) {
            dao.upsert(server)
        } else {
            // Siguen en cola más cambios: se conserva lo que el técnico ve y se actualiza la versión confirmada.
            dao.upsert(current.copy(base = server.asBaseJson()))
        }
    }

    private suspend fun markCompletedLocally(entry: OutboxEntity, id: Long) {
        val current = dao.get(id) ?: return
        val others = outboxDao.countOthers(entry.userId, module, id, entry.id, ActividadesRepository.OP_EVIDENCE)
        val done = current.copy(estado = ActividadEstado.COMPLETADA)
        dao.upsert(
            if (others == 0) done.copy(syncState = SyncState.SYNCED.name, syncError = null, base = null, ownerId = null)
            else done.copy(base = done.asBaseJson())
        )
    }

    /** El servidor rechazó el cambio: la actividad vuelve a su estado anterior, con el motivo a la vista, y se avisa. */
    private suspend fun revertToServerVersion(id: Long, message: String) {
        val current = dao.get(id) ?: return
        val base = baseFrom(current.base) ?: current
        dao.upsert(
            base.copy(
                syncState = SyncState.REJECTED.name,
                syncError = message,
                base = current.base,
                ownerId = current.ownerId,
            )
        )
        notifier.rejected(current.nombre, message)
    }

    /** Traduce un fallo de red o del servidor; [onRejected] decide qué hacer con un 4xx. */
    private suspend fun outcomeOf(error: ApiError, onRejected: suspend (String) -> SyncOutcome): SyncOutcome = when (error) {
        ApiError.Network, is ApiError.Server -> SyncOutcome.RetryLater
        is ApiError.Http -> when (error.status) {
            HTTP_UNAUTHORIZED -> SyncOutcome.Unauthorized
            HTTP_TIMEOUT, HTTP_TOO_MANY -> SyncOutcome.RetryLater
            else -> onRejected(error.message.ifBlank { MSG_GENERIC })
        }
    }

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_TIMEOUT = 408
        const val HTTP_TOO_MANY = 429
        const val ALREADY_COMPLETED = "ya está completada"
        const val MSG_GENERIC = "El servidor rechazó el cambio."
        const val MSG_NO_TARGET = "La operación no indica la actividad."
        const val MSG_DEPENDS = "Depende de una actividad que todavía no se creó en el servidor."
        const val MSG_MISSING_PHOTO = "Falta una de las fotos guardadas en el teléfono."
    }
}
