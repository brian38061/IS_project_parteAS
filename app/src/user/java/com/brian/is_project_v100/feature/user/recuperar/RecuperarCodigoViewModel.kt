package com.brian.is_project_v100.feature.user.recuperar

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.ConfirmarRecuperacionRequest
import com.brian.is_project_v100.data.RecuperarRequest
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.UserAuthApi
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

    private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)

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
            try {
                val response = api.confirmarRecuperacion(
                    ConfirmarRecuperacionRequest(
                        correo = current.correo,
                        codigo = current.codigo,
                        passwordNueva = current.password
                    )
                )
                if (response.isSuccessful) {
                    cuentaReenvio?.cancel()
                    _uiState.update { it.copy(isLoading = false, cambioExitoso = true) }
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "La contraseña debe tener al menos 8 caracteres y no puede incluir tu boleta"
                        401 -> "El código es incorrecto o ya venció"
                        429 -> "Hiciste demasiados intentos. Pide un código nuevo."
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
            } catch (e: Exception) {
                Log.e("RecuperarCodigoVM", "Falló el cambio de contraseña", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No se pudo conectar al servidor")
                }
            }
        }
    }

    fun reenviarCodigo() {
        val current = _uiState.value
        if (current.reenviando || current.segundosReenvio > 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(reenviando = true, mensajeReenvio = null, errorMessage = null) }
            try {
                val response = api.recuperar(RecuperarRequest(correo = current.correo))
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(reenviando = false, codigo = "", mensajeReenvio = "Te enviamos un código nuevo. El anterior ya no sirve.")
                    }
                    iniciarCuentaReenvio()
                } else {
                    val mensaje = when (response.code()) {
                        429 -> "Espera unos segundos antes de pedir otro código"
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(reenviando = false, errorMessage = mensaje) }
                    if (response.code() == 429) iniciarCuentaReenvio()
                }
            } catch (e: Exception) {
                Log.e("RecuperarCodigoVM", "Falló el reenvío del código", e)
                _uiState.update {
                    it.copy(reenviando = false, errorMessage = "No se pudo conectar al servidor")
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
