package com.brian.is_project_v100.feature.user.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserCuentaRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    private val repositorio = UserCuentaRepositorio()

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, perfil = null, errorCarga = null) }
            when (val resultado = repositorio.perfil()) {
                is Resultado.Exito -> _uiState.update { it.copy(isLoading = false, perfil = resultado.datos) }
                // 401: la sesión se borra sola (RetrofitInstance) y la app regresa al login.
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        403 -> "Tu cuenta ya no está vigente en el padrón del IPN. Acude a la administración de la escuela."
                        else -> resultado.mensajeParaUsuario()
                    }
                    _uiState.update { it.copy(isLoading = false, errorCarga = mensaje) }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorCarga = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(sesionExpirada = false) }
    }
}
