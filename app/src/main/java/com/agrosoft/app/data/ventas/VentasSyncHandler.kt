package com.agrosoft.app.data.ventas

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.notifications.SyncNotifier
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome
import com.agrosoft.app.core.sync.toOutcome
import com.agrosoft.app.data.actividades.SyncState
import java.time.Instant

/**
 * Envía al servidor las ventas que el técnico registró sin internet.
 *
 * - Sin red o con error del servidor (5xx): se detiene y se reintenta.
 * - Si el servidor la rechaza (4xx, por ejemplo falta de stock en la cosecha): no se pierde nada. Queda en el
 *   teléfono como rechazada, con el motivo, y se avisa al técnico.
 * - El backend no tiene clave de idempotencia: si un intento anterior pudo llegar sin saberse, antes de
 *   reenviar se busca si el servidor ya la tiene.
 * - Factura y QR solo existen cuando el servidor confirma la venta.
 */
class VentasSyncHandler(
    private val api: VentasApi,
    private val dao: VentasDao,
    private val caller: ApiCaller,
    private val notifier: SyncNotifier,
) : SyncHandler {

    override val module = VentasRepository.MODULE

    override suspend fun send(entry: OutboxEntity): SyncOutcome {
        if (entry.operation != VentasRepository.OP_CREATE) {
            return SyncOutcome.Rejected("Operación desconocida: ${entry.operation}")
        }
        val localId = entry.localId ?: return SyncOutcome.Rejected(MSG_NO_TARGET)
        val local = dao.get(localId).firstOrNull() ?: return SyncOutcome.Success // la descartó el usuario

        val dto = (if (entry.attempts > 0) findAlreadyCreated(local) else null)
            ?: when (val r = caller.call { api.crear(VentasRepository.bodyOf(local)) }) {
                is ApiResult.Success -> r.value
                is ApiResult.Failure -> return r.error.toOutcome { message -> reject(localId, local, message) }
            }

        dao.replaceLocal(localId, VentasRepository.rowsOf(dto))
        return SyncOutcome.Success
    }

    /** Un intento anterior pudo llegar al servidor sin que se supiera: se busca antes de duplicarla. */
    private suspend fun findAlreadyCreated(local: VentaEntity): VentaDto? {
        val list = (caller.call { api.ventas() } as? ApiResult.Success)?.value ?: return null
        val known = dao.synced().map { it.id }.toSet()
        val sentAt = runCatching { Instant.parse(local.fecha) }.getOrNull() ?: return null
        return list.firstOrNull { dto ->
            dto.id !in known && dto.clienteId == local.clienteId &&
                runCatching { Instant.parse(dto.fecha) }.getOrNull() == sentAt
        }
    }

    private suspend fun reject(localId: Long, local: VentaEntity, message: String): SyncOutcome {
        dao.upsert(dao.get(localId).map { it.copy(syncState = SyncState.REJECTED.name, syncError = message) })
        notifier.rejected(local.cliente, message)
        return SyncOutcome.Rejected(message)
    }

    private companion object {
        const val MSG_NO_TARGET = "La operación no indica la venta."
    }
}
