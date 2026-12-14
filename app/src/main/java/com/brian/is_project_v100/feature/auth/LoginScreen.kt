package com.brian.is_project_v100.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.user.*

@Composable
fun LoginPantalla(
    onLoginSucces: () -> Unit,
    onPasswordChange: (numEmpleado: String) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isLoginTrue) {
        if (state.isLoginTrue) {
            val numEmpleado = state.numEmpleado.trim()
            val pedirCambio = state.changePassword
            viewModel.onNavegacionHecha()
            if (pedirCambio) {
                onPasswordChange(numEmpleado)
            } else {
                onLoginSucces()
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
                "Caseta de vigilancia",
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
                Text(
                    text = "Iniciar sesión",
                    color = TextoPrincipal,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = state.numEmpleado,
                    onValueChange = viewModel::onnumEmpleadoChange,
                    label = { Text("Número de empleado") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = coloresCampo
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = coloresCampo
                )

                if (state.errorMensaje != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = state.errorMensaje ?: "", color = ErrorRojo, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                BotonPrimarioApp(
                    texto = "Iniciar sesión",
                    onClick = viewModel::login,
                    isLoading = state.isLoading
                )
            }
        }

        Text(
            "Acceso exclusivo para personal de vigilancia.",
            color = TextoSecundario,
            fontSize = 12.sp,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.CenterHorizontally)
                .padding(bottom = 24.dp)
        )
    }
}
