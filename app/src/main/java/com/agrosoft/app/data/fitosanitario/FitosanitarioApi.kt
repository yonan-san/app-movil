package com.agrosoft.app.data.fitosanitario

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Contingencias. Ver: `fitosanitario.ver`; registrar: `fitosanitario.crear`. */
interface FitosanitarioApi {
    @GET("contingencias")
    suspend fun contingencias(): List<ContingenciaDto>

    @GET("contingencias/{id}")
    suspend fun contingencia(@Path("id") id: Long): ContingenciaDto

    @POST("contingencias")
    suspend fun crear(@Body body: CrearContingenciaBody): ContingenciaDto
}
