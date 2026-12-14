package com.brian.is_project_v100.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Sesión guardada en el teléfono (SharedPreferences), para no pedir login cada vez que se abre la app.
 * Sesión única para la aplicación; al salir se limpian token, rol, perfil y caseta.
 * Los datos de cada app (nombre, correo, caseta...) se leen con [leer] desde `SesionUser` o `SesionGuardia`.
 */
object SesionGuardada {

    private const val ARCHIVO = "sesion"
    private const val CLAVE_TOKEN = "token"

    private var prefs: SharedPreferences? = null

    private val _activa = MutableStateFlow(false)

    /** Pasa a false al cerrar sesión o cuando el servidor rechaza el token (401); la Activity regresa al login. */
    val activa: StateFlow<Boolean> = _activa

    /** Se llama en `MainActivity.onCreate`, antes de dibujar cualquier pantalla. */
    fun inicializar(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        _activa.value = token != null
    }

    val token: String?
        get() = prefs?.getString(CLAVE_TOKEN, null)

    fun leer(clave: String): String? = prefs?.getString(clave, null)

    fun iniciar(token: String, datos: Map<String, String>) {
        prefs?.edit()?.apply {
            clear()
            putString(CLAVE_TOKEN, token)
            datos.forEach { (clave, valor) -> putString(clave, valor) }
        }?.apply()
        _activa.value = true
    }

    fun guardar(clave: String, valor: String?) {
        prefs?.edit()?.apply {
            if (valor == null) remove(clave) else putString(clave, valor)
        }?.apply()
    }

    fun cerrar() {
        val previousToken = token
        prefs?.edit()?.clear()?.apply()
        _activa.value = false
        if (previousToken != null) {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                runCatching { RetrofitInstance.api.logout("Bearer $previousToken") }
            }
        }
    }

    /** Cierra la sesión solo si el token rechazado es el actual (una petición vieja no debe tumbar un login nuevo). */
    internal fun tokenRechazado(tokenUsado: String) {
        if (token == tokenUsado) cerrar()
    }
}
