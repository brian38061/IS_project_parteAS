package com.brian.is_project_v100.data
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
data class RegistroUserResponse(val estadoCuenta: String?, val aprobacionRequerida: Boolean?)
interface UserAuthApi {
    @Multipart @POST("api/v1/user/auth/registro")
    suspend fun registro(
        @Part("nombre") nombre: RequestBody, @Part("boleta") boleta: RequestBody,
        @Part("correo") correo: RequestBody, @Part("password") password: RequestBody,
        @Part("tipoUsuario") tipoUsuario: RequestBody, @Part("avisoAceptado") avisoAceptado: RequestBody,
        @Part ine: MultipartBody.Part, @Part credencial: MultipartBody.Part
    ): Response<RegistroUserResponse>
}
