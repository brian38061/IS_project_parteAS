package com.brian.is_project_v100.feature.user.registro

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserAuthRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import com.brian.is_project_v100.data.motivo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroUserViewModel : ViewModel() {

    private val repositorio = UserAuthRepositorio()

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
        if (current.isLoading) return
        val correo = current.correo.lowercase()

        val errorLocal = validar(current, correo)
        if (errorLocal != null) {
            _uiState.update { it.copy(errorMessage = errorLocal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val resultado = repositorio.registrar(
                nombre = current.nombre.trim(),
                boleta = current.boleta,
                correo = correo,
                password = current.password
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, correo = correo, registroExitoso = true)
                }
                is Resultado.Error -> {
                    val mensaje = when {
                        resultado.codigo == 403 && resultado.motivo == "NO_EN_PADRON" ->
                            "Ese correo no está registrado como correo institucional de ESCOM"
                        resultado.codigo == 400 -> "Revisa tus datos: algún campo no tiene el formato correcto"
                        resultado.codigo == 409 -> "Ya existe una cuenta con ese correo. Inicia sesión."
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

    // Del correo solo se revisa el formato: el servidor valida que esté en el padrón institucional.
    private fun validar(state: RegistroUserUiState, correo: String): String? = when {
        state.nombre.isBlank() || state.boleta.isBlank() || correo.isBlank() ||
                state.password.isBlank() || state.confirmarPassword.isBlank() ->
            "Completa todos los campos"
        !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
            "Escribe un correo válido"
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
}
