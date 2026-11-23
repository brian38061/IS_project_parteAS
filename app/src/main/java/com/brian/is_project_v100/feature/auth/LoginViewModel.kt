package com.brian.is_project_v100.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.LoginRequest
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.feature.auth.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel(){
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onnumEmpleadoChange(value: String){
        _uiState.update { it.copy(numEmpleado = value, errorMensaje = null) }
    }

    fun onPasswordChange(value: String){
        _uiState.update { it.copy(password = value, errorMensaje = null) }
    }

    fun login(){
        val current = _uiState.value
        if (current.numEmpleado.isBlank() || current.password.isBlank()){
            _uiState.update { it.copy(errorMensaje = "Inserte matricula y contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMensaje = null) }
            try {
                val response = RetrofitInstance.api.login(
                    LoginRequest(numEmpleado = current.numEmpleado, password = current.password)
                )

                if (response.isSuccessful){
                    val body= response.body()
                    _uiState.update {
                        it.copy(isLoading = false, isLoginTrue = true, changePassword = body?.changePassword ?: false)
                    }
                }
                else{
                    _uiState.update { it.copy(isLoading = false, errorMensaje = "Matricula o contraseña incorrectos") }
                }
            }
            catch (e: Exception) {
                android.util.Log.e("LoginVM", "Falló el login", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMensaje = "Error: ${e::class.simpleName} - ${e.message}"
                    )
                }
            }
        }
    }


}