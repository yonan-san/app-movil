package com.agrosoft.app.data.notificaciones

import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

/** Notificaciones del usuario autenticado: solo piden token (no hay permiso de módulo). */
interface NotificacionesApi {
    @GET("notificaciones")
    suspend fun listar(@Query("limite") limite: Int = LIMITE): List<NotificacionDto>

    @GET("notificaciones/conteo")
    suspend fun conteo(): ConteoDto

    @PATCH("notificaciones/{id}/leida")
    suspend fun marcarLeida(@Path("id") id: Long): NotificacionDto

    companion object {
        const val LIMITE = 50
    }
}
