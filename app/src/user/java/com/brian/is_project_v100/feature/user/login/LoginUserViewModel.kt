package com.brian.is_project_v100.feature.user.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserAuthRepositorio
import com.brian.is_project_v100.data.estadoCuenta
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginUserViewModel : ViewModel() {

    private val repositorio = UserAuthRepositorio()

    private val _uiState = MutableStateFlow(LoginUserUiState())
    val uiState: StateFlow<LoginUserUiState> = _uiState

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value.trim(), errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onNavegacionHecha() {
        _uiState.update {
            it.copy(loginExitoso = false, irAVerificarCorreo = false, irACuentaEnRevision = false, password = "")
        }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return
        val correo = current.correo.lowercase()

        if (correo.isBlank() || current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Completa correo y contraseña") }
            return
        }
        // Solo el formato: el servidor revisa que el correo esté en el padrón institucional.
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            _uiState.update { it.copy(errorMessage = "Escribe un correo válido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val resultado = repositorio.login(correo, current.password)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, loginExitoso = true, estadoMoto = resultado.datos)
                }
                is Resultado.Error -> when {
                    resultado.codigo == 403 && resultado.estadoCuenta == "CORREO_NO_VERIFICADO" ->
                        _uiState.update { it.copy(isLoading = false, irAVerificarCorreo = true) }
                    resultado.codigo == 403 && resultado.estadoCuenta == "PENDIENTE_REVISION" ->
                        _uiState.update { it.copy(isLoading = false, irACuentaEnRevision = true) }
                    else -> {
                        val mensaje = when (resultado.codigo) {
                            400 -> "Escribe un correo válido"
                            401 -> "Correo o contraseña incorrectos"
                            403 -> "Tu cuenta no está vigente. Acude a la administración de la escuela."
                            else -> resultado.mensajeParaUsuario()
                        }
                        _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                    }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }
}
