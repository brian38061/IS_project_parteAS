package com.brian.is_project_v100.feature.scanner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar

@Composable
fun ScannerScreen(
    nombreEntrada: String,
    onQrEscaneado: (correoOwner: String) -> Unit,
    onBackAlMenu: () -> Unit
) {
    BackHandler(onBack = onBackAlMenu)

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(onBack = onBackAlMenu)

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)
            Text(text = "Lector QR (modo prueba)", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onQrEscaneado("alumno.prueba@ipn.mx") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simular escaneo de QR")
            }
        }
    }
}