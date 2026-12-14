package com.brian.is_project_v100.feature.user.miqr

import com.brian.is_project_v100.data.QrResponse

data class MiQrUiState(
    val isLoading: Boolean = true,
    val qr: QrResponse? = null,
    val segundosRestantes: Int = 0,
    val renovando: Boolean = false,
    val errorCarga: String? = null,
    val motoNoAprobada: Boolean = false,
    val sesionExpirada: Boolean = false
)
