package com.brian.is_project_v100.feature.user.mimoto

import com.brian.is_project_v100.data.MotoResponse

data class MiMotoUiState(
    val isLoading: Boolean = true,
    val moto: MotoResponse? = null,
    val errorCarga: String? = null,
    val isProcesando: Boolean = false,
    val errorAccion: String? = null,
    val mostrarDialogoBaja: Boolean = false,
    val bajaExitosa: Boolean = false,
    val sesionExpirada: Boolean = false
)
