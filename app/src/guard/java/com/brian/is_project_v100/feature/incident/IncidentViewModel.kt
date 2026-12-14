package com.brian.is_project_v100.feature.incident

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardRepositorio
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class IncidentViewModel : ViewModel() {

    private val repositorio = GuardRepositorio()

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState

    /** Deja el formulario limpio al abrirlo (el ViewModel sobrevive a la navegación). */
    fun iniciar(placa: String?, tipoSugerido: String?) {
        _uiState.value = IncidentUiState(placa = placa.orEmpty(), tipo = tipoSugerido)
    }

    fun onTipoChange(tipo: String) {
        _uiState.update { it.copy(tipo = tipo, errorMensaje = null) }
    }

    fun onDescripcionChange(value: String) {
        _uiState.update { it.copy(descripcion = value, errorMensaje = null) }
    }

    fun onPlacaChange(value: String) {
        val limpia = value.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(8)
        _uiState.update { it.copy(placa = limpia, errorMensaje = null) }
    }

    fun intentarRegistrar(caseta: String) {
        val current = _uiState.value
        if (current.enviando) return
        val tipo = current.tipo
        if (tipo == null) {
            _uiState.update { it.copy(errorMensaje = "Elige el tipo de incidencia") }
            return
        }
        if (current.descripcion.isBlank()) {
            _uiState.update { it.copy(errorMensaje = "Describe qué pasó") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true, errorMensaje = null) }
            val resultado = repositorio.levantarIncidencia(
                tipo = tipo,
                descripcion = current.descripcion.trim(),
                caseta = caseta,
                placa = current.placa.takeIf { it.isNotBlank() }
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update { it.copy(enviando = false, registrada = true) }
                is Resultado.Error -> _uiState.update {
                    it.copy(enviando = false, errorMensaje = resultado.mensajeParaUsuario())
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(enviando = false, errorMensaje = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }

    fun intentarSalir() {
        val current = _uiState.value
        if (current.enviando) return
        if (current.descripcion.isBlank()) {
            _uiState.update { it.copy(salir = true) }
        } else {
            _uiState.update { it.copy(mostrarDialogoDescarte = true) }
        }
    }

    fun confirmarDescarte() {
        _uiState.update { it.copy(mostrarDialogoDescarte = false, salir = true) }
    }

    fun cancelarDescarte() {
        _uiState.update { it.copy(mostrarDialogoDescarte = false) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(registrada = false, salir = false) }
    }
}
