package com.brian.is_project_v100.feature.user.historial

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.EventoHistorial
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserHistorialApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class HistorialViewModel : ViewModel() {

    private val api: UserHistorialApi = RetrofitInstance.retrofit.create(UserHistorialApi::class.java)

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState

    // Las horas se muestran siempre en la hora de la escuela, aunque el celular tenga otra zona.
    private val zonaEscuela = TimeZone.getTimeZone("America/Mexico_City")
    private val localeMx = Locale.Builder().setLanguage("es").setRegion("MX").build()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCarga = null) }
            try {
                val response = api.consultarHistorial(SesionUser.encabezadoAuth)
                if (response.isSuccessful) {
                    val filas = response.body().orEmpty().mapNotNull(::aFila)
                    _uiState.update { it.copy(isLoading = false, filas = filas) }
                } else {
                    when (response.code()) {
                        401 -> _uiState.update { it.copy(isLoading = false, sesionExpirada = true) }
                        403 -> _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorCarga = "Tu cuenta no está vigente. Acude a la administración de la escuela."
                            )
                        }
                        else -> _uiState.update {
                            it.copy(isLoading = false, errorCarga = "Error del servidor (${response.code()})")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("HistorialVM", "Falló la consulta del historial", e)
                _uiState.update {
                    it.copy(isLoading = false, errorCarga = "No se pudo conectar al servidor")
                }
            }
        }
    }

    fun onFiltroChange(filtro: FiltroHistorial) {
        _uiState.update { it.copy(filtro = filtro) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(sesionExpirada = false) }
    }

    private fun aFila(evento: EventoHistorial): FilaHistorial? {
        val fecha = leerFecha(evento.fechaHora)
        if (fecha == null) {
            Log.e("HistorialVM", "Fecha con formato inesperado: ${evento.fechaHora}")
            return null
        }
        return FilaHistorial(
            esEntrada = evento.tipo == "ENTRADA",
            caseta = evento.caseta,
            placa = evento.placa?.takeIf { it.isNotBlank() },
            hora = formato("HH:mm").format(fecha),
            dia = etiquetaDia(fecha)
        )
    }

    // ISO-8601 con zona. El servidor omite los segundos cuando valen 0 ("2026-10-26T08:14-06:00").
    private fun leerFecha(texto: String): Date? {
        for (patron in listOf("yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mmXXX")) {
            try {
                return SimpleDateFormat(patron, Locale.US).apply { isLenient = false }.parse(texto)
            } catch (e: ParseException) {
                // Se intenta con el siguiente formato.
            }
        }
        return null
    }

    private fun etiquetaDia(fecha: Date): String {
        val hoy = Calendar.getInstance(zonaEscuela)
        val dia = Calendar.getInstance(zonaEscuela).apply { time = fecha }
        val ayer = (hoy.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            mismoDia(dia, hoy) -> "Hoy"
            mismoDia(dia, ayer) -> "Ayer"
            dia.get(Calendar.YEAR) == hoy.get(Calendar.YEAR) ->
                formato("EEEE d 'de' MMMM").format(fecha).replaceFirstChar { it.uppercase() }
            else -> formato("EEEE d 'de' MMMM 'de' yyyy").format(fecha).replaceFirstChar { it.uppercase() }
        }
    }

    private fun mismoDia(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun formato(patron: String) = SimpleDateFormat(patron, localeMx).apply { timeZone = zonaEscuela }
}
