package com.agrosoft.app.core.sync

import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Cola de pendientes del usuario con la sesión abierta. Los módulos guardan aquí lo que hacen
 * sin internet; el envío lo hace [SyncEngine] mediante WorkManager.
 */
class OutboxRepository(
    private val dao: OutboxDao,
    private val session: SessionManager,
    private val scheduler: SyncScheduler,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val userId: Int? get() = (session.state.value as? SessionState.LoggedIn)?.user?.id

    /** Cuántas operaciones del usuario faltan por sincronizar; 0 sin sesión. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val pendingCount: Flow<Int> = session.state.flatMapLatest { state ->
        val id = (state as? SessionState.LoggedIn)?.user?.id
        if (id == null) flowOf(0) else dao.observeCount(id)
    }

    /** Guarda la operación y pide enviarla. Devuelve false si no hay sesión abierta. */
    suspend fun enqueue(module: String, operation: String, payload: String, localId: Long? = null): Boolean {
        val id = userId ?: return false
        dao.insert(
            OutboxEntity(
                userId = id,
                module = module,
                operation = operation,
                localId = localId,
                payload = payload,
                createdAt = clock(),
            )
        )
        scheduler.requestSync()
        return true
    }

    /** El usuario pide reintentar las operaciones que el servidor rechazó. */
    suspend fun retryFailed() {
        val id = userId ?: return
        dao.retryErrors(id)
        scheduler.requestSync()
    }
}
