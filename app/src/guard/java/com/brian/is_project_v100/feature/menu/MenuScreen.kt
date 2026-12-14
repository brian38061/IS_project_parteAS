package com.brian.is_project_v100.feature.menu

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.DialogoApp
import com.brian.is_project_v100.ui.user.*

@Composable
fun MenuScreen(
    nombreGuardia: String,
    nombreEntrada: String,
    onEscanearClick: () -> Unit,
    onIncidenciaClick: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MenuViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Se recarga cada vez que se vuelve al menú (después de cada escaneo).
    LaunchedEffect(nombreEntrada) {
        viewModel.cargar(nombreEntrada)
    }

    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }
    var escanearExpandido by remember { mutableStateOf(false) }
    var incidenciaExpandido by remember { mutableStateOf(false) }

    BackHandler { mostrarDialogoCerrarSesion = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                escanearExpandido = false
                incidenciaExpandido = false
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (nombreGuardia.isBlank()) "Hola" else "Hola, $nombreGuardia",
                    color = TextoPrincipal,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            HorizontalDivider(color = Borde)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)

            val formaTarjeta = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(formaTarjeta)
                    .background(Color.White)
                    .border(1.dp, Borde, formaTarjeta)
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Contador(valor = state.entradasHoy, etiqueta = "Entradas hoy")
                Box(
                    Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(Divisor)
                )
                Contador(valor = state.salidasHoy, etiqueta = "Salidas hoy")
            }

            state.errorCarga?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = ErrorRojo,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { viewModel.cargar(nombreEntrada) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                onClick = {
                    if (escanearExpandido) onEscanearClick() else escanearExpandido = true
                },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AzulPastel),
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
                            imageVector = Icons.Outlined.CenterFocusStrong,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = TextoSobreAzul
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toca de nuevo para escanear",
                            color = TextoSobreAzul,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Escanear QR",
                            color = TextoSobreAzul,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                onClick = {
                    if (incidenciaExpandido) onIncidenciaClick() else incidenciaExpandido = true
                },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, AzulProfundo),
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
                            imageVector = Icons.AutoMirrored.Outlined.Assignment,
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                            tint = AzulProfundo
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Toca de nuevo",
                            color = AzulProfundo,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "Levantar incidencia",
                            color = AzulProfundo,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogoCerrarSesion) {
        DialogoApp(
            titulo = "¿Cerrar sesión?",
            texto = "Vas a salir y tendrás que volver a iniciar sesión.",
            textoConfirmar = "Sí, cerrar sesión",
            colorConfirmar = ErrorRojo,
            onConfirmar = onCerrarSesion,
            textoCancelar = "Cancelar",
            onCancelar = { mostrarDialogoCerrarSesion = false }
        )
    }
}

@Composable
private fun Contador(valor: Int?, etiqueta: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor?.toString() ?: "–",
            color = TextoPrincipal,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = etiqueta.uppercase(),
            color = TextoSecundario,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.72.sp
        )
    }
}
