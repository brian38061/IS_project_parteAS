package com.brian.is_project_v100.feature.checkpoint

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.ScreenTopBar

@Composable
fun CheckpointScreen(
    onEntradaConfirmada: (nombreEntrada: String) -> Unit,
    onRegresarALogin: () -> Unit,
    viewModel: CheckpointViewModel = viewModel()
) {
    BackHandler(onBack = onRegresarALogin)

    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(onBack = onRegresarALogin)

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "¿En qué entrada estás hoy?", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(20.dp))

            state.entradas.forEach { entrada ->
                val seleccionada = state.entradaSeleccionada?.id == entrada.id

                Card(
                    onClick = { viewModel.seleccionarEntrada(entrada) },
                    border = if (seleccionada) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = entrada.imagenRes),
                            contentDescription = entrada.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = entrada.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(text = entrada.direccion, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    state.entradaSeleccionada?.let { onEntradaConfirmada(it.nombre) }
                },
                enabled = state.entradaSeleccionada != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continuar")
            }
        }
    }
}