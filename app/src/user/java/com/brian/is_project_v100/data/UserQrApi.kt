package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

data class QrResponse(
    val token: String,
    val expiraEn: String,
    val segundosVigencia: Int,
    val nombre: String,
    val correo: String,
    val placa: String
)

interface UserQrApi {
    @GET("api/v1/user/qr")
    suspend fun generarQr(
        @Header("Authorization") autorizacion: String
    ): Response<QrResponse>
}
