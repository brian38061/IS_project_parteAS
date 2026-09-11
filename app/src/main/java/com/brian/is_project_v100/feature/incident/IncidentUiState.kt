package com.brian.is_project_v100.feature.incident

data class IncidentUiState(
    val tipo: String = "",
    val descripcion: String = "",
    val registrada: Boolean = false,
    val salir: Boolean = false,
    val mostrarDialogoDescarte: Boolean = false
)