package com.brian.is_project_v100.feature.user.recuperar

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RecuperarRequest
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.UserAuthApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecuperarCorreoViewModel : ViewModel() {

    private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)

    private val _uiState = MutableStateFlow(RecuperarCorreoUiState())
    val uiState: StateFlow<RecuperarCorreoUiState> = _uiState

    /** Deja la pantalla limpia al abrirla (el ViewModel sobrevive a la navegación). */
    fun iniciar(correo: String) {
        _uiState.value = RecuperarCorreoUiState(correo = correo)
    }

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value.trim(), errorMessage = null) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(codigoEnviado = false) }
    }

    fun enviarCodigo() {
        val current = _uiState.value
        if (current.isLoading) return
        val correo = current.correo.lowercase()

        if (correo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Escribe tu correo institucional") }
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
                val response = api.recuperar(RecuperarRequest(correo = correo))
                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, correo = correo, codigoEnviado = true) }
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "Solo se aceptan correos institucionales"
                        429 -> "Ya pediste un código hace poco. Espera unos segundos e inténtalo de nuevo."
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
            } catch (e: Exception) {
                Log.e("RecuperarCorreoVM", "Falló la solicitud del código", e)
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
