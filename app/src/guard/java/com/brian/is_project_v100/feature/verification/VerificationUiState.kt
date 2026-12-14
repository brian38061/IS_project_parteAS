package com.brian.is_project_v100.feature.verification

import com.brian.is_project_v100.data.MotoCaseta
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.ResultUiState

data class VerificationUiState(
    val token: String = "",
    val validacion: ValidacionQr? = null,
    // ENTRADA con dos motos: null hasta que el guardia toque la que tiene enfrente.
    val motoSeleccionadaId: Long? = null,
    // Deshabilita "Confirmar" mientras se envía, para evitar el doble registro.
    val enviando: Boolean = false,
    // Respuesta de `acceso`: se navega a la pantalla de resultado una sola vez.
    val resultado: ResultUiState? = null
) {
    val esEntrada: Boolean
        get() = validacion?.tipo == "ENTRADA"

    val motos: List<MotoCaseta>
        get() = validacion?.motos.orEmpty()

    val motoSeleccionada: MotoCaseta?
        get() = motos.firstOrNull { it.id == motoSeleccionadaId }
}
