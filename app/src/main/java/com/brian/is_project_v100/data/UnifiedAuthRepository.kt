package com.brian.is_project_v100.data

class UnifiedAuthRepository(private val api: AuthApi = RetrofitInstance.api) {
    suspend fun login(identifier: String, password: String): Resultado<MobileSession> =
        decode(llamarApi("AuthRepo") { api.login(MobileLoginRequest(identifier.trim().lowercase(),password)) })
    suspend fun restore(token: String): Resultado<MobileSession> =
        decode(llamarApi("AuthRepo") { api.session("Bearer $token") },token)

    private fun decode(result: Resultado<MobileSessionResponse>, storedToken: String? = null): Resultado<MobileSession> =
        when (result) {
            is Resultado.Exito -> validatedMobileSession(result.datos,storedToken)?.let { Resultado.Exito(it) }
                ?: Resultado.Error(502,"No se pudo validar la sesión del servidor.")
            is Resultado.Error -> result
            Resultado.SinConexion -> Resultado.SinConexion
        }
    fun persist(session: MobileSession) {
        when (session.role) {
            AppRole.PROPIETARIO -> {
                SesionUser.iniciar(session.token,session.nombre,session.correo,session.estadoMoto)
                SesionUser.cambioPendiente=session.changePassword
            }
            AppRole.GUARDIA -> {
                val oldCheckpoint=SesionGuardia.caseta.takeIf {
                    SesionGuardada.token==session.token && SesionGuardada.leer("rol")==AppRole.GUARDIA.name
                }
                SesionGuardia.iniciar(session.token,session.nombre,session.loginId,session.changePassword)
                if (oldCheckpoint!=null) SesionGuardia.caseta=oldCheckpoint
            }
        }
        SesionGuardada.guardar("userId",session.userId.toString())
    }
}
