package com.agrosoft.app.data.notificaciones

import com.agrosoft.app.core.network.ApiCaller
import com.agrosoft.app.core.network.ApiResult
import com.agrosoft.app.core.sync.OutboxRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Notificaciones del usuario. Room es la fuente de la pantalla: se ve sin internet lo de la última descarga.
 * Marcar como leída funciona sin internet: queda leída en el teléfono y se avisa al servidor por la cola.
 */
class NotificacionesRepository(
    private val api: NotificacionesApi,
    private val dao: NotificacionesDao,
    private val outbox: OutboxRepository,
    private val caller: ApiCaller,
    private val userId: () -> Int?,
) {

    fun observe(): Flow<List<NotificacionResumen>> {
        val uid = userId() ?: return flowOf(emptyList())
        return dao.observe(uid).map { rows -> rows.map { it.toResumen() } }
    }

    /** Hora (ms) de la última descarga de la lista de este usuario; nulo si nunca se ha descargado. */
    fun observeUpdatedAt(): Flow<Long?> {
        val uid = userId() ?: return flowOf(null)
        return dao.observeUpdatedAt(uid).map { it.firstOrNull() }
    }

    /** True si ya se descargó alguna vez la lista de este usuario. */
    suspend fun hasData(): Boolean = userId()?.let { dao.count(it) > 0 } ?: false

    /**
     * Número del menú inferior. Con internet sale de `GET /notificaciones/conteo` (menos las que ya se
     * leyeron sin avisar); sin internet, de las no leídas guardadas en Room.
     */
    fun observeBadge(online: Flow<Boolean>): Flow<Int> {
        val uid = userId() ?: return flowOf(0)
        return combine(
            online,
            dao.observeUnread(uid),
            dao.observeServerUnread(uid),
            dao.observePendingRead(uid),
        ) { isOnline, local, server, pending ->
            val fromServer = server.firstOrNull()
            if (isOnline && fromServer != null) (fromServer - pending).coerceAtLeast(0) else local
        }
    }

    /** Descarga la lista y el conteo; sin red o con error se conserva lo guardado. */
    suspend fun refresh(): ApiResult<Unit> {
        val uid = userId() ?: return ApiResult.Success(Unit)
        val list = when (val r = caller.call { api.listar() }) {
            is ApiResult.Success -> r.value
            is ApiResult.Failure -> return r
        }
        val unread = (caller.call { api.conteo() } as? ApiResult.Success)?.value?.noLeidas
        dao.replaceSynced(
            uid,
            list.map { NotificacionEntity(it.id, uid, it.titulo, it.mensaje, it.leida, it.tipo, it.fecha) },
            unread,
        )
        return ApiResult.Success(Unit)
    }

    /** Marca la notificación como leída en el teléfono y deja el aviso al servidor en la cola. */
    suspend fun markRead(id: Long) {
        val current = dao.get(id) ?: return
        if (current.leida || current.ownerId != userId()) return
        dao.markRead(id)
        outbox.enqueue(MODULE, OP_READ, "{}", id)
    }

    /** Al cerrar sesión se borra lo sincronizado; lo leído sin enviar nunca se toca. */
    suspend fun clearSynced() = dao.clearSynced()

    companion object {
        const val MODULE = "notificaciones"
        const val OP_READ = "MARK_READ"
    }
}
