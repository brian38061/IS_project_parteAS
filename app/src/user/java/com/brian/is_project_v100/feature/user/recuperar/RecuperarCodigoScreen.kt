package com.brian.is_project_v100.feature.user.recuperar

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

@Composable
fun RecuperarCodigoScreen(
    correo: String,
    onContrasenaCambiada: () -> Unit,
    onRegresar: () -> Unit,
    viewModel: RecuperarCodigoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    BackHandler(onBack = onRegresar)

    LaunchedEffect(correo) {
        viewModel.iniciar(correo)
    }

    LaunchedEffect(state.cambioExitoso) {
        if (state.cambioExitoso) {
            Toast.makeText(
                context,
                "Listo. Inicia sesión con tu nueva contraseña.",
                Toast.LENGTH_LONG
            ).show()
            viewModel.onNavegacionHecha()
            onContrasenaCambiada()
        }
    }

    val coloresCampo = coloresCampoUser()
    val ocupado = state.isLoading || state.reenviando

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        BarraSuperiorPaso(titulo = "Nueva contraseña", paso = "Paso 2 de 2", onRegresar = onRegresar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Si el correo está registrado, te enviamos un código de 6 dígitos a ${state.correo}. El código vence en 10 minutos.",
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
                        imeAction = ImeAction.Next
                    ),
                    enabled = !state.isLoading,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("¿No te llegó?", color = TextoSecundario, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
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

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Nueva contraseña") },
                supportingText = { Text("Mínimo 8 caracteres y sin tu boleta.") },
                singleLine = true,
                visualTransformation = if (state.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                trailingIcon = {
                    IconButton(onClick = viewModel::togglePasswordVisible) {
                        Icon(
                            imageVector = if (state.passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (state.passwordVisible) {
                                "Ocultar contraseña"
                            } else {
                                "Mostrar contraseña"
                            }
                        )
                    }
                },
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmacion,
                onValueChange = viewModel::onConfirmacionChange,
                label = { Text("Confirmar contraseña") },
                singleLine = true,
                visualTransformation = if (state.passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            state.errorMessage?.let { mensaje ->
                Text(mensaje, color = ErrorRojo, fontSize = 13.sp)
            }

            Spacer(Modifier.height(4.dp))

            BotonPrincipal(
                texto = "Guardar contraseña",
                isLoading = state.isLoading,
                onClick = viewModel::guardar
            )
        }
    }
}
