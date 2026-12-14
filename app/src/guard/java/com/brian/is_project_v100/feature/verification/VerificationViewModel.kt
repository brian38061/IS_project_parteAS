package com.brian.is_project_v100.feature.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardRepositorio
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.errorDeAcceso
import com.brian.is_project_v100.feature.result.exitoDeAcceso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VerificationViewModel : ViewModel() {

    private val repositorio = GuardRepositorio()

    private val _uiState = MutableStateFlow(VerificationUiState())
    val uiState: StateFlow<VerificationUiState> = _uiState

    /** Carga la ficha del QR recién validado. Con una sola moto (o en una SALIDA) ya queda elegida. */
    fun iniciar(token: String, validacion: ValidacionQr) {
        val motos = validacion.motos.orEmpty()
        _uiState.value = VerificationUiState(
            token = token,
            validacion = validacion,
            motoSeleccionadaId = motos.singleOrNull()?.id
        )
    }

    /** Solo en una ENTRADA con dos motos: el guardia toca la que tiene enfrente. */
    fun seleccionarMoto(id: Long) {
        val state = _uiState.value
        if (!state.esEntrada || state.enviando) return
        _uiState.update { it.copy(motoSeleccionadaId = id) }
    }

    fun confirmar(caseta: String) {
        val state = _uiState.value
        val moto = state.motoSeleccionada ?: return
        if (state.enviando) return

        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            val resultado = when (val respuesta = repositorio.registrarAcceso(state.token, caseta, moto.id)) {
                is Resultado.Exito -> exitoDeAcceso(respuesta.datos)
                else -> errorDeAcceso(respuesta, placa = moto.placa)
            }
            _uiState.update { it.copy(enviando = false, resultado = resultado) }
        }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(resultado = null) }
    }
}
