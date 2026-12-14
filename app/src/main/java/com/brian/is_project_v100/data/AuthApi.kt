package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class MobileLoginRequest(val login: String, val password: String)
data class ChangePasswordRequest(val passwordActual: String, val passwordNueva: String)

interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: MobileLoginRequest): Response<MobileSessionResponse>
    @GET("api/v1/auth/session")
    suspend fun session(@Header("Authorization") authorization: String): Response<MobileSessionResponse>
    @POST("api/v1/auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<Unit>
    @POST("api/v1/auth/logout")
    suspend fun logout(@Header("Authorization") authorization: String): Response<Unit>
}
