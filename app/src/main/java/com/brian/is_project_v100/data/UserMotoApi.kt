package com.brian.is_project_v100.data

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/** Moto del usuario. `estado` ∈ PENDIENTE, APROBADA, RECHAZADA. */
data class Moto(
    val id: Long,
    val placa: String,
    val marca: String,
    val modelo: String,
    val color: String,
    val estado: String,
    val motivoRechazo: String?
)

// El token de sesión lo agrega RetrofitInstance a todas las peticiones.
interface UserMotoApi {
    @GET("api/v1/user/motos")
    suspend fun listarMotos(): Response<List<Moto>>

    @Multipart
    @POST("api/v1/user/moto")
    suspend fun registrarMoto(
        @Part("placa") placa: RequestBody,
        @Part("marca") marca: RequestBody,
        @Part("modelo") modelo: RequestBody,
        @Part("color") color: RequestBody,
        @Part foto: MultipartBody.Part,
        @Part fotoPlaca: MultipartBody.Part,
        @Part tarjeta: MultipartBody.Part
    ): Response<Moto>

    @DELETE("api/v1/user/moto/{id}")
    suspend fun eliminarMoto(@Path("id") id: Long): Response<Unit>
}
