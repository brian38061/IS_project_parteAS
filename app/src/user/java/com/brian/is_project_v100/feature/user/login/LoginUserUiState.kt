package com.brian.is_project_v100.feature.user.login

data class LoginUserUiState(
    val correo: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginExitoso: Boolean = false,
    val estadoMoto: String = "SIN_MOTO",
    // El servidor no dejó entrar porque falta confirmar el correo o la cuenta está en revisión.
    val irAVerificarCorreo: Boolean = false,
    val irACuentaEnRevision: Boolean = false
)