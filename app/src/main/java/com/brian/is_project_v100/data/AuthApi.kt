package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val numEmpleado: String, val password: String)
data class LoginResponse(val token: String, val nombre: String, val changePassword: Boolean)

data class ChangePasswordRequest(val passwordActual: String, val passwordNueva: String)

// change-password exige el token del guardia; lo agrega RetrofitInstance.
interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<Unit>
}
