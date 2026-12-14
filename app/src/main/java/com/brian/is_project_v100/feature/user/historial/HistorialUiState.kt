package com.brian.is_project_v100.feature.user.historial

enum class FiltroHistorial { TODO, ENTRADAS, SALIDAS }

// Un evento ya listo para mostrarse: la fecha y hora se formatean en el ViewModel.
data class FilaHistorial(
    val esEntrada: Boolean,
    val caseta: String,
    val placa: String?,
    val hora: String,
    val dia: String
)

data class HistorialUiState(
    val isLoading: Boolean = true,
    val filas: List<FilaHistorial> = emptyList(),
    val filtro: FiltroHistorial = FiltroHistorial.TODO,
    val errorCarga: String? = null,
    val sesionExpirada: Boolean = false
) {
    val filasVisibles: List<FilaHistorial>
        get() = when (filtro) {
            FiltroHistorial.TODO -> filas
            FiltroHistorial.ENTRADAS -> filas.filter { it.esEntrada }
            FiltroHistorial.SALIDAS -> filas.filter { !it.esEntrada }
        }
}
