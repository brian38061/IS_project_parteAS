package com.brian.is_project_v100.feature.checkpoint

import com.brian.is_project_v100.R
import com.brian.is_project_v100.data.CASETAS

data class Entrada(val id: String, val nombre: String, val direccion: String, val imagenRes: Int)

// Los nombres son los del servidor (CASETAS): se mandan tal cual en cada escaneo.
data class CheckpointUiState(
    val entradas: List<Entrada> = listOf(
        Entrada("1", CASETAS[0], "Eje Central Lázaro Cárdenas", R.drawable.imagen1),
        Entrada("2", CASETAS[1], "Av. Wilfrido Massieu", R.drawable.imagen2)
    ),
    val entradaSeleccionada: Entrada? = null
)