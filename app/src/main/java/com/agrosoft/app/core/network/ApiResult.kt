package com.agrosoft.app.core.network

/** Error de una llamada al backend, ya clasificado para que cada pantalla decida qué mostrar. */
sealed interface ApiError {
    /** El teléfono no tiene conexión a internet. */
    data object Network : ApiError

    /** Hay conexión, pero el servidor no responde o respondió con un error interno (5xx). */
    data class Server(val status: Int? = null) : ApiError

    /** Respuesta 4xx del backend con su mensaje (`message` puede venir como cadena o arreglo). */
    data class Http(val status: Int, val message: String) : ApiError
}

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}
