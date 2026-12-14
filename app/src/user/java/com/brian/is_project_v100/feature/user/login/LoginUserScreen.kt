package com.brian.is_project_v100.feature.user.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

@Composable
fun LoginUserScreen(
    onLoginExitoso: (estadoMoto: String) -> Unit,
    onCrearCuenta: () -> Unit,
    onOlvideContrasena: (correo: String) -> Unit,
    onCorreoNoVerificado: (correo: String) -> Unit,
    onCuentaEnRevision: () -> Unit,
    viewModel: LoginUserViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.loginExitoso) {
        if (state.loginExitoso) {
            val estadoMoto = state.estadoMoto
            viewModel.onNavegacionHecha()
            onLoginExitoso(estadoMoto)
        }
    }

    LaunchedEffect(state.irAVerificarCorreo, state.irACuentaEnRevision) {
        val correo = state.correo.lowercase()
        when {
            state.irAVerificarCorreo -> {
                viewModel.onNavegacionHecha()
                onCorreoNoVerificado(correo)
            }
            state.irACuentaEnRevision -> {
                viewModel.onNavegacionHecha()
                onCuentaEnRevision()
            }
        }
    }

    val coloresCampo = coloresCampoUser()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulPastel, RoundedCornerShape(bottomEnd = 32.dp))
                .statusBarsPadding()
                .padding(start = 28.dp, end = 28.dp, top = 40.dp, bottom = 52.dp)
        ) {
            Text(
                "ESCOM ZACATENCO",
                color = TextoSobreAzul.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Control de acceso",
                color = TextoSobreAzul,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Entrada y salida de motocicletas",
                color = TextoSobreAzul.copy(alpha = 0.85f),
                fontSize = 14.sp
            )
        }

        Card(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .offset(y = (-26).dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Borde)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                OutlinedTextField(
                    value = state.correo,
                    onValueChange = viewModel::onCorreoChange,
                    label = { Text("Correo institucional") },
                    placeholder = { Text("tu.cuenta@alumno.ipn.mx") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    enabled = !state.isLoading,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = { Text("Contraseña") },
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

                TextButton(
                    onClick = { onOlvideContrasena(state.correo) },
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("¿Olvidaste tu contraseña?", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                state.errorMessage?.let { mensaje ->
                    Text(mensaje, color = ErrorRojo, fontSize = 13.sp)
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = viewModel::login,
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPastel,
                        contentColor = TextoSobreAzul,
                        disabledContainerColor = AzulPastel.copy(alpha = 0.5f),
                        disabledContentColor = TextoSobreAzul.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = TextoSobreAzul
                        )
                    } else {
                        Text("Iniciar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                "¿Aún no tienes cuenta?",
                color = TextoSecundario,
                fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCrearCuenta,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, AzulProfundo),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AzulProfundo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Crear cuenta", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Solo se aceptan correos institucionales del IPN.",
                color = TextoSecundario,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp)
            )
        }
    }
}