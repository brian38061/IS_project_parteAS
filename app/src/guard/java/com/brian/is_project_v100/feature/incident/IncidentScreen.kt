package com.brian.is_project_v100.feature.incident

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.DialogoApp
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*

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

    val coloresCampo = coloresCampoUser()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = viewModel::intentarSalir, titulo = "Incidencia")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)
            Text(
                text = "Levantar incidencia",
                color = TextoPrincipal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = state.tipo,
                onValueChange = viewModel::onTipoChange,
                label = { Text("Tipo de incidencia") },
                modifier = Modifier.fillMaxWidth(),
                colors = coloresCampo
            )

            OutlinedTextField(
                value = state.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = coloresCampo
            )

            Spacer(modifier = Modifier.height(6.dp))

            BotonPrimarioApp(texto = "Registrar", onClick = viewModel::intentarRegistrar)
        }
    }

    if (state.mostrarDialogoDescarte) {
        DialogoApp(
            titulo = "¿Descartar reporte?",
            texto = "Tienes información sin guardar. ¿Quieres descartar este reporte de incidencia?",
            textoConfirmar = "Sí, descartar",
            colorConfirmar = ErrorRojo,
            onConfirmar = viewModel::confirmarDescarte,
            textoCancelar = "Cancelar",
            onCancelar = viewModel::cancelarDescarte
        )
    }
}
