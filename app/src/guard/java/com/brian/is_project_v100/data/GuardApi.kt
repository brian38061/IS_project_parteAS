package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Las dos casetas del sistema; los nombres deben ser idénticos a los del servidor. */
val CASETAS = listOf("Caseta Eje Central", "Caseta Wilfrido Massieu")

data class ValidarQrRequest(val token: String, val caseta: String)

/** Moto que el guardia puede confirmar en la ficha. */
data class MotoCaseta(
    val id: Long,
    val placa: String,
    val marca: String,
    val modelo: String,
    val color: String
)

/**
 * Lo que se registraría con el QR escaneado. `tipo` ∈ ENTRADA, SALIDA (lo decide el servidor).
 * ENTRADA: sus motos aprobadas (una o dos). SALIDA: solo la moto con la que entró.
 */
data class ValidacionQr(
    val tipo: String,
    val nombre: String,
    val correo: String,
    val motos: List<MotoCaseta>?
)

data class AccesoRequest(val token: String, val caseta: String, val motoId: Long)

/** Entrada o salida ya registrada; `fechaHora` es la hora del servidor (ISO-8601). */
data class RegistroAcceso(
    val tipo: String,
    val caseta: String,
    val fechaHora: String,
    val nombre: String,
    val correo: String,
    val placa: String,
    val marca: String,
    val modelo: String,
    val color: String
)

data class IncidenciaRequest(
    val tipo: String,
    val descripcion: String,
    val caseta: String,
    val placa: String?
)

data class ResumenHoy(val entradas: Int, val salidas: Int)

// El token del guardia lo agrega RetrofitInstance a todas las peticiones.
interface GuardApi {
    @POST("api/v1/guard/validar")
    suspend fun validar(@Body request: ValidarQrRequest): Response<ValidacionQr>

    @POST("api/v1/guard/acceso")
    suspend fun registrarAcceso(@Body request: AccesoRequest): Response<RegistroAcceso>

    @POST("api/v1/guard/incidencia")
    suspend fun levantarIncidencia(@Body request: IncidenciaRequest): Response<Unit>

    @GET("api/v1/guard/resumen-hoy")
    suspend fun resumenHoy(@Query("caseta") caseta: String): Response<ResumenHoy>
}
