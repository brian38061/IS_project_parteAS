package com.brian.is_project_v100.feature.user.perfil

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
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
import com.brian.is_project_v100.data.Moto
import com.brian.is_project_v100.data.PerfilResponse
import com.brian.is_project_v100.ui.user.*

@Composable
fun PerfilScreen(
    onRegresar: () -> Unit,
    onIrAMiMoto: () -> Unit,
    onIrARegistrarMoto: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = onRegresar)

    // Se recarga cada vez que se abre la pantalla: el ViewModel sobrevive a la navegación
    // (y al cambio de cuenta), así que no basta con cargar una sola vez.
    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(state.sesionExpirada) {
        if (state.sesionExpirada) {
            Toast.makeText(context, "Tu sesión expiró", Toast.LENGTH_LONG).show()
            viewModel.onNavegacionHecha()
            onCerrarSesion()
        }
    }

    val perfil = state.perfil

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
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = onRegresar) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Regresar",
                    tint = TextoPrincipal,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                "Mi perfil",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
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
                    onCerrarSesion = onCerrarSesion,
                    modifier = Modifier.align(Alignment.Center)
                )

                perfil != null -> ContenidoPerfil(
                    perfil = perfil,
                    onIrAMiMoto = onIrAMiMoto,
                    onIrARegistrarMoto = onIrARegistrarMoto,
                    onCerrarSesion = onCerrarSesion
                )
            }
        }
    }
}

@Composable
private fun ContenidoPerfil(
    perfil: PerfilResponse,
    onIrAMiMoto: () -> Unit,
    onIrARegistrarMoto: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(AzulPastel),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        iniciales(perfil.nombre),
                        color = TextoSobreAzul,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    perfil.nombre,
                    color = TextoPrincipal,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                InsigniaVigencia(perfil.vigente)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, Borde, RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "CORREO INSTITUCIONAL",
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.72.sp
                )
                Text(perfil.correo, color = TextoPrincipal, fontSize = 15.sp)
            }

            Text(
                "Estos datos vienen del padrón del IPN y no se editan desde la app. Si hay un error, acude a la administración de la escuela.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Text(
                "MIS MOTOS",
                color = TextoSecundario,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.72.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
            val motos = perfil.motos.orEmpty()
            if (motos.isEmpty()) {
                TarjetaMoto(moto = null, onClick = onIrARegistrarMoto)
            } else {
                motos.forEach { moto -> TarjetaMoto(moto = moto, onClick = onIrAMiMoto) }
            }
        }

        // Cerrar sesión queda fijo abajo, como en el mockup.
        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCerrarSesion,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, ErrorRojo),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRojo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text("Cerrar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                "Control de acceso · ESCOM Zacatenco",
                color = TextoSecundario,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun InsigniaVigencia(vigente: Boolean) {
    val fondo = if (vigente) EstadoVerdeFondo else EstadoRojoFondo
    val colorTexto = if (vigente) EstadoVerdeTexto else EstadoRojoTexto
    val punto = if (vigente) EstadoVerdePunto else EstadoRojoPunto
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
            if (vigente) "Cuenta vigente" else "Cuenta no vigente",
            color = colorTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaMoto(moto: Moto?, onClick: () -> Unit) {
    val forma = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Color.White)
            .border(1.dp, Borde, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE6F3F7)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.TwoWheeler,
                contentDescription = null,
                tint = AzulProfundo,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (moto != null) {
                Text(
                    moto.placa,
                    color = TextoPrincipal,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.36.sp
                )
                Text(
                    "${moto.marca} ${moto.modelo} · ${textoEstado(moto.estado)}",
                    color = TextoSecundario,
                    fontSize = 13.sp
                )
            } else {
                Text(
                    "Sin motocicleta",
                    color = TextoPrincipal,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Toca para registrar una", color = TextoSecundario, fontSize = 13.sp)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ErrorCarga(
    mensaje: String,
    onReintentar: () -> Unit,
    onCerrarSesion: () -> Unit,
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
        TextButton(
            onClick = onCerrarSesion,
            colors = ButtonDefaults.textButtonColors(contentColor = ErrorRojo)
        ) {
            Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun textoEstado(estado: String): String = when (estado) {
    "APROBADA" -> "Aprobada"
    "RECHAZADA" -> "Rechazada"
    else -> "En revisión"
}

private fun iniciales(nombre: String): String =
    nombre.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
