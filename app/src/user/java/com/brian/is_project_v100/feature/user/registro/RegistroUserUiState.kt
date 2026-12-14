package com.brian.is_project_v100.feature.user.registro

data class RegistroUserUiState(
    val nombre: String = "",
    val boleta: String = "",
    val correo: String = "",
    val password: String = "",
    val confirmarPassword: String = "",
    val passwordVisible: Boolean = false,
    val aceptoAviso: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registroExitoso: Boolean = false
)