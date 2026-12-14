package com.brian.is_project_v100.feature.user.revision

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.user.*

/**
 * [PROVISIONAL] Se muestra cuando el servidor deja la cuenta en revisión (app.registro.requiere-aprobacion).
 * Es solo un mensaje fijo: no tiene estado ni llama al servidor, por eso no lleva UiState ni ViewModel.
 */
@Composable
fun CuentaEnRevisionScreen(onIrALogin: () -> Unit, motivo: String? = null) {
    BackHandler(onBack = onIrALogin)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(1.dp, Borde, RoundedCornerShape(18.dp))
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(EstadoAmbarFondo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HourglassTop,
                    contentDescription = null,
                    tint = EstadoAmbarTexto,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                "Cuenta en revisión",
                color = TextoPrincipal,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                "Recibimos tus datos y documentos. Un administrador revisará tu solicitud; cuando la apruebe podrás iniciar sesión con tu correo y contraseña. No necesitas un código por correo.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center
            )
            motivo?.takeIf { it.isNotBlank() }?.let { Text(it, color = TextoSecundario, textAlign = TextAlign.Center) }
            Spacer(Modifier.height(6.dp))
            BotonPrimarioApp(texto = "Ir a iniciar sesión", onClick = onIrALogin)
        }
    }
}
