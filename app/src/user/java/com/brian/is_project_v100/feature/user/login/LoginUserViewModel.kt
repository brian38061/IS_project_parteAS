package com.brian.is_project_v100.feature.user.login

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.LoginUserRequest
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.UserAuthApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginUserViewModel : ViewModel() {

    private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)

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
        _uiState.update { it.copy(loginExitoso = false, password = "") }
    }

    fun login() {
        val current = _uiState.value
        val correo = current.correo.lowercase()

        if (correo.isBlank() || current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Completa correo y contraseña") }
            return
        }
        if (!esCorreoInstitucional(correo)) {
            _uiState.update {
                it.copy(errorMessage = "Usa tu correo institucional (@alumno.ipn.mx o @ipn.mx)")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = api.login(LoginUserRequest(correo = correo, password = current.password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body == null) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Respuesta vacía del servidor") }
                        return@launch
                    }
                    SesionUser.iniciar(token = body.token, nombre = body.nombre, correo = correo, estadoMoto = body.estadoMoto)
                    _uiState.update {
                        it.copy(isLoading = false, loginExitoso = true, estadoMoto = body.estadoMoto)
                    }
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "Solo se aceptan correos institucionales"
                        401 -> "Correo o contraseña incorrectos"
                        403 -> "Tu cuenta no está vigente. Acude a la administración de la escuela."
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
            } catch (e: Exception) {
                Log.e("LoginUserVM", "Falló el login", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No se pudo conectar al servidor")
                }
            }
        }
    }

    private fun esCorreoInstitucional(correo: String): Boolean {
        val formatoValido = Patterns.EMAIL_ADDRESS.matcher(correo).matches()
        return formatoValido && (correo.endsWith("@alumno.ipn.mx") || correo.endsWith("@ipn.mx"))
    }
}