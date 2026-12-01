package com.agrosoft.app.core.network

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

/** Configuración de JSON compartida: los campos nulos se omiten porque el backend rechaza `null`. */
val AgrosoftJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

/** Cliente Retrofit con el token de la sesión en `Authorization` cuando existe. */
class ApiClient(baseUrl: String, tokenProvider: () -> String?) {

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            // No pisar el encabezado cuando una llamada trae su propio token (login).
            val token = tokenProvider()
            val withToken = if (token != null && request.header("Authorization") == null) {
                request.newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                request
            }
            chain.proceed(withToken)
        }
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttp)
        .addConverterFactory(AgrosoftJson.asConverterFactory("application/json".toMediaType()))
        .build()

    inline fun <reified T> create(): T = retrofit.create(T::class.java)

    private companion object {
        const val TIMEOUT_SECONDS = 15L
    }
}
