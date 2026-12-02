package com.agrosoft.app.core.sync

/** Qué pasó al recorrer la cola de un usuario. */
enum class SyncResult {
    /** No queda nada por enviar (puede haber operaciones con error). */
    DONE,

    /** Se detuvo por falta de red o error del servidor: hay que reintentar. */
    RETRY,

    /** El token venció: hay que iniciar sesión de nuevo. */
    UNAUTHORIZED,
}

/**
 * Recorre la cola de un usuario en el orden en que se hicieron las operaciones.
 * Una operación rechazada queda con error y sigue la siguiente; sin red o con error de
 * servidor se detiene para no cambiar el orden.
 */
class SyncEngine(
    private val dao: OutboxDao,
    handlers: List<SyncHandler>,
) {
    private val handlers = handlers.associateBy { it.module }

    suspend fun run(userId: Int): SyncResult {
        var lastId = 0L
        while (true) {
            val entry = dao.nextPending(userId, lastId) ?: return SyncResult.DONE
            lastId = entry.id
            val handler = handlers[entry.module]
            if (handler == null) {
                dao.markError(entry.id, "Módulo sin envío: ${entry.module}")
                continue
            }
            when (val outcome = handler.send(entry)) {
                SyncOutcome.Success -> dao.delete(entry.id)
                SyncOutcome.RetryLater -> {
                    dao.recordAttempt(entry.id, null)
                    return SyncResult.RETRY
                }
                is SyncOutcome.Rejected -> dao.markError(entry.id, outcome.message)
                SyncOutcome.Unauthorized -> return SyncResult.UNAUTHORIZED
            }
        }
    }
}
