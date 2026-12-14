package com.brian.is_project_v100.feature.user.verificar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.feature.user.recuperar.BarraSuperiorPaso
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.user.*

/** Confirmar el correo con el código de 6 dígitos (mismo estilo que el paso 2 de "Recuperar contraseña"). */
@Composable
fun VerificarCorreoScreen(
    correo: String,
    onSesionIniciada: (estadoMoto: String) -> Unit,
    onCuentaEnRevision: () -> Unit,
    onRegresar: () -> Unit,
    viewModel: VerificarCorreoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onRegresar)

    LaunchedEffect(correo) {
        viewModel.iniciar(correo)
    }

    LaunchedEffect(state.sesionIniciada, state.cuentaEnRevision) {
        when {
            state.sesionIniciada -> {
                val estadoMoto = state.estadoMoto
                viewModel.onNavegacionHecha()
                onSesionIniciada(estadoMoto)
            }
            state.cuentaEnRevision -> {
                viewModel.onNavegacionHecha()
                onCuentaEnRevision()
            }
        }
    }

    val ocupado = state.isLoading || state.reenviando

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        BarraSuperiorPaso(titulo = "Confirma tu correo", paso = "Último paso", onRegresar = onRegresar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Te enviamos un código de 6 dígitos a ${state.correo}. El código vence en 10 minutos.",
                color = TextoSobreAzul,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE6F3F7), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFB7DCE8), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = state.codigo,
                    onValueChange = viewModel::onCodigoChange,
                    label = { Text("Código de verificación") },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    enabled = !state.isLoading,
                    colors = coloresCampoUser(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("¿No te llegó? Revisa también tu carpeta de spam.", color = TextoSecundario, fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    if (state.segundosReenvio > 0) {
                        Text(
                            "Reenviar en %d:%02d".format(state.segundosReenvio / 60, state.segundosReenvio % 60),
                            color = TextoSecundario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        TextButton(
                            onClick = viewModel::reenviarCodigo,
                            enabled = !ocupado,
                            colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo)
                        ) {
                            Text(
                                if (state.reenviando) "Enviando…" else "Reenviar código",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                state.mensajeReenvio?.let {
                    Text(it, color = EstadoVerdeTexto, fontSize = 12.sp)
                }
            }

            state.errorMessage?.let { mensaje ->
                Text(mensaje, color = ErrorRojo, fontSize = 13.sp)
            }

            Spacer(Modifier.height(4.dp))

            BotonPrimarioApp(
                texto = "Confirmar correo",
                onClick = viewModel::verificar,
                isLoading = state.isLoading
            )
        }
    }
}
