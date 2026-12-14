package com.brian.is_project_v100.feature.user.recuperar

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserAuthRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarCorreoViewModel : ViewModel() {

    private val repositorio = UserAuthRepositorio()

    private val _uiState = MutableStateFlow(RecuperarCorreoUiState())
    val uiState: StateFlow<RecuperarCorreoUiState> = _uiState

    /** Deja la pantalla limpia al abrirla (el ViewModel sobrevive a la navegación). */
    fun iniciar(correo: String) {
        _uiState.value = RecuperarCorreoUiState(correo = correo)
    }

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value.trim(), errorMessage = null) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(codigoEnviado = false) }
    }

    fun enviarCodigo() {
        val current = _uiState.value
        if (current.isLoading) return
        val correo = current.correo.lowercase()

        if (correo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Escribe tu correo institucional") }
            return
        }
        // Solo el formato: el dominio no se valida (el padrón institucional puede traer cualquier dominio).
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _uiState.update { it.copy(errorMessage = "Escribe un correo válido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val resultado = repositorio.pedirCodigoRecuperacion(correo)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, correo = correo, codigoEnviado = true)
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        400 -> "Escribe un correo válido"
                        429 -> "Ya pediste un código hace poco. Espera unos segundos e inténtalo de nuevo."
                        else -> resultado.mensajeParaUsuario()
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }
}
