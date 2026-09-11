package com.brian.is_project_v100.feature.incident

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar

@Composable
fun IncidentScreen(
    nombreEntrada: String,
    onIncidenciaRegistrada: () -> Unit,
    viewModel: IncidentViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.registrada, state.salir) {
        if (state.registrada || state.salir) onIncidenciaRegistrada()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(onBack = viewModel::intentarSalir)

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)
            Text(text = "Levantar incidencia", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.tipo,
                onValueChange = viewModel::onTipoChange,
                label = { Text("Tipo de incidencia") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = viewModel::intentarRegistrar, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar")
            }
        }
    }

    if (state.mostrarDialogoDescarte) {
        AlertDialog(
            onDismissRequest = viewModel::cancelarDescarte,
            title = { Text("¿Descartar reporte?") },
            text = { Text("Tienes información sin guardar. ¿Quieres descartar este reporte de incidencia?") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmarDescarte) { Text("Sí, descartar") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarDescarte) { Text("Cancelar") }
            }
        )
    }
}