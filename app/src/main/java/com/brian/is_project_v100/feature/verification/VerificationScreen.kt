package com.brian.is_project_v100.feature.verification

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VerificationScreen(
    nombreEntrada: String,
    correoOwner: String,
    onConfirmarEntrada: () -> Unit,
    onConfirmarSalida: () -> Unit,
    onBackAlMenu: () -> Unit
) {
    BackHandler(onBack = onBackAlMenu)

    val horaActual = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(onBack = onBackAlMenu)

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)
            Text(text = "Ficha de verificación", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Alumno de Prueba", style = MaterialTheme.typography.titleMedium)
            Text(text = "Correo institucional: $correoOwner", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Placa: ABC-123", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Estado: Válido", color = MaterialTheme.colorScheme.primary)

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Hora: $horaActual", style = MaterialTheme.typography.bodySmall)
            Text(text = "Punto de control: $nombreEntrada", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onConfirmarEntrada, modifier = Modifier.fillMaxWidth()) {
                Text("Confirmar entrada")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onConfirmarSalida, modifier = Modifier.fillMaxWidth()) {
                Text("Confirmar salida")
            }
        }
    }
}