package com.brian.is_project_v100.data

/** Login y cambio de contraseña del guardia. Los ViewModels usan esto, nunca [AuthApi] directo. */
class GuardiaAuthRepositorio(
    private val api: AuthApi = RetrofitInstance.api
) {

    /** Si el login sale bien, deja la sesión guardada en el teléfono. */
    suspend fun login(numEmpleado: String, password: String): Resultado<LoginResponse> {
        val resultado = llamarApi("GuardiaAuthRepo") {
            api.login(LoginRequest(numEmpleado = numEmpleado, password = password))
        }
        if (resultado is Resultado.Exito) {
            SesionGuardia.iniciar(
                token = resultado.datos.token,
                nombre = resultado.datos.nombre,
                numEmpleado = numEmpleado,
                cambioPendiente = resultado.datos.changePassword
            )
        }
        return resultado
    }

    suspend fun cambiarPassword(passwordActual: String, passwordNueva: String): Resultado<Unit> {
        val resultado = llamarApi("GuardiaAuthRepo") {
            api.changePassword(ChangePasswordRequest(passwordActual = passwordActual, passwordNueva = passwordNueva))
        }
        if (resultado is Resultado.Exito) SesionGuardia.cambioPendiente = false
        return resultado
    }
}
