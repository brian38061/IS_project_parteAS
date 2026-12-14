package com.brian.is_project_v100.data

/**
 * Sesión del guardia, guardada en el teléfono ([SesionGuardada]). Vive en `main` porque el login
 * del guardia (`feature/auth`) también está ahí, pero solo la usa la app de la caseta.
 */
object SesionGuardia {

    private const val CLAVE_NOMBRE = "nombre"
    private const val CLAVE_NUM_EMPLEADO = "numEmpleado"
    private const val CLAVE_CAMBIO_PENDIENTE = "cambioPendiente"
    private const val CLAVE_CASETA = "caseta"

    val token: String?
        get() = SesionGuardada.token

    val nombre: String
        get() = SesionGuardada.leer(CLAVE_NOMBRE).orEmpty()

    val numEmpleado: String
        get() = SesionGuardada.leer(CLAVE_NUM_EMPLEADO).orEmpty()

    /** true mientras el guardia no cambie la contraseña que le pidió el servidor; no se entra directo. */
    var cambioPendiente: Boolean
        get() = SesionGuardada.leer(CLAVE_CAMBIO_PENDIENTE) == "true"
        set(value) = SesionGuardada.guardar(CLAVE_CAMBIO_PENDIENTE, value.toString())

    /** Caseta elegida al iniciar sesión ("Caseta Eje Central" o "Caseta Wilfrido Massieu"); null si aún no elige. */
    var caseta: String?
        get() = SesionGuardada.leer(CLAVE_CASETA)
        set(value) = SesionGuardada.guardar(CLAVE_CASETA, value)

    /** Hay sesión con la que se puede entrar directo, sin pasar por el login. */
    val puedeEntrarDirecto: Boolean
        get() = token != null && !cambioPendiente

    fun iniciar(token: String, nombre: String, numEmpleado: String, cambioPendiente: Boolean) {
        SesionGuardada.iniciar(
            token,
            mapOf(
                CLAVE_NOMBRE to nombre,
                CLAVE_NUM_EMPLEADO to numEmpleado,
                CLAVE_CAMBIO_PENDIENTE to cambioPendiente.toString()
            )
        )
    }

    fun cerrar() {
        SesionGuardada.cerrar()
    }
}
