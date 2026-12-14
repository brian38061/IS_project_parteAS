package com.brian.is_project_v100.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

val CASETAS = listOf("Caseta Eje Central", "Caseta Wilfrido Massieu")
data class ValidarQrRequest(val token: String, val caseta: String)
data class MotoCaseta(
    val id: Long, val placa: String, val marca: String, val modelo: String, val color: String,
    val tipo: String, val scanId: String
)
data class ValidacionQr(val tipo: String, val nombre: String, val correo: String, val motos: List<MotoCaseta>?)
data class RegistroAcceso(
    val tipo: String, val caseta: String, val fechaHora: String, val nombre: String, val correo: String,
    val placa: String, val marca: String, val modelo: String, val color: String
)
data class IncidenciaRequest(val tipo: String, val descripcion: String, val caseta: String, val placa: String?)
data class ResumenHoy(val entradas: Int, val salidas: Int)

interface GuardApi {
    @POST("api/v1/guard/validar")
    suspend fun validar(@Body request: ValidarQrRequest): Response<ValidacionQr>
    @Multipart
    @POST("api/v1/guard/acceso")
    suspend fun registrarAcceso(
        @Header("Idempotency-Key") requestKey: String,
        @Part("scanId") scanId: RequestBody,
        @Part("caseta") caseta: RequestBody,
        @Part("motoId") motoId: RequestBody,
        @Part fotoMoto: MultipartBody.Part?,
        @Part fotoPlaca: MultipartBody.Part?
    ): Response<RegistroAcceso>
    @POST("api/v1/guard/incidencia")
    suspend fun levantarIncidencia(@Body request: IncidenciaRequest): Response<Unit>
    @GET("api/v1/guard/resumen-hoy")
    suspend fun resumenHoy(@Query("caseta") caseta: String): Response<ResumenHoy>
}
