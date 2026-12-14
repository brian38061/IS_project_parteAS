package com.brian.is_project_v100.feature.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardRepositorio
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.data.mensajeParaUsuario
import com.brian.is_project_v100.feature.result.errorDeAcceso
import com.brian.is_project_v100.feature.result.exitoDeAcceso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class VerificationViewModel : ViewModel() {
    private val repositorio = GuardRepositorio()
    private val _uiState = MutableStateFlow(VerificationUiState())
    val uiState: StateFlow<VerificationUiState> = _uiState
    fun iniciar(token: String, validacion: ValidacionQr) {
        _uiState.value = VerificationUiState(token = token, validacion = validacion, motoSeleccionadaId = validacion.motos.orEmpty().singleOrNull()?.id)
    }
    fun seleccionarMoto(id: Long) {
        if (_uiState.value.enviando || _uiState.value.capturando || _uiState.value.motos.none { it.id == id }) return
        _uiState.update { it.copy(motoSeleccionadaId = id, fotoMoto = null, fotoPlaca = null, errorMessage = null, requestKey = UUID.randomUUID().toString()) }
    }
    fun capturando(value: Boolean) { _uiState.update { it.copy(capturando=value) } }
    fun fotoError(message: String) { _uiState.update { it.copy(errorMessage=message) } }
    fun fotoMoto(bytes: ByteArray) {
        if (!_uiState.value.enviando) _uiState.update { it.copy(fotoMoto = bytes, errorMessage = null, requestKey = UUID.randomUUID().toString()) }
    }
    fun fotoPlaca(bytes: ByteArray) {
        if (!_uiState.value.enviando) _uiState.update { it.copy(fotoPlaca = bytes, errorMessage = null, requestKey = UUID.randomUUID().toString()) }
    }
    fun confirmar(caseta: String) {
        val state = _uiState.value
        val moto = state.motoSeleccionada ?: return
        if (state.enviando || !state.puedeConfirmar) return
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true, errorMessage = null) }
            val response = repositorio.registrarAcceso(moto.scanId, caseta, moto.id, state.requestKey,
                if (state.esEntrada) state.fotoMoto else null, if (state.esEntrada) state.fotoPlaca else null)
            when (response) {
                is Resultado.Exito -> _uiState.update { it.copy(enviando = false, resultado = exitoDeAcceso(response.datos)) }
                Resultado.SinConexion -> _uiState.update { it.copy(enviando = false, errorMessage = "No se pudo confirmar la respuesta. Reintenta para consultar el resultado de esta misma operación.") }
                is Resultado.Error -> {
                    if (response.codigo >= 500) {
                        _uiState.update { it.copy(enviando = false, errorMessage = response.mensajeParaUsuario()) }
                    } else {
                        _uiState.update { it.copy(enviando = false, resultado = errorDeAcceso(response, placa = moto.placa)) }
                    }
                }
            }
        }
    }
    fun onNavegacionHecha() { _uiState.update { it.copy(resultado = null) } }
}
