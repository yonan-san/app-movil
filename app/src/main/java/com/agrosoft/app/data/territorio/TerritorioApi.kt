package com.agrosoft.app.data.territorio

import retrofit2.http.GET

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

    @GET("usuarios")
    suspend fun usuarios(): List<ResponsableDto>
}
