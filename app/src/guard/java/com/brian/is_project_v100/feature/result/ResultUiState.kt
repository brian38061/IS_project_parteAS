package com.brian.is_project_v100.feature.result

import android.util.Log
import com.brian.is_project_v100.data.RegistroAcceso
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.mensajeParaUsuario
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class TipoErrorAcceso { QR_INVALIDO, QR_USADO, SIN_CONEXION, OTRO }

/** Lo que muestra la pantalla de resultado; lo arman el escáner (al validar) o la ficha (al confirmar). */
sealed interface ResultUiState {

    /** `hora` es la hora del servidor (fechaHora) ya en formato HH:mm de Ciudad de México. */
    data class Exito(val registro: RegistroAcceso, val hora: String) : ResultUiState

    data class Error(
        val tipo: TipoErrorAcceso,
        val titulo: String,
        val mensaje: String,
        // Placa de la moto de la ficha, si ya se sabía: se manda con la incidencia.
        val placa: String? = null
    ) : ResultUiState {
        /** Tipo de incidencia que se propone al levantarla desde este error (valores del servidor). */
        val tipoIncidenciaSugerido: String?
            get() = when (tipo) {
                TipoErrorAcceso.QR_INVALIDO, TipoErrorAcceso.QR_USADO -> "QR_INVALIDO"
                else -> null
            }
    }
}

fun exitoDeAcceso(registro: RegistroAcceso): ResultUiState.Exito =
    ResultUiState.Exito(registro, horaDelServidor(registro.fechaHora))

/** Traduce un error de `validar` o `acceso` a un mensaje claro para el guardia. */
fun errorDeAcceso(resultado: Resultado<*>, placa: String? = null): ResultUiState.Error = when (resultado) {
    Resultado.SinConexion -> ResultUiState.Error(
        TipoErrorAcceso.SIN_CONEXION,
        "Sin conexión",
        "No se pudo conectar al servidor. Revisa la conexión del celular e intenta de nuevo.",
        placa
    )
    is Resultado.Error -> when (resultado.codigo) {
        422 -> ResultUiState.Error(
            TipoErrorAcceso.QR_INVALIDO,
            "QR vencido o inválido",
            "Pide que muestre su QR de nuevo.",
            placa
        )
        409 -> ResultUiState.Error(
            TipoErrorAcceso.QR_USADO,
            "QR ya usado",
            (resultado.mensaje?.takeIf { it.isNotBlank() }?.trimEnd('.') ?: "Este código QR ya se usó") +
                ". Pide que muestre su QR de nuevo.",
            placa
        )
        else -> ResultUiState.Error(TipoErrorAcceso.OTRO, "No se pudo registrar", resultado.mensajeParaUsuario(), placa)
    }
    // No pasa: solo se llama con errores.
    is Resultado.Exito -> ResultUiState.Error(TipoErrorAcceso.OTRO, "No se pudo registrar", "Intenta de nuevo.", placa)
}

// ISO-8601 con zona. El servidor omite los segundos cuando valen 0 ("2026-10-26T08:14-06:00").
private fun horaDelServidor(fechaHora: String): String {
    val zonaEscuela = TimeZone.getTimeZone("America/Mexico_City")
    for (patron in listOf("yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mmXXX")) {
        try {
            val fecha: Date = SimpleDateFormat(patron, Locale.US).apply { isLenient = false }.parse(fechaHora) ?: continue
            return SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = zonaEscuela }.format(fecha)
        } catch (e: ParseException) {
            // Se intenta con el siguiente formato.
        }
    }
    Log.e("ResultUiState", "Fecha con formato inesperado: $fechaHora")
    return "--:--"
}
