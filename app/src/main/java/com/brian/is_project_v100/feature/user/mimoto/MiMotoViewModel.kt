package com.brian.is_project_v100.feature.user.mimoto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Moto
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserMotoRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** "Mis motos". Si el servidor responde 401, la sesión se borra sola y la app regresa al login. */
class MiMotoViewModel : ViewModel() {

    private val repositorio = UserMotoRepositorio()

    private val _uiState = MutableStateFlow(MiMotoUiState())
    val uiState: StateFlow<MiMotoUiState> = _uiState

    fun cargar() {
        viewModelScope.launch {
            // Se vacía la lista para no mostrar ni un instante las motos de otra cuenta (el ViewModel sobrevive al cambio).
            _uiState.update { it.copy(isLoading = true, motos = emptyList(), errorCarga = null) }
            when (val resultado = repositorio.listar()) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, motos = resultado.datos, sinMotos = resultado.datos.isEmpty())
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(isLoading = false, errorCarga = resultado.mensajeParaUsuario())
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorCarga = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }

    fun onPedirEliminar(moto: Moto) {
        _uiState.update { it.copy(motoAEliminar = moto, errorAccion = null) }
    }

    fun onCancelarDialogo() {
        _uiState.update { it.copy(motoAEliminar = null) }
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(sinMotos = false) }
    }

    /** Cancela la solicitud (PENDIENTE o RECHAZADA) o da de baja (APROBADA) la moto del diálogo. */
    fun confirmarEliminar() {
        val moto = _uiState.value.motoAEliminar ?: return
        if (_uiState.value.idProcesando != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(motoAEliminar = null, idProcesando = moto.id, errorAccion = null) }
            when (val resultado = repositorio.eliminar(moto.id)) {
                is Resultado.Exito -> {
                    _uiState.update { it.copy(idProcesando = null) }
                    cargar()
                }
                is Resultado.Error -> {
                    // 404: ya no existía; se recarga la lista para mostrar lo que hay.
                    if (resultado.codigo == 404) {
                        _uiState.update { it.copy(idProcesando = null) }
                        cargar()
                    } else {
                        _uiState.update {
                            it.copy(idProcesando = null, errorAccion = resultado.mensajeParaUsuario())
                        }
                    }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(idProcesando = null, errorAccion = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }
}
