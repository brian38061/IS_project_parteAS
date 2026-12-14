package com.brian.is_project_v100.data

import retrofit2.Response
import retrofit2.http.GET

data class PerfilResponse(
    val nombre: String,
    val correo: String,
    val vigente: Boolean,
    val motos: List<Moto>?
)

interface UserPerfilApi {
    @GET("api/v1/user/perfil")
    suspend fun consultarPerfil(): Response<PerfilResponse>
}
