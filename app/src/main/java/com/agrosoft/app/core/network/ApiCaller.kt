package com.agrosoft.app.core.network

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import retrofit2.HttpException

/** Ejecuta llamadas de Retrofit y convierte sus fallos en [ApiError]. */
/** [onFailure] recibe la causa técnica de los fallos de red, para el registro de depuración. */
class ApiCaller(
    private val isOnline: () -> Boolean,
    private val onFailure: (Throwable) -> Unit = {},
) {

    suspend fun <T> call(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        ApiResult.Failure(httpError(e))
    } catch (e: IOException) {
        onFailure(e)
        // Sin red → "sin conexión"; con red pero sin respuesta → "servidor no disponible".
        ApiResult.Failure(if (isOnline()) ApiError.Server() else ApiError.Network)
    } catch (e: SerializationException) {
        onFailure(e)
        ApiResult.Failure(ApiError.Server())
    }

    private fun httpError(e: HttpException): ApiError {
        val status = e.code()
        if (status >= SERVER_ERROR_FROM) return ApiError.Server(status)
        val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        return ApiError.Http(status, extractMessage(body))
    }

    companion object {
        private const val SERVER_ERROR_FROM = 500

        /** Lee `message` del cuerpo de error de Nest: puede ser una cadena o un arreglo de cadenas. */
        fun extractMessage(body: String?): String {
            if (body.isNullOrBlank()) return ""
            val message = runCatching { (Json.parseToJsonElement(body) as? JsonObject)?.get("message") }.getOrNull()
            return when (message) {
                is JsonArray -> message.joinToString(". ") { (it as? JsonPrimitive)?.contentOrNull.orEmpty() }
                is JsonPrimitive -> message.contentOrNull.orEmpty()
                else -> ""
            }
        }
    }
}
