package com.brian.is_project_v100.feature.user.mimoto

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.MAX_MOTOS
import com.brian.is_project_v100.data.Moto
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.DialogoApp
import com.brian.is_project_v100.ui.user.*

/** "Mis motos": una tarjeta por moto (hasta 2 entre en revisión y aprobadas). */
@Composable
fun MiMotoScreen(
    onIrAQr: () -> Unit,
    onIrAHistorial: () -> Unit,
    onRegistrarOtra: () -> Unit,
    onSinMotos: () -> Unit,
    onIrAPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MiMotoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onCerrarSesion)

    // Se recarga cada vez que se abre la pantalla: el ViewModel sobrevive a la navegación
    // (y al cambio de cuenta), así que no basta con cargar una sola vez.
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(state.sinMotos) {
        if (state.sinMotos) {
            viewModel.onNavegacionHecha()
            onSinMotos()
        }
    }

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
                "Mis motos",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onIrAPerfil, enabled = state.idProcesando == null) {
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

                else -> ListaMotos(
                    state = state,
                    onPedirEliminar = viewModel::onPedirEliminar,
                    onRegistrarOtra = onRegistrarOtra
                )
            }
        }

        if (state.tieneAprobada && !state.isLoading) {
            BarraNavegacionUser(
                pestanaActiva = PestanaUser.MI_MOTO,
                onIrAQr = onIrAQr,
                onIrAMoto = {},
                onIrAHistorial = onIrAHistorial
            )
        }
    }

    state.motoAEliminar?.let { moto ->
        if (moto.estado == "APROBADA") {
            DialogoApp(
                titulo = "¿Dar de baja la moto ${moto.placa}?",
                texto = "Ya no podrás entrar con ella. Tu historial se conserva y podrás registrar otra moto después.",
                textoConfirmar = "Dar de baja",
                colorConfirmar = ErrorRojo,
                onConfirmar = viewModel::confirmarEliminar,
                textoCancelar = "Cancelar",
                onCancelar = viewModel::onCancelarDialogo
            )
        } else {
            DialogoApp(
                titulo = "¿Cancelar la solicitud de ${moto.placa}?",
                texto = "Se quitará de tu lista. Si la necesitas después, tendrás que registrarla de nuevo.",
                textoConfirmar = "Cancelar solicitud",
                colorConfirmar = ErrorRojo,
                onConfirmar = viewModel::confirmarEliminar,
                textoCancelar = "Regresar",
                onCancelar = viewModel::onCancelarDialogo
            )
        }
    }
}

@Composable
private fun ListaMotos(
    state: MiMotoUiState,
    onPedirEliminar: (Moto) -> Unit,
    onRegistrarOtra: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        state.errorAccion?.let { Text(it, color = ErrorRojo, fontSize = 13.sp) }

        state.motos.forEach { moto ->
            TarjetaMoto(
                moto = moto,
                procesando = state.idProcesando == moto.id,
                habilitada = state.idProcesando == null,
                onEliminar = { onPedirEliminar(moto) }
            )
        }

        if (state.puedeRegistrarOtra) {
            BotonPrimarioApp(
                texto = "Registrar otra motocicleta",
                onClick = onRegistrarOtra,
                enabled = state.idProcesando == null
            )
        } else {
            Text(
                "Puedes tener hasta $MAX_MOTOS motocicletas entre aprobadas y en revisión. Para registrar otra, primero da de baja una.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TarjetaMoto(
    moto: Moto,
    procesando: Boolean,
    habilitada: Boolean,
    onEliminar: () -> Unit
) {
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FondoFoto),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.TwoWheeler,
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                EtiquetaDato("Placa")
                Text(
                    moto.placa,
                    color = TextoPrincipal,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.9.sp
                )
            }
            InsigniaEstado(moto.estado)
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

        when (moto.estado) {
            "RECHAZADA" -> CajaAviso(
                fondo = EstadoRojoFondo,
                borde = EstadoRojoPunto.copy(alpha = 0.35f),
                colorTexto = EstadoRojoTexto,
                titulo = "Motivo del rechazo",
                texto = moto.motivoRechazo?.takeIf { it.isNotBlank() }
                    ?: "El administrador no indicó un motivo."
            )
            "PENDIENTE" -> CajaAviso(
                fondo = Color(0xFFE6F3F7),
                borde = Color(0xFFB7DCE8),
                colorTexto = TextoSobreAzul,
                titulo = null,
                texto = "Un administrador está revisando tu tarjeta de circulación. Podrás entrar con esta moto cuando la aprueben."
            )
        }

        BotonAccionBorde(
            texto = if (moto.estado == "APROBADA") "Dar de baja" else "Cancelar solicitud",
            procesando = procesando,
            habilitado = habilitada,
            onClick = onEliminar
        )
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
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(punto)
        )
        Text(
            texto,
            color = colorTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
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
    procesando: Boolean,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (habilitado) AzulProfundo else AzulProfundo.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AzulProfundo,
            disabledContentColor = AzulProfundo.copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (procesando) {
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
        BotonPrimarioApp(texto = "Reintentar", onClick = onReintentar)
    }
}
