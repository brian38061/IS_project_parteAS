package com.brian.is_project_v100.feature.user.miqr

import android.app.Activity
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.QrResponse
import com.brian.is_project_v100.ui.user.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

@Composable
fun MiQrScreen(
    onIrAMiMoto: () -> Unit,
    onIrAHistorial: () -> Unit,
    onIrAPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: MiQrViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler(onBack = onCerrarSesion)

    // Bloquea capturas y grabaciones de pantalla solo mientras se muestra el QR.
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }

    // El QR rota solo mientras la pantalla está visible (se pausa en segundo plano).
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_START -> viewModel.iniciar()
                Lifecycle.Event.ON_STOP -> viewModel.detener()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            viewModel.detener()
        }
    }

    LaunchedEffect(state.sesionExpirada) {
        if (state.sesionExpirada) {
            Toast.makeText(context, "Tu sesión expiró", Toast.LENGTH_LONG).show()
            viewModel.onNavegacionHecha()
            onCerrarSesion()
        }
    }

    val qr = state.qr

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
                "Mi credencial",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onIrAPerfil) {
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
                qr != null -> ContenidoQr(
                    qr = qr,
                    segundosRestantes = state.segundosRestantes,
                    renovando = state.renovando
                )

                state.isLoading -> CircularProgressIndicator(
                    color = AzulProfundo,
                    modifier = Modifier.align(Alignment.Center)
                )

                state.motoNoAprobada -> Aviso(
                    mensaje = "Tu QR se activa cuando un administrador aprueba tu motocicleta.",
                    textoBoton = "Ver mis motos",
                    onClick = onIrAMiMoto,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> Aviso(
                    mensaje = state.errorCarga ?: "No se pudo generar tu QR",
                    textoBoton = "Reintentar",
                    onClick = viewModel::reintentar,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        BarraNavegacionUser(
            pestanaActiva = PestanaUser.MI_QR,
            onIrAQr = {},
            onIrAMoto = onIrAMiMoto,
            onIrAHistorial = onIrAHistorial
        )
    }
}

@Composable
private fun ContenidoQr(qr: QrResponse, segundosRestantes: Int, renovando: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Muestra este código al guardia en la caseta.",
            color = TextoPrincipal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        val forma = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(forma)
                .background(Color.White)
                .border(1.dp, Borde, forma)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            CodigoQr(token = qr.token, modifier = Modifier.size(250.dp))

            InsigniaVigencia(segundosRestantes = segundosRestantes, renovando = renovando)

            HorizontalDivider(color = Divisor)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    qr.nombre,
                    color = TextoPrincipal,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(qr.correo, color = TextoSecundario, fontSize = 13.sp, textAlign = TextAlign.Center)
                // El QR es por usuario: sirve para cualquiera de sus motos aprobadas (una o dos).
                Text(
                    qr.placas.orEmpty().joinToString("  ·  "),
                    color = AzulProfundo,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = TextoSecundario,
                modifier = Modifier.size(18.dp)
            )
            Text(
                "La captura de pantalla está bloqueada por seguridad.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun InsigniaVigencia(segundosRestantes: Int, renovando: Boolean) {
    val texto = if (renovando || segundosRestantes <= 0) {
        "Renovando código…"
    } else {
        "Vigente · se renueva en 00:%02d".format(segundosRestantes.coerceAtMost(59))
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(EstadoVerdeFondo)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(EstadoVerdePunto)
        )
        Text(texto, color = EstadoVerdeTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CodigoQr(token: String, modifier: Modifier = Modifier) {
    val matriz: BitMatrix = remember(token) {
        QRCodeWriter().encode(
            token,
            BarcodeFormat.QR_CODE,
            0,
            0,
            mapOf(
                EncodeHintType.MARGIN to 0,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
        )
    }
    Canvas(modifier = modifier.semantics { contentDescription = "Código QR de acceso" }) {
        // Celdas de pixeles enteros: sin líneas finas entre módulos que confundan al lector.
        val celda = kotlin.math.floor(size.minDimension / matriz.width)
        val margen = (size.minDimension - celda * matriz.width) / 2
        for (y in 0 until matriz.height) {
            for (x in 0 until matriz.width) {
                if (matriz[x, y]) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(margen + x * celda, margen + y * celda),
                        size = Size(celda, celda)
                    )
                }
            }
        }
    }
}

@Composable
private fun Aviso(
    mensaje: String,
    textoBoton: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(mensaje, color = TextoPrincipal, fontSize = 15.sp, textAlign = TextAlign.Center)
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPastel,
                contentColor = TextoSobreAzul
            ),
            modifier = Modifier.height(52.dp)
        ) {
            Text(textoBoton, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
