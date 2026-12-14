package com.brian.is_project_v100.feature.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
fun ChangePasswordScreen(
    numEmpleado: String,
    onPasswordChanged: () -> Unit,
    viewModel: ChangePasswordViewModel = viewModel(
        factory = ChangePasswordViewModel.Factory(numEmpleado)
    )
) {
    BackHandler(enabled = true) { }

    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isChangeSuccessful) {
        if (state.isChangeSuccessful) onPasswordChanged()
    }

    val coloresCampo = coloresCampoUser()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Text(
                    text = "Cambia tu contraseña",
                    color = TextoPrincipal,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            HorizontalDivider(color = Borde)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Es tu primer inicio de sesión, debes definir una contraseña nueva",
                color = TextoSobreAzul,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE6F3F7), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFB7DCE8), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            )

            OutlinedTextField(
                value = state.currentPassword,
                onValueChange = viewModel::onCurrentPasswordChange,
                label = { Text("Contraseña actual") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = coloresCampo
            )

            OutlinedTextField(
                value = state.newPassword,
                onValueChange = viewModel::onNewPasswordChange,
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = coloresCampo
            )

            OutlinedTextField(
                value = state.confirmPassword,
                onValueChange = viewModel::onConfirmPasswordChange,
                label = { Text("Confirmar contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = coloresCampo
            )

            if (state.errorMensaje != null) {
                Text(text = state.errorMensaje ?: "", color = ErrorRojo, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            BotonPrimarioApp(
                texto = "Guardar y continuar",
                onClick = viewModel::changePassword,
                isLoading = state.isLoading
            )
        }
    }
}
