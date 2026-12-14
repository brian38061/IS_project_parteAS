package com.brian.is_project_v100.feature.user.mimoto

import com.brian.is_project_v100.data.MAX_MOTOS
import com.brian.is_project_v100.data.Moto

data class MiMotoUiState(
    val isLoading: Boolean = true,
    val motos: List<Moto> = emptyList(),
    val errorCarga: String? = null,
    // Moto que se está cancelando o dando de baja (deshabilita los botones mientras tanto).
    val idProcesando: Long? = null,
    val errorAccion: String? = null,
    // Moto por la que se pregunta en el diálogo de confirmación.
    val motoAEliminar: Moto? = null,
    // Ya no le queda ninguna moto: se le manda a registrar una.
    val sinMotos: Boolean = false
) {
    /** Puede registrar otra si tiene menos de 2 entre PENDIENTE y APROBADA. */
    val puedeRegistrarOtra: Boolean
        get() = motos.count { it.estado == "PENDIENTE" || it.estado == "APROBADA" } < MAX_MOTOS

    /** La barra inferior (Mi QR / Historial) solo aparece con al menos una moto aprobada. */
    val tieneAprobada: Boolean
        get() = motos.any { it.estado == "APROBADA" }
}
