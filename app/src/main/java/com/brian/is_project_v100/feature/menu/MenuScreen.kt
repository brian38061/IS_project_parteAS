package com.brian.is_project_v100.feature.menu

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brian.is_project_v100.ui.components.CheckpointBadge

@Composable
fun MenuScreen(
    nombreEntrada: String,
    entradasHoy: Int,
    salidasHoy: Int,
    onEscanearClick: () -> Unit,
    onIncidenciaClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }
    var escanearExpandido by remember { mutableStateOf(false) }
    var incidenciaExpandido by remember { mutableStateOf(false) }

    BackHandler { mostrarDialogoCerrarSesion = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                escanearExpandido = false
                incidenciaExpandido = false
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        CheckpointBadge(nombreEntrada = nombreEntrada)

        Text(text = "Hola, Guardia", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$entradasHoy", style = MaterialTheme.typography.headlineMedium)
                    Text(text = "Entradas hoy", style = MaterialTheme.typography.bodySmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$salidasHoy", style = MaterialTheme.typography.headlineMedium)
                    Text(text = "Salidas hoy", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            onClick = {
                if (escanearExpandido) onEscanearClick() else escanearExpandido = true
            },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .height(if (escanearExpandido) 150.dp else 70.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (escanearExpandido) {
                    Icon(
                        imageVector = Icons.Default.CenterFocusStrong,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Toca de nuevo para escanear",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Escanear QR",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            onClick = {
                if (incidenciaExpandido) onIncidenciaClick() else incidenciaExpandido = true
            },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .height(if (incidenciaExpandido) 80.dp else 52.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (incidenciaExpandido) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Toca de nuevo",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "Levantar incidencia",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (mostrarDialogoCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCerrarSesion = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Vas a salir y tendrás que volver a iniciar sesión.") },
            confirmButton = {
                TextButton(onClick = onCerrarSesion) { Text("Sí, cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCerrarSesion = false }) { Text("Cancelar") }
            }
        )
    }
}