package com.brian.is_project_v100.feature.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.GuardRepositorio
import com.brian.is_project_v100.data.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel : ViewModel() {

    private val repositorio = GuardRepositorio()

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState

    /** Se llama cada vez que se muestra el menú, para ver los contadores al día. */
    fun cargar(caseta: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorCarga = null) }
            when (val resultado = repositorio.resumenHoy(caseta)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(isLoading = false, entradasHoy = resultado.datos.entradas, salidasHoy = resultado.datos.salidas)
                }
                // 401: la sesión se borra sola (RetrofitInstance) y la app regresa al login.
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorCarga = "No se pudo conectar al servidor. Toca para reintentar.")
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(isLoading = false, errorCarga = "No se pudieron cargar los contadores. Toca para reintentar.")
                }
            }
        }
    }
}
