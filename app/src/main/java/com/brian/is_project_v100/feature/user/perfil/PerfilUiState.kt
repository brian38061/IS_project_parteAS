package com.brian.is_project_v100.feature.user.perfil

import com.brian.is_project_v100.data.PerfilResponse

data class PerfilUiState(
    val isLoading: Boolean = true,
    val perfil: PerfilResponse? = null,
    val errorCarga: String? = null,
    val sesionExpirada: Boolean = false
)
