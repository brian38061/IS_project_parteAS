package com.brian.is_project_v100.feature.user.mimoto

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserMotoApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MiMotoViewModel : ViewModel() {

    private val api: UserMotoApi = RetrofitInstance.retrofit.create(UserMotoApi::class.java)

    private val _uiState = MutableStateFlow(MiMotoUiState())
    val uiState: StateFlow<MiMotoUiState> = _uiState

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCarga = null) }
            try {
                val response = api.consultarMoto(SesionUser.encabezadoAuth)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body == null) {
                        _uiState.update { it.copy(isLoading = false, errorCarga = "Respuesta vacía del servidor") }
                        return@launch
                    }
                    SesionUser.estadoMoto = body.estado
                    _uiState.update { it.copy(isLoading = false, moto = body) }
                } else {
                    when (response.code()) {
                        401 -> _uiState.update { it.copy(isLoading = false, sesionExpirada = true) }
                        404 -> {
                            // El usuario ya no tiene moto: lo mandamos a registrar una.
                            SesionUser.estadoMoto = "SIN_MOTO"
                            _uiState.update { it.copy(isLoading = false, bajaExitosa = true) }
                        }
                        else -> _uiState.update {
                            it.copy(isLoading = false, errorCarga = "Error del servidor (${response.code()})")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MiMotoVM", "Falló la consulta de la moto", e)
                _uiState.update {
                    it.copy(isLoading = false, errorCarga = "No se pudo conectar al servidor")
                }
            }
        }
    }

    fun onPedirBaja() {
        _uiState.update { it.copy(mostrarDialogoBaja = true, errorAccion = null) }
    }

    fun onCancelarDialogo() {
        _uiState.update { it.copy(mostrarDialogoBaja = false) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(bajaExitosa = false, sesionExpirada = false) }
    }

    fun darDeBaja() {
        if (_uiState.value.isProcesando) return

        viewModelScope.launch {
            _uiState.update { it.copy(mostrarDialogoBaja = false, isProcesando = true, errorAccion = null) }
            try {
                val response = api.darDeBaja(SesionUser.encabezadoAuth)
                // 404: la moto ya no existe, el resultado es el mismo que una baja.
                if (response.isSuccessful || response.code() == 404) {
                    SesionUser.estadoMoto = "SIN_MOTO"
                    _uiState.update { it.copy(isProcesando = false, bajaExitosa = true) }
                } else if (response.code() == 401) {
                    _uiState.update { it.copy(isProcesando = false, sesionExpirada = true) }
                } else {
                    _uiState.update {
                        it.copy(isProcesando = false, errorAccion = "Error del servidor (${response.code()})")
                    }
                }
            } catch (e: Exception) {
                Log.e("MiMotoVM", "Falló la baja de la moto", e)
                _uiState.update {
                    it.copy(isProcesando = false, errorAccion = "No se pudo conectar al servidor")
                }
            }
        }
    }
}
