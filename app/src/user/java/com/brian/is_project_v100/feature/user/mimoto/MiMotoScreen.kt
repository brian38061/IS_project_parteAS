package com.brian.is_project_v100.feature.user.mimoto

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.MotoResponse
import com.brian.is_project_v100.ui.user.*

@Composable
fun MiMotoScreen(
    onIrAQr: () -> Unit,
    onIrAHistorial: () -> Unit,
    onBajaExitosa: () -> Unit,
    onIrAPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MiMotoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = onCerrarSesion)

    // Se recarga cada vez que se abre la pantalla: el ViewModel sobrevive a la navegación
    // (y al cambio de cuenta), así que no basta con cargar una sola vez.
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(state.bajaExitosa) {
        if (state.bajaExitosa) {
            viewModel.onNavegacionHecha()
            onBajaExitosa()
        }
    }

    LaunchedEffect(state.sesionExpirada) {
        if (state.sesionExpirada) {
            Toast.makeText(context, "Tu sesión expiró", Toast.LENGTH_LONG).show()
            viewModel.onNavegacionHecha()
            onCerrarSesion()
        }
    }

    val moto = state.moto

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .height(64.dp)
                .padding(start = 20.dp, end = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mi motocicleta",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onIrAPerfil, enabled = !state.isProcesando) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = "Mi perfil",
                    tint = TextoPrincipal,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        HorizontalDivider(color = Borde)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(
                    color = AzulProfundo,
                    modifier = Modifier.align(Alignment.Center)
                )

                state.errorCarga != null -> ErrorCarga(
                    mensaje = state.errorCarga.orEmpty(),
                    onReintentar = viewModel::cargar,
                    modifier = Modifier.align(Alignment.Center)
                )

                moto != null -> ContenidoMoto(
                    moto = moto,
                    isProcesando = state.isProcesando,
                    errorAccion = state.errorAccion,
                    onPedirBaja = viewModel::onPedirBaja,
                    onRegistrarDeNuevo = viewModel::darDeBaja
                )
            }
        }

        if (moto?.estado == "APROBADA" && !state.isLoading) {
            BarraNavegacionUser(
                pestanaActiva = PestanaUser.MI_MOTO,
                onIrAQr = onIrAQr,
                onIrAMoto = {},
                onIrAHistorial = onIrAHistorial
            )
        }
    }

    if (state.mostrarDialogoBaja) {
        AlertDialog(
            onDismissRequest = viewModel::onCancelarDialogo,
            title = { Text("¿Dar de baja esta motocicleta?") },
            text = { Text("Tu QR dejará de servir. Tu historial se conserva y podrás registrar otra moto después.") },
            confirmButton = {
                TextButton(
                    onClick = viewModel::darDeBaja,
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRojo)
                ) {
                    Text("Dar de baja", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::onCancelarDialogo,
                    colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo)
                ) {
                    Text("Cancelar")
                }
            },
            containerColor = Color.White,
            titleContentColor = TextoPrincipal,
            textContentColor = TextoSecundario
        )
    }
}

@Composable
private fun ContenidoMoto(
    moto: MotoResponse,
    isProcesando: Boolean,
    errorAccion: String?,
    onPedirBaja: () -> Unit,
    onRegistrarDeNuevo: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InsigniaEstado(moto.estado)

        TarjetaMoto(moto)

        when (moto.estado) {
            "APROBADA" -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                errorAccion?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }
                BotonAccionBorde(
                    texto = "Dar de baja esta motocicleta",
                    isProcesando = isProcesando,
                    onClick = onPedirBaja
                )
                Text(
                    "Tu historial se conserva. Tu QR deja de servir y podrás registrar otra moto después.",
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            "RECHAZADA" -> {
                CajaAviso(
                    fondo = EstadoRojoFondo,
                    borde = EstadoRojoPunto.copy(alpha = 0.35f),
                    colorTexto = EstadoRojoTexto,
                    titulo = "Motivo del rechazo",
                    texto = moto.motivoRechazo?.takeIf { it.isNotBlank() }
                        ?: "El administrador no indicó un motivo."
                )
                errorAccion?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }
                Button(
                    onClick = onRegistrarDeNuevo,
                    enabled = !isProcesando,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPastel,
                        contentColor = TextoSobreAzul,
                        disabledContainerColor = AzulPastel.copy(alpha = 0.5f),
                        disabledContentColor = TextoSobreAzul.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isProcesando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = TextoSobreAzul
                        )
                    } else {
                        Text("Registrar de nuevo", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            else -> {
                CajaAviso(
                    fondo = Color(0xFFE6F3F7),
                    borde = Color(0xFFB7DCE8),
                    colorTexto = TextoSobreAzul,
                    titulo = null,
                    texto = "Un administrador está revisando tu tarjeta de circulación. Tu QR se activa cuando la aprueben."
                )
                errorAccion?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }
                BotonAccionBorde(
                    texto = "Cancelar solicitud",
                    isProcesando = isProcesando,
                    onClick = onPedirBaja
                )
            }
        }
    }
}

private data class EstiloInsignia(val texto: String, val fondo: Color, val colorTexto: Color, val punto: Color)

@Composable
private fun InsigniaEstado(estado: String) {
    val (texto, fondo, colorTexto, punto) = when (estado) {
        "APROBADA" -> EstiloInsignia("Aprobada", EstadoVerdeFondo, EstadoVerdeTexto, EstadoVerdePunto)
        "RECHAZADA" -> EstiloInsignia("Rechazada", EstadoRojoFondo, EstadoRojoTexto, EstadoRojoPunto)
        else -> EstiloInsignia("En revisión", EstadoAmbarFondo, EstadoAmbarTexto, EstadoAmbarPunto)
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(punto)
        )
        Text(
            texto,
            color = colorTexto,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaMoto(moto: MotoResponse) {
    val forma = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Color.White)
            .border(1.dp, Borde, forma)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .background(FondoFoto),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.TwoWheeler,
                contentDescription = "Foto de la motocicleta",
                tint = TextoSecundario,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                EtiquetaDato("Placa")
                Text(
                    moto.placa,
                    color = TextoPrincipal,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.24.sp
                )
            }
            HorizontalDivider(color = Divisor)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    EtiquetaDato("Marca y modelo")
                    Text("${moto.marca} ${moto.modelo}", color = TextoPrincipal, fontSize = 15.sp)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    EtiquetaDato("Color")
                    Text(moto.color, color = TextoPrincipal, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun EtiquetaDato(texto: String) {
    Text(
        texto.uppercase(),
        color = TextoSecundario,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.72.sp
    )
}

@Composable
private fun CajaAviso(
    fondo: Color,
    borde: Color,
    colorTexto: Color,
    titulo: String?,
    texto: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(fondo)
            .border(1.dp, borde, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        titulo?.let {
            Text(it, color = colorTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(texto, color = colorTexto, fontSize = 13.sp)
    }
}

@Composable
private fun BotonAccionBorde(
    texto: String,
    isProcesando: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !isProcesando,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (isProcesando) AzulProfundo.copy(alpha = 0.4f) else AzulProfundo),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AzulProfundo,
            disabledContentColor = AzulProfundo.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isProcesando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = AzulProfundo
            )
        } else {
            Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ErrorCarga(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(mensaje, color = TextoPrincipal, fontSize = 15.sp, textAlign = TextAlign.Center)
        Button(
            onClick = onReintentar,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPastel,
                contentColor = TextoSobreAzul
            ),
            modifier = Modifier.height(52.dp)
        ) {
            Text("Reintentar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
