package com.brian.is_project_v100.feature.menu

data class MenuUiState(
    val isLoading: Boolean = true,
    // Entradas y salidas de hoy en la caseta del guardia; null mientras no se han cargado.
    val entradasHoy: Int? = null,
    val salidasHoy: Int? = null,
    val errorCarga: String? = null
)
