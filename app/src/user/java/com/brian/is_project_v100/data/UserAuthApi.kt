package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginUserRequest(val correo: String, val password: String)

data class LoginUserResponse(
    val token: String,
    val nombre: String,
    val estadoMoto: String
)

data class RegistroUserRequest(
    val nombre: String,
    val boleta: String,
    val correo: String,
    val password: String
)

data class RegistroUserResponse(val verificacionRequerida: Boolean?)

data class VerificarCorreoRequest(val correo: String, val codigo: String)

/** Trae token, nombre y estadoMoto si la cuenta quedó activa, o solo estadoCuenta si quedó en revisión. */
data class VerificarCorreoResponse(
    val token: String?,
    val nombre: String?,
    val estadoMoto: String?,
    val estadoCuenta: String?
)

data class CorreoRequest(val correo: String)

data class ConfirmarRecuperacionRequest(
    val correo: String,
    val codigo: String,
    val passwordNueva: String
)

interface UserAuthApi {
    @POST("api/v1/user/auth/login")
    suspend fun login(@Body request: LoginUserRequest): Response<LoginUserResponse>

    @POST("api/v1/user/auth/registro")
    suspend fun registro(@Body request: RegistroUserRequest): Response<RegistroUserResponse>

    @POST("api/v1/user/auth/verificar")
    suspend fun verificar(@Body request: VerificarCorreoRequest): Response<VerificarCorreoResponse>

    @POST("api/v1/user/auth/verificar/reenviar")
    suspend fun reenviarVerificacion(@Body request: CorreoRequest): Response<Unit>

    @POST("api/v1/user/auth/recuperar")
    suspend fun recuperar(@Body request: CorreoRequest): Response<Unit>

    @POST("api/v1/user/auth/recuperar/confirmar")
    suspend fun confirmarRecuperacion(@Body request: ConfirmarRecuperacionRequest): Response<Unit>
}
