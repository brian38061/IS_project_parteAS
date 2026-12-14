package com.brian.is_project_v100.feature.user.verificar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.CuentaVerificada
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserAuthRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VerificarCorreoViewModel : ViewModel() {

    companion object {
        // El servidor no deja pedir otro código antes de 45 s (responde 429).
        private const val SEGUNDOS_REENVIO = 45
    }

    private val repositorio = UserAuthRepositorio()

    private val _uiState = MutableStateFlow(VerificarCorreoUiState())
    val uiState: StateFlow<VerificarCorreoUiState> = _uiState

    private var cuentaReenvio: Job? = null

    /** Deja la pantalla limpia al abrirla (el ViewModel sobrevive a la navegación). El código ya se envió. */
    fun iniciar(correo: String) {
        _uiState.value = VerificarCorreoUiState(correo = correo)
        iniciarCuentaReenvio()
    }

    fun onCodigoChange(value: String) {
        val soloDigitos = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(codigo = soloDigitos, errorMessage = null) }
    }

    fun onNavegacionHecha() {
        cuentaReenvio?.cancel()
        _uiState.update { it.copy(sesionIniciada = false, cuentaEnRevision = false, codigo = "") }
    }

    fun verificar() {
        val current = _uiState.value
        if (current.isLoading) return
        if (current.codigo.length != 6) {
            _uiState.update { it.copy(errorMessage = "Escribe el código de 6 dígitos") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, mensajeReenvio = null) }
            when (val resultado = repositorio.verificarCorreo(current.correo, current.codigo)) {
                is Resultado.Exito -> when (val cuenta = resultado.datos) {
                    is CuentaVerificada.SesionIniciada -> _uiState.update {
                        it.copy(isLoading = false, sesionIniciada = true, estadoMoto = cuenta.estadoMoto)
                    }
                    CuentaVerificada.EnRevision -> _uiState.update {
                        it.copy(isLoading = false, cuentaEnRevision = true)
                    }
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        401 -> "El código es incorrecto o ya venció"
                        429 -> "Hiciste demasiados intentos. Pide un código nuevo."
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

    fun reenviarCodigo() {
        val current = _uiState.value
        if (current.reenviando || current.segundosReenvio > 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(reenviando = true, mensajeReenvio = null, errorMessage = null) }
            when (val resultado = repositorio.reenviarCodigoVerificacion(current.correo)) {
                is Resultado.Exito -> {
                    _uiState.update {
                        it.copy(reenviando = false, codigo = "", mensajeReenvio = "Te enviamos un código nuevo. El anterior ya no sirve.")
                    }
                    iniciarCuentaReenvio()
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        429 -> "Espera unos segundos antes de pedir otro código"
                        else -> resultado.mensajeParaUsuario()
                    }
                    _uiState.update { it.copy(reenviando = false, errorMessage = mensaje) }
                    if (resultado.codigo == 429) iniciarCuentaReenvio()
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(reenviando = false, errorMessage = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }

    private fun iniciarCuentaReenvio() {
        cuentaReenvio?.cancel()
        _uiState.update { it.copy(segundosReenvio = SEGUNDOS_REENVIO) }
        cuentaReenvio = viewModelScope.launch {
            while (_uiState.value.segundosReenvio > 0) {
                delay(1_000)
                _uiState.update { it.copy(segundosReenvio = it.segundosReenvio - 1) }
            }
        }
    }
}
