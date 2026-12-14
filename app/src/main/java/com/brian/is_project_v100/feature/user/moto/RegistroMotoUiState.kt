package com.brian.is_project_v100.feature.user.moto

import android.net.Uri

data class RegistroMotoUiState(
    val placa: String = "",
    val marca: String = "",
    val color: String = "",
    val modelo: String = "",
    val fotoUri: Uri? = null,
    val fotoPlacaUri: Uri? = null,
    val tarjetaUri: Uri? = null,
    val tarjetaNombre: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registroExitoso: Boolean = false
)