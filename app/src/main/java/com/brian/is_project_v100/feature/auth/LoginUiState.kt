package com.brian.is_project_v100.feature.auth

data class LoginUiState(
    val numEmpleado: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMensaje: String? = null,
    val isLoginTrue: Boolean = false,
    val changePassword: Boolean = false
)