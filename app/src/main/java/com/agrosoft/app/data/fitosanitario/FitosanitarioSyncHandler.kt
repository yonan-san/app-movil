package com.agrosoft.app.data.fitosanitario

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome
import com.agrosoft.app.core.sync.toOutcome
import com.agrosoft.app.data.actividades.EvidenceFiles
import com.agrosoft.app.data.actividades.SyncState
import com.agrosoft.app.data.actividades.decodeNames

/**
 * Envía al servidor las contingencias que el técnico registró sin internet.
 *
 * - Sin red o con error del servidor (5xx): se detiene y se reintenta.
 * - Si el servidor la rechaza (4xx): no se pierde nada. Queda en el teléfono marcada como rechazada, con
 *   el motivo, y se avisa al técnico para que la reenvíe o la descarte.
 * - El backend no tiene clave de idempotencia: si un intento anterior pudo llegar sin saberse, antes de
 *   reenviar se busca si el servidor ya la tiene.
 */
class FitosanitarioSyncHandler(
    private val api: FitosanitarioApi,
    private val dao: ContingenciasDao,
    private val files: EvidenceFiles,
    private val caller: ApiCaller,
    private val notifier: SyncNotifier,
) : SyncHandler {

    override val module = FitosanitarioRepository.MODULE

    override suspend fun send(entry: OutboxEntity): SyncOutcome {
        if (entry.operation != FitosanitarioRepository.OP_CREATE) {
            return SyncOutcome.Rejected("Operación desconocida: ${entry.operation}")
        }
        val localId = entry.localId ?: return SyncOutcome.Rejected(MSG_NO_TARGET)
        val local = dao.get(localId) ?: return SyncOutcome.Success // la descartó el usuario

        val names = decodeNames(local.fotos)
        val images = names.mapNotNull(files::readDataUrl)
        if (images.size != names.size) return reject(local, MSG_MISSING_PHOTO)

        val dto = (if (entry.attempts > 0) findAlreadyCreated(local) else null)
            ?: when (val r = caller.call { api.crear(bodyOf(local).copy(evidencias = images.ifEmpty { null })) }) {
                is ApiResult.Success -> r.value
                is ApiResult.Failure -> return r.error.toOutcome { message -> reject(local, message) }
            }

        // Las fotos ya están en el teléfono: la contingencia confirmada las conserva.
        dao.replaceLocal(localId, dto.toEntity(fotos = local.fotos, fallbackCultivoId = local.cultivoId).copy(
            cultivo = dto.cultivo ?: local.cultivo,
            unidad = dto.unidad ?: local.unidad,
            lote = if (dto.lote == null) local.lote else listOfNotNull(dto.lote, dto.sublote).joinToString(" · "),
        ))
        return SyncOutcome.Success
    }

    /** Un intento anterior pudo llegar al servidor sin que se supiera: se busca antes de duplicarla. */
    private suspend fun findAlreadyCreated(local: ContingenciaEntity): ContingenciaDto? {
        val list = (caller.call { api.contingencias() } as? ApiResult.Success)?.value ?: return null
        val known = dao.synced().map { it.id }.toSet()
        return list.firstOrNull {
            it.id !in known && it.nombre == local.epa && it.cultivoId == local.cultivoId &&
                it.descripcion == local.descripcion
        }
    }

    private suspend fun reject(local: ContingenciaEntity, message: String): SyncOutcome {
        dao.upsert(local.copy(syncState = SyncState.REJECTED.name, syncError = message))
        notifier.rejected(local.epa, message)
        return SyncOutcome.Rejected(message)
    }

    private companion object {
        const val MSG_NO_TARGET = "La operación no indica la contingencia."
        const val MSG_MISSING_PHOTO = "Falta una de las fotos guardadas en el teléfono."
    }
}
