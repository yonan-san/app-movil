package com.agrosoft.app.data.notificaciones

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiError
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxEntity
import com.agrosoft.app.core.sync.SyncHandler
import com.agrosoft.app.core.sync.SyncOutcome
import com.agrosoft.app.core.sync.toOutcome

/**
 * Avisa al servidor de las notificaciones que el técnico leyó sin internet. Marcar como leída se puede repetir
 * sin riesgo, así que no hace falta buscar antes. Si la notificación ya no existe (404) se da por enviada.
 */
class NotificacionesSyncHandler(
    private val api: NotificacionesApi,
    private val dao: NotificacionesDao,
    private val caller: ApiCaller,
) : SyncHandler {

    override val module = NotificacionesRepository.MODULE

    override suspend fun send(entry: OutboxEntity): SyncOutcome {
        if (entry.operation != NotificacionesRepository.OP_READ) {
            return SyncOutcome.Rejected("Operación desconocida: ${entry.operation}")
        }
        val id = entry.localId ?: return SyncOutcome.Rejected("Falta la notificación")
        return when (val r = caller.call { api.marcarLeida(id) }) {
            is ApiResult.Success -> {
                dao.confirmReadAndCount(id, entry.userId)
                SyncOutcome.Success
            }
            is ApiResult.Failure -> {
                val error = r.error
                if (error is ApiError.Http && error.status == HTTP_NOT_FOUND) {
                    dao.delete(id)
                    SyncOutcome.Success
                } else {
                    error.toOutcome { message ->
                        // Sigue leída en el teléfono; deja de estar pendiente para que la descarga la actualice.
                        dao.confirmRead(id)
                        SyncOutcome.Rejected(message)
                    }
                }
            }
        }
    }

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}
