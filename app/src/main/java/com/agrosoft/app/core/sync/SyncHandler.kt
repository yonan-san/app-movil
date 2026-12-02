package com.agrosoft.app.core.sync

/** Resultado de enviar una operación de la cola al servidor. */
sealed interface SyncOutcome {
    /** El servidor la aceptó: sale de la cola. */
    data object Success : SyncOutcome

    /** Sin red o error del servidor (5xx): se reintenta después y se detiene el resto de la cola. */
    data object RetryLater : SyncOutcome

    /** El servidor la rechazó (4xx): queda con error, visible para el usuario. */
    data class Rejected(val message: String) : SyncOutcome

    /** El token venció (401): se pide iniciar sesión de nuevo y no se pierde nada. */
    data object Unauthorized : SyncOutcome
}

/** Envía al servidor las operaciones de un módulo. Cada módulo registra el suyo en el contenedor. */
interface SyncHandler {
    /** Nombre del módulo; coincide con [OutboxEntity.module]. */
    val module: String
    suspend fun send(entry: OutboxEntity): SyncOutcome
}
