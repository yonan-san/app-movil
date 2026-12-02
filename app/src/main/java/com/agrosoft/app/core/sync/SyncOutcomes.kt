package com.agrosoft.app.core.sync

import com.agrosoft.app.core.network.ApiError

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_TIMEOUT = 408
private const val HTTP_TOO_MANY = 429
private const val MSG_GENERIC = "El servidor rechazó el cambio."

/**
 * Traduce un fallo de una llamada a lo que debe hacer la cola: sin red o con error del servidor se
 * reintenta, un 401 pide iniciar sesión y cualquier otro 4xx es un rechazo que decide [onRejected].
 */
suspend fun ApiError.toOutcome(onRejected: suspend (String) -> SyncOutcome): SyncOutcome = when (this) {
    ApiError.Network, is ApiError.Server -> SyncOutcome.RetryLater
    is ApiError.Http -> when (status) {
        HTTP_UNAUTHORIZED -> SyncOutcome.Unauthorized
        HTTP_TIMEOUT, HTTP_TOO_MANY -> SyncOutcome.RetryLater
        else -> onRejected(message.ifBlank { MSG_GENERIC })
    }
}
