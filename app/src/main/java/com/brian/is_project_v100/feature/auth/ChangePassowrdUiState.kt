package com.brian.is_project_v100.feature.auth

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMensaje: String? = null,
    val isChangeSuccessful: Boolean = false
)