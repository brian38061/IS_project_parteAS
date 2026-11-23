package com.brian.is_project_v100.feature.user.recuperar

data class RecuperarCodigoUiState(
    val correo: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val segundosReenvio: Int = 0,
    val reenviando: Boolean = false,
    val mensajeReenvio: String? = null,
    val cambioExitoso: Boolean = false
)
