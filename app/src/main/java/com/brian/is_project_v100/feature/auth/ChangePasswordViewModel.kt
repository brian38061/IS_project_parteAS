package com.brian.is_project_v100.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardiaAuthRepositorio
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChangePasswordViewModel (private val numEmpleado: String) : ViewModel(){
    private val repositorio = GuardiaAuthRepositorio()
    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState

    fun onCurrentPasswordChange(value: String) {
        _uiState.update { it.copy(currentPassword = value, errorMensaje = null) }
    }

    fun onNewPasswordChange(value: String){
        _uiState.update { it.copy(newPassword = value, errorMensaje = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMensaje = null) }
    }

    fun changePassword() {
        val current = _uiState.value

        if (current.currentPassword.isBlank()) {
            _uiState.update { it.copy(errorMensaje = "Escribe tu contraseña actual") }
            return
        }
        if (current.newPassword.isBlank()) {
            _uiState.update { it.copy(errorMensaje = "La contraseña no puede estar vacía") }
            return
        }
        if (current.newPassword.length < 8) {
            _uiState.update { it.copy(errorMensaje = "Debe tener al menos 8 caracteres") }
            return
        }
        if (current.newPassword == numEmpleado) {
            _uiState.update { it.copy(errorMensaje = "No puede ser igual a tu número de empleado") }
            return
        }
        if (current.newPassword != current.confirmPassword) {
            _uiState.update { it.copy(errorMensaje = "Las contraseñas no coinciden") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMensaje = null) }
            when (val resultado = repositorio.cambiarPassword(current.currentPassword, current.newPassword)) {
                is Resultado.Exito -> _uiState.update { it.copy(isLoading = false, isChangeSuccessful = true) }
                is Resultado.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMensaje = resultado.mensaje ?: "No se pudo cambiar la contraseña")
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorMensaje = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }
    class Factory(private val employeeId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return ChangePasswordViewModel(employeeId) as T
        }
    }
}

