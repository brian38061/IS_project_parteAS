package com.brian.is_project_v100.feature.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardRepositorio
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.feature.result.errorDeAcceso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ScannerViewModel : ViewModel() {

    private val repositorio = GuardRepositorio()

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState

    /** Deja el escáner listo para leer (el ViewModel sobrevive a la navegación). */
    fun iniciar() {
        _uiState.update { ScannerUiState(intento = it.intento + 1) }
    }

    fun onErrorCamara() {
        _uiState.update { it.copy(errorCamara = true) }
    }

    /** Se llama una vez por QR leído: pregunta al servidor qué se registraría (no registra nada). */
    fun onCodigoLeido(token: String, caseta: String) {
        if (_uiState.value.validando) return

        viewModelScope.launch {
            _uiState.update { it.copy(validando = true) }
            when (val resultado = repositorio.validarQr(token, caseta)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(validando = false, tokenValidado = token, validacion = resultado.datos)
                }
                else -> _uiState.update { it.copy(validando = false, error = errorDeAcceso(resultado)) }
            }
        }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(tokenValidado = null, validacion = null, error = null) }
    }
}
