package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

data class MotoPerfil(
    val placa: String,
    val marca: String,
    val modelo: String,
    val estado: String
)

data class PerfilResponse(
    val nombre: String,
    val correo: String,
    val vigente: Boolean,
    val moto: MotoPerfil?
)

interface UserPerfilApi {
    @GET("api/v1/user/perfil")
    suspend fun consultarPerfil(
        @Header("Authorization") autorizacion: String
    ): Response<PerfilResponse>
}
