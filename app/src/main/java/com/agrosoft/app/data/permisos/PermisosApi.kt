package com.agrosoft.app.data.permisos

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Header

@Serializable
data class PermisosResponse(
    val rol: String? = null,
    val permisos: List<String> = emptyList(),
)

interface PermisosApi {
    /**
     * `GET /permisos/mios`. Recibe el encabezado completo porque en el login se llama
     * antes de guardar el token: si el rol no es válido, el token nunca se guarda.
     */
    @GET("permisos/mios")
    suspend fun mine(@Header("Authorization") authorization: String): PermisosResponse
}
