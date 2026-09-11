package com.brian.is_project_v100.feature.checkpoint

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class CheckpointViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CheckpointUiState())
    val uiState: StateFlow<CheckpointUiState> = _uiState

    fun seleccionarEntrada(entrada: Entrada) {
        _uiState.update { it.copy(entradaSeleccionada = entrada) }
    }
}