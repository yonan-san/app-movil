package com.agrosoft.app.data.territorio

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Lecturas de Territorio. Todas exigen `territorio.ver` (los usuarios solo el token). */
interface TerritorioApi {
    @GET("unidades-productivas")
    suspend fun unidades(): List<UnidadDto>

    @GET("lotes")
    suspend fun lotes(): List<LoteDto>

    @GET("sublotes")
    suspend fun sublotes(): List<SubloteDto>

    @GET("cultivos")
    suspend fun cultivos(): List<CultivoDto>

    /** Registrar un cultivo exige `territorio.crear`. */
    @POST("cultivos")
    suspend fun crearCultivo(@Body body: CrearCultivoBody): CultivoDto

    @GET("usuarios")
    suspend fun usuarios(): List<ResponsableDto>
}
