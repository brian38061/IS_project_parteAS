package com.brian.is_project_v100.feature.user.historial

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

private val SalidaFondo = Color(0xFFE6F3F7)

@Composable
fun HistorialScreen(
    onIrAQr: () -> Unit,
    onIrAMiMoto: () -> Unit,
    onIrAPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: HistorialViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = onIrAQr)

    // Se recarga cada vez que se abre la pantalla: el ViewModel sobrevive a la navegación.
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
                "Mi historial",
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

        Row(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipFiltro("Todo", state.filtro == FiltroHistorial.TODO) {
                viewModel.onFiltroChange(FiltroHistorial.TODO)
            }
            ChipFiltro("Entradas", state.filtro == FiltroHistorial.ENTRADAS) {
                viewModel.onFiltroChange(FiltroHistorial.ENTRADAS)
            }
            ChipFiltro("Salidas", state.filtro == FiltroHistorial.SALIDAS) {
                viewModel.onFiltroChange(FiltroHistorial.SALIDAS)
            }
        }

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

                state.filasVisibles.isEmpty() -> Text(
                    text = when (state.filtro) {
                        FiltroHistorial.TODO -> "Aún no tienes entradas ni salidas registradas."
                        FiltroHistorial.ENTRADAS -> "No tienes entradas registradas."
                        FiltroHistorial.SALIDAS -> "No tienes salidas registradas."
                    },
                    color = TextoSecundario,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                )

                else -> ListaHistorial(state.filasVisibles)
            }
        }

        BarraNavegacionUser(
            pestanaActiva = PestanaUser.HISTORIAL,
            onIrAQr = onIrAQr,
            onIrAMoto = onIrAMiMoto,
            onIrAHistorial = {}
        )
    }
}

@Composable
private fun ListaHistorial(filas: List<FilaHistorial>) {
    // Las filas ya vienen ordenadas (la más reciente primero); se agrupan por día conservando ese orden.
    val porDia = filas.groupBy { it.dia }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        porDia.entries.forEachIndexed { indice, (dia, filasDelDia) ->
            item(key = "dia-$dia") {
                Text(
                    dia.uppercase(),
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.96.sp,
                    modifier = Modifier.padding(top = if (indice == 0) 0.dp else 6.dp)
                )
            }
            items(filasDelDia) { fila ->
                TarjetaEvento(fila)
            }
        }
        item(key = "nota") {
            Text(
                "La hora la registra el servidor al momento del escaneo.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun TarjetaEvento(fila: FilaHistorial) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Color.White)
            .border(1.dp, Borde, forma)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (fila.esEntrada) EstadoVerdeFondo else SalidaFondo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (fila.esEntrada) Icons.AutoMirrored.Outlined.Login else Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                tint = if (fila.esEntrada) EstadoVerdeTexto else AzulProfundo,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                if (fila.esEntrada) "Entrada" else "Salida",
                color = TextoPrincipal,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(fila.caseta, color = TextoSecundario, fontSize = 13.sp)
            fila.placa?.let {
                Text("Placa $it", color = TextoSecundario, fontSize = 12.sp)
            }
        }
        Text(
            fila.hora,
            color = TextoPrincipal,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChipFiltro(texto: String, activo: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(if (activo) AzulPastel else Color.White)
            .border(1.dp, if (activo) AzulPastel else Borde, CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto,
            color = if (activo) TextoSobreAzul else TextoPrincipal,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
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
