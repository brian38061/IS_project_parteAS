package com.brian.is_project_v100.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardiaAuthRepositorio
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel(){

    private val repositorio = GuardiaAuthRepositorio()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onnumEmpleadoChange(value: String){
        _uiState.update { it.copy(numEmpleado = value, errorMensaje = null) }
    }

    fun onPasswordChange(value: String){
        _uiState.update { it.copy(password = value, errorMensaje = null) }
    }

    // El ViewModel sobrevive al cerrar sesión: sin esto, al volver al login se entraría solo otra vez.
    fun onNavegacionHecha() {
        _uiState.update { it.copy(isLoginTrue = false, password = "") }
    }

    fun login(){
        val current = _uiState.value
        if (current.isLoading) return
        if (current.numEmpleado.isBlank() || current.password.isBlank()){
            _uiState.update { it.copy(errorMensaje = "Escribe tu número de empleado y tu contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMensaje = null) }
            when (val resultado = repositorio.login(current.numEmpleado.trim(), current.password)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, isLoginTrue = true, changePassword = resultado.datos.changePassword)
                }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        400, 401 -> "Número de empleado o contraseña incorrectos"
                        else -> resultado.mensajeParaUsuario()
                    }
                    _uiState.update { it.copy(isLoading = false, errorMensaje = mensaje) }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorMensaje = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }
}
