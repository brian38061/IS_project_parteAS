package com.brian.is_project_v100.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.user.AzulPastel
import com.brian.is_project_v100.ui.user.AzulProfundo
import com.brian.is_project_v100.ui.user.TextoPrincipal
import com.brian.is_project_v100.ui.user.TextoSecundario
import com.brian.is_project_v100.ui.user.TextoSobreAzul

// Botones y diálogo con el estilo de la app del usuario, para que las dos apps se vean iguales.

@Composable
fun BotonPrimarioApp(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AzulPastel,
            contentColor = TextoSobreAzul,
            disabledContainerColor = AzulPastel.copy(alpha = 0.5f),
            disabledContentColor = TextoSobreAzul.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = TextoSobreAzul
            )
        } else {
            Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BotonSecundarioApp(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, if (enabled) AzulProfundo else AzulProfundo.copy(alpha = 0.4f)),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AzulProfundo,
            disabledContentColor = AzulProfundo.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DialogoApp(
    titulo: String,
    texto: String,
    textoConfirmar: String,
    colorConfirmar: Color,
    onConfirmar: () -> Unit,
    textoCancelar: String,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton(
                onClick = onConfirmar,
                colors = ButtonDefaults.textButtonColors(contentColor = colorConfirmar)
            ) {
                Text(textoConfirmar, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancelar,
                colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo)
            ) {
                Text(textoCancelar)
            }
        },
        containerColor = Color.White,
        titleContentColor = TextoPrincipal,
        textContentColor = TextoSecundario
    )
}
