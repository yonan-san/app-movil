package com.agrosoft.app.data.actividades

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/** Actividades y evidencias. Ver: `actividades.ver`; crear: `actividades.crear`; el resto: `actividades.editar`. */
interface ActividadesApi {
    @GET("actividades")
    suspend fun actividades(): List<ActividadDto>

    @POST("actividades")
    suspend fun crear(@Body body: CrearActividadBody): ActividadDto

    @PATCH("actividades/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body body: ActualizarActividadBody): ActividadDto

    @POST("actividades/{id}/completar")
    suspend fun completar(@Path("id") id: Long, @Body body: CompletarBody): ActividadDto

    @GET("actividades/{id}/evidencias")
    suspend fun evidencias(@Path("id") id: Long): List<EvidenciaDto>

    @POST("actividades/{id}/evidencias")
    suspend fun crearEvidencia(@Path("id") id: Long, @Body body: EvidenciaBody): EvidenciaDto
}
