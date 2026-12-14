package com.brian.is_project_v100.data

/**
 * Sesión del alumno o docente. Se guarda en el teléfono ([SesionGuardada]), así que sobrevive a
 * cerrar la app; se borra con [cerrar] o cuando el servidor rechaza el token (401).
 */
object SesionUser {

    private const val CLAVE_NOMBRE = "nombre"
    private const val CLAVE_CORREO = "correo"
    private const val CLAVE_ESTADO_MOTO = "estadoMoto"

    val token: String?
        get() = SesionGuardada.token.takeIf { SesionGuardada.leer("rol") == "PROPIETARIO" }

    val nombre: String
        get() = SesionGuardada.leer(CLAVE_NOMBRE).orEmpty()

    val correo: String
        get() = SesionGuardada.leer(CLAVE_CORREO).orEmpty()

    var cambioPendiente: Boolean
        get() = SesionGuardada.leer("cambioPendiente") == "true"
        set(value) = SesionGuardada.guardar("cambioPendiente", value.toString())

    var estadoMoto: String
        get() = SesionGuardada.leer(CLAVE_ESTADO_MOTO) ?: "SIN_MOTO"
        set(value) = SesionGuardada.guardar(CLAVE_ESTADO_MOTO, value)

    val encabezadoAuth: String
        get() = "Bearer ${token.orEmpty()}"

    fun iniciar(token: String, nombre: String, correo: String, estadoMoto: String) {
        SesionGuardada.iniciar(
            token,
            mapOf("rol" to "PROPIETARIO", CLAVE_NOMBRE to nombre, CLAVE_CORREO to correo, CLAVE_ESTADO_MOTO to estadoMoto)
        )
    }

    fun cerrar() {
        SesionGuardada.cerrar()
    }
}
