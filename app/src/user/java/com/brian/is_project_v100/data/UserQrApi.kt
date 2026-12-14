package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.GET

/** El QR es por usuario: `placas` son todas sus motos aprobadas (una o dos). */
data class QrResponse(
    val token: String,
    val expiraEn: String,
    val segundosVigencia: Int,
    val nombre: String,
    val correo: String,
    val placas: List<String>?
)

interface UserQrApi {
    @GET("api/v1/user/qr")
    suspend fun generarQr(): Response<QrResponse>
}
