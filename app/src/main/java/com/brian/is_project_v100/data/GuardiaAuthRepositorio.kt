package com.brian.is_project_v100.data

class GuardiaAuthRepositorio(private val api: AuthApi = RetrofitInstance.api) {
    suspend fun cambiarPassword(passwordActual: String, passwordNueva: String): Resultado<Unit> {
        val result=llamarApi("GuardiaAuthRepo") { api.changePassword(ChangePasswordRequest(passwordActual,passwordNueva)) }
        if (result is Resultado.Exito) SesionGuardada.guardar("cambioPendiente","false")
        return result
    }
}
