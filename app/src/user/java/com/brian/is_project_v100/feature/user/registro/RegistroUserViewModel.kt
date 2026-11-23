package com.brian.is_project_v100.feature.user.registro

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RegistroUserRequest
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserAuthApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroUserViewModel : ViewModel() {

    private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)

    private val _uiState = MutableStateFlow(RegistroUserUiState())
    val uiState: StateFlow<RegistroUserUiState> = _uiState

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, errorMessage = null) }
    }

    fun onBoletaChange(value: String) {
        val soloDigitos = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(boleta = soloDigitos, errorMessage = null) }
    }

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value.trim(), errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmarPasswordChange(value: String) {
        _uiState.update { it.copy(confirmarPassword = value, errorMessage = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun toggleAviso() {
        _uiState.update { it.copy(aceptoAviso = !it.aceptoAviso, errorMessage = null) }
    }

    fun onNavegacionHecha() {
        _uiState.update { RegistroUserUiState() }
    }

    fun registrar() {
        val current = _uiState.value
        val correo = current.correo.lowercase()

        val errorLocal = validar(current, correo)
        if (errorLocal != null) {
            _uiState.update { it.copy(errorMessage = errorLocal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = api.registro(
                    RegistroUserRequest(
                        nombre = current.nombre.trim(),
                        boleta = current.boleta,
                        correo = correo,
                        password = current.password
                    )
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        SesionUser.iniciar(
                            token = body.token,
                            nombre = body.nombre,
                            correo = correo,
                            estadoMoto = body.estadoMoto
                        )
                    }
                    _uiState.update { it.copy(isLoading = false, registroExitoso = true) }
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "Revisa tus datos: algún campo no tiene el formato correcto"
                        403 -> "Tu inscripción en el IPN no está vigente. Acude a la administración de la escuela."
                        409 -> "Ya existe una cuenta con ese correo. Inicia sesión."
                        422 -> "Tu correo y tu boleta no coinciden con el padrón del IPN"
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
            } catch (e: Exception) {
                Log.e("RegistroUserVM", "Falló el registro", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No se pudo conectar al servidor")
                }
            }
        }
    }

    private fun validar(state: RegistroUserUiState, correo: String): String? = when {
        state.nombre.isBlank() || state.boleta.isBlank() || correo.isBlank() ||
                state.password.isBlank() || state.confirmarPassword.isBlank() ->
            "Completa todos los campos"
        !esCorreoInstitucional(correo) ->
            "Usa tu correo institucional (@alumno.ipn.mx o @ipn.mx)"
        state.password.length < 8 ->
            "La contraseña debe tener al menos 8 caracteres"
        state.password.contains(state.boleta) ->
            "La contraseña no puede contener tu boleta o número de empleado"
        state.password != state.confirmarPassword ->
            "Las contraseñas no coinciden"
        !state.aceptoAviso ->
            "Debes aceptar el aviso de privacidad"
        else -> null
    }

    private fun esCorreoInstitucional(correo: String): Boolean {
        val formatoValido = Patterns.EMAIL_ADDRESS.matcher(correo).matches()
        return formatoValido && (correo.endsWith("@alumno.ipn.mx") || correo.endsWith("@ipn.mx"))
    }
}