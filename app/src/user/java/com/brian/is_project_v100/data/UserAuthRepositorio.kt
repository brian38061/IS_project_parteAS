package com.brian.is_project_v100.data

/** Cómo quedó la cuenta al confirmar el correo. */
sealed interface CuentaVerificada {
    /** Quedó activa y ya hay sesión iniciada. */
    data class SesionIniciada(val estadoMoto: String) : CuentaVerificada

    /** [PROVISIONAL] Un administrador debe aprobarla antes de poder iniciar sesión. */
    data object EnRevision : CuentaVerificada
}

/** Estado de la cuenta cuando el login responde que no puede entrar (403). */
val Resultado.Error.estadoCuenta: String?
    get() = extra["estadoCuenta"]

/** Motivo de un rechazo del registro (por ejemplo NO_EN_PADRON). */
val Resultado.Error.motivo: String?
    get() = extra["motivo"]

/** Login, registro con código y recuperación de contraseña del alumno o docente. */
class UserAuthRepositorio(
    private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)
) {

    /** Si sale bien, deja la sesión guardada y devuelve el resumen `estadoMoto`. */
    suspend fun login(correo: String, password: String): Resultado<String> =
        llamarApi("UserAuthRepo") { api.login(LoginUserRequest(correo = correo, password = password)) }
            .mapear { respuesta ->
                SesionUser.iniciar(respuesta.token, respuesta.nombre, correo, respuesta.estadoMoto)
                respuesta.estadoMoto
            }

    /** Crea la cuenta sin confirmar; el servidor manda el código al correo. */
    suspend fun registrar(nombre: String, boleta: String, correo: String, password: String): Resultado<Unit> =
        llamarApi("UserAuthRepo") {
            api.registro(RegistroUserRequest(nombre = nombre, boleta = boleta, correo = correo, password = password))
        }.mapear { }

    suspend fun verificarCorreo(correo: String, codigo: String): Resultado<CuentaVerificada> {
        val resultado = llamarApi("UserAuthRepo") { api.verificar(VerificarCorreoRequest(correo, codigo)) }
        if (resultado !is Resultado.Exito) return resultado.mapear { CuentaVerificada.EnRevision }

        val datos = resultado.datos
        return if (datos.token != null) {
            val estadoMoto = datos.estadoMoto ?: "SIN_MOTO"
            SesionUser.iniciar(datos.token, datos.nombre.orEmpty(), correo, estadoMoto)
            Resultado.Exito(CuentaVerificada.SesionIniciada(estadoMoto))
        } else {
            Resultado.Exito(CuentaVerificada.EnRevision)
        }
    }

    suspend fun reenviarCodigoVerificacion(correo: String): Resultado<Unit> =
        llamarApi("UserAuthRepo") { api.reenviarVerificacion(CorreoRequest(correo)) }

    suspend fun pedirCodigoRecuperacion(correo: String): Resultado<Unit> =
        llamarApi("UserAuthRepo") { api.recuperar(CorreoRequest(correo)) }

    suspend fun confirmarRecuperacion(correo: String, codigo: String, passwordNueva: String): Resultado<Unit> =
        llamarApi("UserAuthRepo") {
            api.confirmarRecuperacion(ConfirmarRecuperacionRequest(correo, codigo, passwordNueva))
        }
}
