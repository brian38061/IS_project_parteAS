package com.brian.is_project_v100.feature.incident

/** Tipos que acepta el servidor y cómo se muestran al guardia. */
val TIPOS_INCIDENCIA = listOf(
    "QR_INVALIDO" to "Código QR inválido o vencido",
    "MOTO_NO_COINCIDE" to "La moto no coincide con la registrada",
    "SALIDA_SIN_ENTRADA" to "Salida sin entrada registrada",
    "INTENTO_ROBO" to "Intento de robo",
    "REPORTE_SEGURIDAD" to "Reporte de seguridad",
    "OTRO" to "Otro"
)

data class IncidentUiState(
    // Valor del servidor (QR_INVALIDO, OTRO...); null hasta que el guardia elija.
    val tipo: String? = null,
    val descripcion: String = "",
    // Se llena sola si viene de una ficha o un resultado; el guardia la puede corregir.
    val placa: String = "",
    val enviando: Boolean = false,
    val errorMensaje: String? = null,
    val registrada: Boolean = false,
    val salir: Boolean = false,
    val mostrarDialogoDescarte: Boolean = false
)
