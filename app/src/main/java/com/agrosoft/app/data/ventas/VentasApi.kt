package com.agrosoft.app.data.ventas

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Ventas del cultivo. Ver ventas y clientes exige `ventas.ver`, vender `ventas.crear`; las cosechas
 * (`/lotes-produccion`) exigen `produccion.ver`.
 */
interface VentasApi {
    @GET("ventas")
    suspend fun ventas(): List<VentaDto>

    @POST("ventas")
    suspend fun crear(@Body body: CrearVentaBody): VentaDto

    @GET("clientes")
    suspend fun clientes(): List<ClienteDto>

    @GET("lotes-produccion")
    suspend fun cosechas(): List<CosechaDto>
}
