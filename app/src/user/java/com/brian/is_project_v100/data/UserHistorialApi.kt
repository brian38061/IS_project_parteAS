package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

data class EventoHistorial(
    val tipo: String,
    val caseta: String,
    val fechaHora: String,
    val placa: String?
)

interface UserHistorialApi {
    @GET("api/v1/user/historial")
    suspend fun consultarHistorial(
        @Header("Authorization") autorizacion: String
    ): Response<List<EventoHistorial>>
}
