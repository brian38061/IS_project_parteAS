package com.brian.is_project_v100.feature.incident

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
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
    placaInicial: String?,
    tipoSugerido: String?,
    onIncidenciaRegistrada: () -> Unit,
    onSalir: () -> Unit,
    viewModel: IncidentViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = viewModel::intentarSalir)

    LaunchedEffect(Unit) {
        viewModel.iniciar(placaInicial, tipoSugerido)
    }

    LaunchedEffect(state.registrada, state.salir) {
        when {
            state.registrada -> {
                Toast.makeText(context, "Incidencia registrada", Toast.LENGTH_SHORT).show()
                viewModel.onNavegacionHecha()
                onIncidenciaRegistrada()
            }
            state.salir -> {
                viewModel.onNavegacionHecha()
                onSalir()
            }
        }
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
                .imePadding()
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

            Text("Tipo de incidencia", color = TextoPrincipal, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            val forma = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(forma)
                    .background(Color.White)
                    .border(1.dp, Borde, forma)
                    .padding(vertical = 6.dp)
            ) {
                TIPOS_INCIDENCIA.forEach { (valor, texto) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = state.tipo == valor,
                                enabled = !state.enviando,
                                role = Role.RadioButton,
                                onClick = { viewModel.onTipoChange(valor) }
                            )
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.tipo == valor,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = AzulProfundo)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(texto, color = TextoPrincipal, fontSize = 15.sp, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            OutlinedTextField(
                value = state.placa,
                onValueChange = viewModel::onPlacaChange,
                label = { Text("Placa (opcional)") },
                singleLine = true,
                enabled = !state.enviando,
                modifier = Modifier.fillMaxWidth(),
                colors = coloresCampo
            )

            OutlinedTextField(
                value = state.descripcion,
                onValueChange = viewModel::onDescripcionChange,
                label = { Text("Descripción") },
                placeholder = { Text("¿Qué pasó?") },
                enabled = !state.enviando,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = coloresCampo
            )

            state.errorMensaje?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }

            Spacer(modifier = Modifier.height(6.dp))

            BotonPrimarioApp(
                texto = "Registrar",
                onClick = { viewModel.intentarRegistrar(nombreEntrada) },
                isLoading = state.enviando
            )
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
