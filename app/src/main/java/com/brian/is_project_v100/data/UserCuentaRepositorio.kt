package com.brian.is_project_v100.data

/** Datos de la cuenta que solo se leen: perfil, historial y QR. */
class UserCuentaRepositorio(
    private val perfilApi: UserPerfilApi = RetrofitInstance.retrofit.create(UserPerfilApi::class.java),
    private val historialApi: UserHistorialApi = RetrofitInstance.retrofit.create(UserHistorialApi::class.java),
    private val qrApi: UserQrApi = RetrofitInstance.retrofit.create(UserQrApi::class.java)
) {

    suspend fun perfil(): Resultado<PerfilResponse> =
        llamarApi("UserCuentaRepo") { perfilApi.consultarPerfil() }.mapear { perfil ->
            SesionUser.estadoMoto = resumenEstadoMoto(perfil.motos.orEmpty())
            perfil
        }

    suspend fun historial(): Resultado<List<EventoHistorial>> =
        llamarApi("UserCuentaRepo") { historialApi.consultarHistorial() }

    suspend fun generarQr(): Resultado<QrResponse> =
        llamarApi("UserCuentaRepo") { qrApi.generarQr() }
}
