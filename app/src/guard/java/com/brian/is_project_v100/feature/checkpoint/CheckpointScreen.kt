package com.brian.is_project_v100.feature.checkpoint

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*

@Composable
fun CheckpointScreen(
    onEntradaConfirmada: (nombreEntrada: String) -> Unit,
    onRegresarALogin: () -> Unit,
    viewModel: CheckpointViewModel = viewModel()
) {
    BackHandler(onBack = onRegresarALogin)

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = onRegresarALogin, titulo = "Punto de control")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "¿En qué entrada estás hoy?",
                color = TextoPrincipal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            state.entradas.forEach { entrada ->
                val seleccionada = state.entradaSeleccionada?.id == entrada.id

                Card(
                    onClick = { viewModel.seleccionarEntrada(entrada) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionada) Color(0xFFE6F3F7) else Color.White
                    ),
                    border = if (seleccionada) BorderStroke(2.dp, AzulProfundo) else BorderStroke(1.dp, Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = entrada.imagenRes),
                            contentDescription = entrada.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = entrada.nombre,
                                color = TextoPrincipal,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(text = entrada.direccion, color = TextoSecundario, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            BotonPrimarioApp(
                texto = "Continuar",
                onClick = {
                    state.entradaSeleccionada?.let { onEntradaConfirmada(it.nombre) }
                },
                enabled = state.entradaSeleccionada != null
            )
        }
    }
}
