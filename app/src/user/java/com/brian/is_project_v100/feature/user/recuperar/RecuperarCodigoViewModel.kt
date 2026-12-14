package com.brian.is_project_v100.feature.user.recuperar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class RecuperarCodigoViewModel : ViewModel() {

    companion object {
        // El servidor no deja pedir otro código antes de 45 s (responde 429).
        private const val SEGUNDOS_REENVIO = 45
    }

    private val repositorio = UserAuthRepositorio()

    private val _uiState = MutableStateFlow(RecuperarCodigoUiState())
    val uiState: StateFlow<RecuperarCodigoUiState> = _uiState

    private var cuentaReenvio: Job? = null

    /** Deja la pantalla limpia al abrirla (el ViewModel sobrevive a la navegación). */
    fun iniciar(correo: String) {
        _uiState.value = RecuperarCodigoUiState(correo = correo)
        iniciarCuentaReenvio()
    }

    fun onCodigoChange(value: String) {
        val soloDigitos = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(codigo = soloDigitos, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmacionChange(value: String) {
        _uiState.update { it.copy(confirmacion = value, errorMessage = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(cambioExitoso = false, codigo = "", password = "", confirmacion = "") }
    }

    fun guardar() {
        val current = _uiState.value
        if (current.isLoading) return

        when {
            current.codigo.length != 6 -> {
                _uiState.update { it.copy(errorMessage = "Escribe el código de 6 dígitos") }
                return
            }
            current.password.length < 8 -> {
                _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres") }
                return
            }
            current.password != current.confirmacion -> {
                _uiState.update { it.copy(errorMessage = "Las contraseñas no coinciden") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val resultado = repositorio.confirmarRecuperacion(current.correo, current.codigo, current.password)) {
                is Resultado.Exito -> {
                    cuentaReenvio?.cancel()
                    _uiState.update { it.copy(isLoading = false, cambioExitoso = true) }
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        400 -> "La contraseña debe tener al menos 8 caracteres y no puede incluir tu boleta"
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
            when (val resultado = repositorio.pedirCodigoRecuperacion(current.correo)) {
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
