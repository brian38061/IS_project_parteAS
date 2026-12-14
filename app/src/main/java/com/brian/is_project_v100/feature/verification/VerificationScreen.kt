package com.brian.is_project_v100.feature.verification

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
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.MotoCaseta
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.ResultUiState
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.BotonSecundarioApp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*

/** Ficha con los datos reales del QR: el guardia confirma la entrada o salida (la hora la pone el servidor). */
@Composable
fun VerificationScreen(
    nombreEntrada: String,
    token: String,
    validacion: ValidacionQr,
    onResultado: (ResultUiState) -> Unit,
    onIncidencia: (placa: String?) -> Unit,
    onBackAlMenu: () -> Unit,
    viewModel: VerificationViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(enabled = !state.enviando, onBack = onBackAlMenu)

    LaunchedEffect(token) {
        viewModel.iniciar(token, validacion)
    }

    LaunchedEffect(state.resultado) {
        state.resultado?.let {
            viewModel.onNavegacionHecha()
            onResultado(it)
        }
    }

    // Antes de que iniciar() cargue esta ficha, el estado puede traer la anterior.
    val datos = state.validacion?.takeIf { state.token == token } ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = { if (!state.enviando) onBackAlMenu() }, titulo = "Ficha de verificación")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)

            if (state.motoSeleccionada != null) {
                EtiquetaTipo(esEntrada = state.esEntrada)
            } else {
                Text("Selecciona la motocicleta presentada", color = TextoPrincipal, fontWeight = FontWeight.SemiBold)
            }

            val forma = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(forma)
                    .background(Color.White)
                    .border(1.dp, Borde, forma)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = datos.nombre,
                        color = TextoPrincipal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    InsigniaValido()
                }
                HorizontalDivider(color = Divisor)
                Dato(etiqueta = "Correo institucional", valor = datos.correo)
                Dato(etiqueta = "Caseta", valor = nombreEntrada)
            }

            val eligeMoto = state.motos.size > 1
            Text(
                text = when {
                    eligeMoto -> "Toca la motocicleta que tienes enfrente"
                    state.esEntrada -> "Motocicleta"
                    else -> "Motocicleta con la que entró"
                },
                color = TextoPrincipal,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            state.motos.forEach { moto ->
                TarjetaMoto(
                    moto = moto,
                    seleccionada = moto.id == state.motoSeleccionadaId,
                    seleccionable = eligeMoto,
                    onClick = { viewModel.seleccionarMoto(moto.id) }
                )
            }

            if (state.esEntrada && state.motoSeleccionada != null) {
                Text("Evidencias de entrada", color = TextoPrincipal, fontWeight = FontWeight.SemiBold)
                CapturarFoto("foto de la motocicleta",state.fotoMoto!=null,!state.enviando && !state.capturando,
                    viewModel::fotoMoto,viewModel::fotoError,viewModel::capturando)
                CapturarFoto("foto de la placa",state.fotoPlaca!=null,!state.enviando && !state.capturando,
                    viewModel::fotoPlaca,viewModel::fotoError,viewModel::capturando)
            }
            state.errorMessage?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }
            Spacer(modifier = Modifier.height(4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonPrimarioApp(
                    texto = if (state.esEntrada) "Confirmar entrada" else "Confirmar salida",
                    onClick = { viewModel.confirmar(nombreEntrada) },
                    enabled = state.puedeConfirmar,
                    isLoading = state.enviando
                )
                BotonSecundarioApp(
                    texto = "Levantar incidencia",
                    onClick = { onIncidencia(state.motoSeleccionada?.placa ?: state.motos.singleOrNull()?.placa) },
                    enabled = !state.enviando
                )
            }
        }
    }
}

/** Etiqueta grande para que el guardia vea de un vistazo si es entrada o salida. */
@Composable
private fun EtiquetaTipo(esEntrada: Boolean) {
    val fondo = if (esEntrada) EstadoVerdeFondo else Color(0xFFE6F3F7)
    val colorTexto = if (esEntrada) EstadoVerdeTexto else TextoSobreAzul
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (esEntrada) "ENTRADA" else "SALIDA",
            color = colorTexto,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )
    }
}

@Composable
private fun TarjetaMoto(moto: MotoCaseta, seleccionada: Boolean, seleccionable: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = seleccionable,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada && seleccionable) Color(0xFFE6F3F7) else Color.White,
            disabledContainerColor = Color.White
        ),
        border = if (seleccionada && seleccionable) BorderStroke(2.dp, AzulProfundo) else BorderStroke(1.dp, Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FondoFoto),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.TwoWheeler, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                EtiquetaDato("Placa")
                Text(
                    moto.placa,
                    color = TextoPrincipal,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.9.sp
                )
                Text(moto.tipo, color = TextoSobreAzul, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                val detalle = listOf("${moto.marca} ${moto.modelo}".trim(), moto.color).filter { it.isNotBlank() }
                if (detalle.isNotEmpty()) {
                    Text(detalle.joinToString(" · "), color = TextoSecundario, fontSize = 14.sp)
                }
            }
            if (seleccionada && seleccionable) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = "Elegida", tint = AzulProfundo, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun InsigniaValido() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(EstadoVerdeFondo)
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(EstadoVerdePunto)
        )
        Text("QR válido", color = EstadoVerdeTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        EtiquetaDato(etiqueta)
        Text(valor, color = TextoPrincipal, fontSize = 15.sp)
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
