package com.brian.is_project_v100.feature.scanner

import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.ResultUiState

data class ScannerUiState(
    // Se leyó un QR y se está preguntando al servidor (la cámara ya no analiza).
    val validando: Boolean = false,
    // Cambia cada vez que se vuelve a abrir el escáner: recrea la cámara para leer otro código.
    val intento: Int = 0,
    val errorCamara: Boolean = false,
    // Resultado de validar: se navega a la ficha o a la pantalla de error, una sola vez.
    val tokenValidado: String? = null,
    val validacion: ValidacionQr? = null,
    val error: ResultUiState.Error? = null
)
