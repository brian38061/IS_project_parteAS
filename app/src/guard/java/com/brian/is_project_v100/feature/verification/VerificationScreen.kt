package com.brian.is_project_v100.feature.verification

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.BotonSecundarioApp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun VerificationScreen(
    nombreEntrada: String,
    correoOwner: String,
    onConfirmarEntrada: () -> Unit,
    onConfirmarSalida: () -> Unit,
    onBackAlMenu: () -> Unit
) {
    BackHandler(onBack = onBackAlMenu)

    val horaActual = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = onBackAlMenu, titulo = "Ficha de verificación")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)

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
                        text = "Alumno de Prueba",
                        color = TextoPrincipal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    InsigniaValido()
                }
                HorizontalDivider(color = Divisor)
                Dato(etiqueta = "Correo institucional", valor = correoOwner)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    EtiquetaDato("Placa")
                    Text(
                        "ABC-123",
                        color = TextoPrincipal,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.24.sp
                    )
                }
                HorizontalDivider(color = Divisor)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Dato(etiqueta = "Hora", valor = horaActual, modifier = Modifier.weight(1f))
                    Dato(etiqueta = "Punto de control", valor = nombreEntrada, modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonPrimarioApp(texto = "Confirmar entrada", onClick = onConfirmarEntrada)
                BotonSecundarioApp(texto = "Confirmar salida", onClick = onConfirmarSalida)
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
        Text("Válido", color = EstadoVerdeTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
