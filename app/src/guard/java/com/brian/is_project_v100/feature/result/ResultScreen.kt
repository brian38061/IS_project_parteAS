package com.brian.is_project_v100.feature.result

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.BotonSecundarioApp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*

/**
 * Resultado de un escaneo: entrada/salida registrada o el error con qué hacer después.
 * Solo muestra lo que le pasan (ya armado en el escáner o en la ficha); no llama al servidor,
 * por eso no tiene ViewModel.
 */
@Composable
fun ResultScreen(
    nombreEntrada: String,
    estado: ResultUiState,
    onEscanearOtro: () -> Unit,
    onIncidencia: (placa: String?, tipoSugerido: String?) -> Unit,
    onIrAlMenu: () -> Unit
) {
    BackHandler(onBack = onIrAlMenu)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = onIrAlMenu, titulo = "Resultado")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)

            when (estado) {
                is ResultUiState.Exito -> ContenidoExito(estado, onEscanearOtro, onIrAlMenu)
                is ResultUiState.Error -> ContenidoError(
                    estado = estado,
                    onReintentar = onEscanearOtro,
                    onIncidencia = { onIncidencia(estado.placa, estado.tipoIncidenciaSugerido) }
                )
            }
        }
    }
}

@Composable
private fun ContenidoExito(estado: ResultUiState.Exito, onEscanearOtro: () -> Unit, onIrAlMenu: () -> Unit) {
    val registro = estado.registro
    val esEntrada = registro.tipo == "ENTRADA"

    Encabezado(
        icono = Icons.Outlined.CheckCircle,
        fondoIcono = EstadoVerdeFondo,
        colorIcono = EstadoVerdePunto,
        titulo = if (esEntrada) "Entrada registrada" else "Salida registrada",
        texto = null
    )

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
        Dato("Nombre", registro.nombre)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            EtiquetaDato("Placa")
            Text(
                registro.placa,
                color = TextoPrincipal,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.24.sp
            )
        }
        HorizontalDivider(color = Divisor)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Dato("Hora", estado.hora, Modifier.weight(1f))
            Dato("Caseta", registro.caseta, Modifier.weight(1f))
        }
    }

    Spacer(Modifier.height(4.dp))
    BotonPrimarioApp(texto = "Escanear otro", onClick = onEscanearOtro)
    BotonSecundarioApp(texto = "Volver al menú", onClick = onIrAlMenu)
}

@Composable
private fun ContenidoError(estado: ResultUiState.Error, onReintentar: () -> Unit, onIncidencia: () -> Unit) {
    val sinConexion = estado.tipo == TipoErrorAcceso.SIN_CONEXION
    Encabezado(
        icono = if (sinConexion) Icons.Outlined.WifiOff else Icons.Outlined.ErrorOutline,
        fondoIcono = EstadoRojoFondo,
        colorIcono = EstadoRojoPunto,
        titulo = estado.titulo,
        texto = estado.mensaje
    )
    estado.placa?.let { placa ->
        Text(
            "Moto: $placa",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    Spacer(Modifier.height(4.dp))
    BotonPrimarioApp(texto = "Reintentar", onClick = onReintentar)
    BotonSecundarioApp(texto = "Levantar incidencia", onClick = onIncidencia)
}

@Composable
private fun Encabezado(icono: ImageVector, fondoIcono: Color, colorIcono: Color, titulo: String, texto: String?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(fondoIcono),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(40.dp))
        }
        Text(titulo, color = TextoPrincipal, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        texto?.let {
            Text(it, color = TextoSecundario, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
        }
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
