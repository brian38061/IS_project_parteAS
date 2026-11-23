package com.brian.is_project_v100.feature.user.recuperar

data class RecuperarCorreoUiState(
    val correo: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val codigoEnviado: Boolean = false
)
