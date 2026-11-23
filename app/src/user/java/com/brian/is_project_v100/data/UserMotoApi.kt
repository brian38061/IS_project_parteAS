package com.brian.is_project_v100.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class RegistroMotoResponse(val estadoMoto: String)

data class MotoResponse(
    val placa: String,
    val marca: String,
    val modelo: String,
    val color: String,
    val estado: String,
    val motivoRechazo: String?
)

interface UserMotoApi {
    @Multipart
    @POST("api/v1/user/moto")
    suspend fun registrarMoto(
        @Header("Authorization") autorizacion: String,
        @Part("placa") placa: RequestBody,
        @Part("marca") marca: RequestBody,
        @Part("modelo") modelo: RequestBody,
        @Part("color") color: RequestBody,
        @Part foto: MultipartBody.Part,
        @Part tarjeta: MultipartBody.Part
    ): Response<RegistroMotoResponse>

    @GET("api/v1/user/moto")
    suspend fun consultarMoto(
        @Header("Authorization") autorizacion: String
    ): Response<MotoResponse>

    @DELETE("api/v1/user/moto")
    suspend fun darDeBaja(
        @Header("Authorization") autorizacion: String
    ): Response<Unit>
}
