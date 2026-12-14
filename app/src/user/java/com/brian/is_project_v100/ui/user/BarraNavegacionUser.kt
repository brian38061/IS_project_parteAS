package com.brian.is_project_v100.ui.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

enum class PestanaUser { MI_QR, MI_MOTO, HISTORIAL }

@Composable
fun BarraNavegacionUser(
    pestanaActiva: PestanaUser,
    onIrAQr: () -> Unit,
    onIrAMoto: () -> Unit,
    onIrAHistorial: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = Borde)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 14.dp)
        ) {
            PestanaBarra(
                texto = "Mi QR",
                icono = Icons.Outlined.QrCode2,
                activa = pestanaActiva == PestanaUser.MI_QR,
                onClick = onIrAQr,
                modifier = Modifier.weight(1f)
            )
            PestanaBarra(
                texto = "Mis motos",
                icono = Icons.Outlined.TwoWheeler,
                activa = pestanaActiva == PestanaUser.MI_MOTO,
                onClick = onIrAMoto,
                modifier = Modifier.weight(1f)
            )
            PestanaBarra(
                texto = "Historial",
                icono = Icons.Outlined.History,
                activa = pestanaActiva == PestanaUser.HISTORIAL,
                onClick = onIrAHistorial,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PestanaBarra(
    texto: String,
    icono: ImageVector,
    activa: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (activa) AzulProfundo else TextoSecundario
    Column(
        modifier = modifier
            .clickable(enabled = !activa, role = Role.Tab, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
