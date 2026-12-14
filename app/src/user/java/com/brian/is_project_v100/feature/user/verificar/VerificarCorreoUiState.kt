package com.brian.is_project_v100.feature.user.verificar

data class VerificarCorreoUiState(
    val correo: String = "",
    val codigo: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val segundosReenvio: Int = 0,
    val reenviando: Boolean = false,
    val mensajeReenvio: String? = null,
    // Resultado de confirmar el correo: se entra con sesión (según estadoMoto) o la cuenta queda en revisión.
    val sesionIniciada: Boolean = false,
    val estadoMoto: String = "SIN_MOTO",
    val cuentaEnRevision: Boolean = false
)
