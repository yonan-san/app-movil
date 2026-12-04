package com.agrosoft.app.data.territorio

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.sync.OutboxDao
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome
import com.agrosoft.app.core.sync.toOutcome
import com.agrosoft.app.data.actividades.ActividadesDao
import com.agrosoft.app.data.actividades.ActividadesRepository
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.fitosanitario.ContingenciasDao
import com.agrosoft.app.data.fitosanitario.FitosanitarioRepository

/**
 * Envía al servidor los cultivos que el técnico registró sin internet.
 *
 * - Sin red o con error del servidor (5xx): se detiene y se reintenta.
 * - Si el servidor lo rechaza (4xx): no se pierde nada. Queda en el teléfono como rechazado, con el motivo.
 * - El backend no tiene clave de idempotencia: si un intento anterior pudo llegar sin saberse, antes de
 *   reenviar se busca si el servidor ya lo tiene.
 * - Al recibir el id real, lo que se registró sobre el cultivo mientras era local (actividades,
 *   contingencias) pasa a apuntar a él.
 */
class TerritorioSyncHandler(
    private val api: TerritorioApi,
    private val dao: TerritorioDao,
    private val actividadesDao: ActividadesDao,
    private val contingenciasDao: ContingenciasDao,
    private val outboxDao: OutboxDao,
    private val caller: ApiCaller,
    private val notifier: SyncNotifier,
) : SyncHandler {

    override val module = TerritorioRepository.MODULE

    override suspend fun send(entry: OutboxEntity): SyncOutcome {
        if (entry.operation != TerritorioRepository.OP_CREATE_CULTIVO) {
            return SyncOutcome.Rejected("Operación desconocida: ${entry.operation}")
        }
        val localId = entry.localId ?: return SyncOutcome.Rejected(MSG_NO_TARGET)
        val local = dao.getCultivo(localId) ?: return SyncOutcome.Success // lo descartó el usuario

        val dto = (if (entry.attempts > 0) findAlreadyCreated(local) else null)
            ?: when (val r = caller.call { api.crearCultivo(TerritorioRepository.bodyOf(local)) }) {
                is ApiResult.Success -> r.value
                is ApiResult.Failure -> return r.error.toOutcome { message -> reject(local, message) }
            }

        val confirmed = CultivoEntity(
            id = dto.id,
            nombre = dto.nombreCultivo,
            tipo = dto.tipoCultivo.orEmpty(),
            descripcion = dto.descripcion.orEmpty(),
            loteId = dto.loteId,
            subloteId = dto.subloteId,
            encargadoId = dto.encargadoId,
            fechaSiembra = dto.fechaSiembra,
            fechaFinalizacion = dto.fechaFinalizacion,
            costoTotal = dto.costoTotal.asDouble(),
            estado = dto.estado.orEmpty(),
        )
        dao.replaceLocalCultivo(localId, confirmed)
        remapDependents(entry.userId, localId, dto.id)
        return SyncOutcome.Success
    }

    /** Un intento anterior pudo llegar al servidor sin que se supiera: se busca antes de duplicarlo. */
    private suspend fun findAlreadyCreated(local: CultivoEntity): CultivoDto? {
        val list = (caller.call { api.cultivos() } as? ApiResult.Success)?.value ?: return null
        val known = dao.syncedCultivoIds().toSet()
        return list.firstOrNull {
            it.id !in known && it.nombreCultivo == local.nombre && it.loteId == local.loteId &&
                it.subloteId == local.subloteId && it.fechaSiembra?.take(DATE_LENGTH) == local.fechaSiembra
        }
    }

    /** Actividades y contingencias hechas sobre el cultivo local (y sus envíos en cola) pasan al id real. */
    private suspend fun remapDependents(userId: Int, oldId: Long, newId: Long) {
        actividadesDao.remapCultivo(oldId, newId)
        contingenciasDao.remapCultivo(oldId, newId)
        // El número termina siempre en `,` o `}`; así `-12` no toca `-123`.
        for (module in listOf(ActividadesRepository.MODULE, FitosanitarioRepository.MODULE)) {
            for (end in listOf(",", "}")) {
                outboxDao.rewritePayload(userId, module, "\"cultivoId\":$oldId$end", "\"cultivoId\":$newId$end")
            }
        }
    }

    private suspend fun reject(local: CultivoEntity, message: String): SyncOutcome {
        dao.upsertCultivo(local.copy(syncState = SyncState.REJECTED.name, syncError = message))
        notifier.rejected(local.nombre, message)
        return SyncOutcome.Rejected(message)
    }

    private companion object {
        const val MSG_NO_TARGET = "La operación no indica el cultivo."
        const val DATE_LENGTH = 10
    }
}
