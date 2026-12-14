package com.brian.is_project_v100.data

import android.util.Log
import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

const val MENSAJE_SIN_CONEXION = "No se pudo conectar al servidor"
const val MENSAJE_ERROR_SERVIDOR = "Ocurrió un problema en el servidor. Intenta de nuevo."

/**
 * Resultado de una llamada al servidor, ya sin Retrofit ni JSON: es lo que los repositorios
 * entregan a los ViewModels.
 */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>

    /**
     * El servidor respondió con error. [mensaje] es el texto de `{"error": "..."}` si vino, y
     * [extra] los demás campos de texto del cuerpo (por ejemplo `motivo` o `estadoCuenta`).
     */
    data class Error(
        val codigo: Int,
        val mensaje: String? = null,
        val extra: Map<String, String> = emptyMap()
    ) : Resultado<Nothing>

    /** No hubo respuesta: sin red, servidor apagado o túnel `adb reverse` caído. */
    data object SinConexion : Resultado<Nothing>
}

/**
 * Hace la petición y la traduce a [Resultado]. Nunca lanza excepciones: las fallas de red se
 * vuelven [Resultado.SinConexion] y se registran en Logcat con [etiqueta].
 */
suspend inline fun <reified T> llamarApi(
    etiqueta: String,
    crossinline peticion: suspend () -> Response<T>
): Resultado<T> {
    return try {
        val response = peticion()
        if (response.isSuccessful) {
            val cuerpo = response.body()
            when {
                cuerpo != null -> Resultado.Exito(cuerpo)
                // 204 o cuerpo vacío en una llamada que no devuelve datos.
                T::class == Unit::class -> Resultado.Exito(Unit as T)
                else -> {
                    Log.e(etiqueta, "Respuesta ${response.code()} sin cuerpo")
                    Resultado.Error(response.code())
                }
            }
        } else {
            leerError(response.code(), response.errorBody()?.string())
        }
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: IOException) {
        Log.e(etiqueta, "Falla de conexión", e)
        Resultado.SinConexion
    } catch (e: Exception) {
        // Respuesta con formato inesperado u otro error del cliente: para el usuario es un problema del servidor.
        Log.e(etiqueta, "Error inesperado al llamar al servidor", e)
        Resultado.Error(0)
    }
}

/** Lee `{"error": "...", ...}` del cuerpo de error. Si no es JSON, el resultado trae solo el código. */
fun leerError(codigo: Int, cuerpo: String?): Resultado.Error {
    if (cuerpo.isNullOrBlank()) return Resultado.Error(codigo)
    return try {
        val json = JsonParser.parseString(cuerpo).asJsonObject
        val campos = json.entrySet()
            .filter { (_, valor) -> valor.isJsonPrimitive }
            .associate { (clave, valor) -> clave to valor.asString }
        Resultado.Error(codigo, campos["error"], campos - "error")
    } catch (e: Exception) {
        Resultado.Error(codigo)
    }
}

/** Convierte los datos de un éxito; los errores pasan igual. */
inline fun <T, R> Resultado<T>.mapear(transformar: (T) -> R): Resultado<R> = when (this) {
    is Resultado.Exito -> Resultado.Exito(transformar(datos))
    is Resultado.Error -> this
    Resultado.SinConexion -> Resultado.SinConexion
}

/** Mensaje para el usuario cuando la pantalla no tiene uno propio para ese error. */
// En errores 5xx el cuerpo puede ser el de Spring ("Internal Server Error"), que no sirve al usuario.
fun Resultado.Error.mensajeParaUsuario(): String =
    mensaje?.takeIf { it.isNotBlank() && codigo in 400..499 } ?: MENSAJE_ERROR_SERVIDOR
