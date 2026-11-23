package com.brian.is_project_v100.feature.checkpoint

import com.brian.is_project_v100.R

data class Entrada(val id: String, val nombre: String, val direccion: String, val imagenRes: Int)

data class CheckpointUiState(
    val entradas: List<Entrada> = listOf(
        Entrada("1", "Entrada 1", "Eje Central", R.drawable.imagen1),
        Entrada("2", "Entrada 2", "Av. Wilfrido Massieu", R.drawable.imagen2)
    ),
    val entradaSeleccionada: Entrada? = null
)