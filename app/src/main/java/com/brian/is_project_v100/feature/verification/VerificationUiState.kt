package com.brian.is_project_v100.feature.verification

import com.brian.is_project_v100.data.MotoCaseta
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.ResultUiState
import java.util.UUID

data class VerificationUiState(
    val token: String = "",
    val validacion: ValidacionQr? = null,
    val motoSeleccionadaId: Long? = null,
    val enviando: Boolean = false,
    val capturando: Boolean = false,
    val resultado: ResultUiState? = null,
    val fotoMoto: ByteArray? = null,
    val fotoPlaca: ByteArray? = null,
    val requestKey: String = UUID.randomUUID().toString(),
    val errorMessage: String? = null
) {
    val motos: List<MotoCaseta> get() = validacion?.motos.orEmpty()
    val motoSeleccionada: MotoCaseta? get() = motos.firstOrNull { it.id == motoSeleccionadaId }
    val esEntrada: Boolean get() = (motoSeleccionada?.tipo ?: validacion?.tipo) == "ENTRADA"
    val puedeConfirmar: Boolean get() = !capturando && motoSeleccionada != null && (!esEntrada || fotoMoto != null && fotoPlaca != null)
}
