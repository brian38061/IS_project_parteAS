package com.brian.is_project_v100.feature.user.perfil

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserPerfilApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    private val api: UserPerfilApi = RetrofitInstance.retrofit.create(UserPerfilApi::class.java)

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCarga = null) }
            try {
                val response = api.consultarPerfil(SesionUser.encabezadoAuth)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body == null) {
                        _uiState.update { it.copy(isLoading = false, errorCarga = "Respuesta vacía del servidor") }
                        return@launch
                    }
                    SesionUser.estadoMoto = body.moto?.estado ?: "SIN_MOTO"
                    _uiState.update { it.copy(isLoading = false, perfil = body) }
                } else {
                    when (response.code()) {
                        401 -> _uiState.update { it.copy(isLoading = false, sesionExpirada = true) }
                        403 -> _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorCarga = "Tu cuenta ya no está vigente en el padrón del IPN. Acude a la administración de la escuela."
                            )
                        }
                        else -> _uiState.update {
                            it.copy(isLoading = false, errorCarga = "Error del servidor (${response.code()})")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("PerfilVM", "Falló la consulta del perfil", e)
                _uiState.update {
                    it.copy(isLoading = false, errorCarga = "No se pudo conectar al servidor")
                }
            }
        }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(sesionExpirada = false) }
    }
}
