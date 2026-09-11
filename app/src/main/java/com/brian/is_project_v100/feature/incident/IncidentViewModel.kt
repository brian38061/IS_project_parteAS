package com.brian.is_project_v100.feature.incident

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class IncidentViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(IncidentUiState())
    val uiState: StateFlow<IncidentUiState> = _uiState

    fun onTipoChange(value: String) {
        _uiState.update { it.copy(tipo = value) }
    }

    fun onDescripcionChange(value: String) {
        _uiState.update { it.copy(descripcion = value) }
    }

    fun intentarRegistrar() {
        val current = _uiState.value
        if (current.tipo.isBlank() || current.descripcion.isBlank()) {
            _uiState.update { it.copy(mostrarDialogoDescarte = true) }
        } else {
            _uiState.update { it.copy(registrada = true) }
        }
    }

    fun intentarSalir() {
        val current = _uiState.value
        if (current.tipo.isBlank() && current.descripcion.isBlank()) {
            _uiState.update { it.copy(salir = true) }
        } else {
            _uiState.update { it.copy(mostrarDialogoDescarte = true) }
        }
    }

    fun confirmarDescarte() {
        _uiState.update { it.copy(mostrarDialogoDescarte = false, salir = true) }
    }

    fun cancelarDescarte() {
        _uiState.update { it.copy(mostrarDialogoDescarte = false) }
    }
}