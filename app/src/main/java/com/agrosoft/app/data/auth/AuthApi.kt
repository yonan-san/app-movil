package com.agrosoft.app.data.auth

import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): MessageResponse

    @POST("auth/verificar-correo")
    suspend fun verifyEmail(@Body body: VerifyRequest): MessageResponse

    @POST("auth/reenviar-codigo")
    suspend fun resendCode(@Body body: ResendRequest): MessageResponse

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): MessageResponse
}
