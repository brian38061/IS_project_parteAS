package com.brian.is_project_v100.feature.user.registro

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

@Composable
fun RegistroUserScreen(
    onRegistroExitoso: (correo: String) -> Unit,
    onIrALogin: () -> Unit,
    viewModel: RegistroUserViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val inePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { viewModel.onIne(it) }
    val credentialPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { viewModel.onCredencial(it) }
    val coloresCampo = coloresCampoUser()

    BackHandler(onBack = onIrALogin)

    LaunchedEffect(state.registroExitoso) {
        if (state.registroExitoso) {
            val correo = state.correo
            viewModel.onNavegacionHecha()
            onRegistroExitoso(correo)
        }
    }

    val transformacionPassword = if (state.passwordVisible) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onIrALogin) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = TextoPrincipal
                )
            }
            Text(
                "Crear cuenta",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            Text(
                "Solicitud de acceso",
                color = TextoSecundario,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        HorizontalDivider(color = Borde)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Completa tus datos y adjunta tus documentos. Administración revisará tu solicitud; al aprobarla podrás iniciar sesión. No necesitas estar registrado previamente en el padrón.",
                color = TextoSecundario,
                fontSize = 13.sp
            )

            OutlinedTextField(
                value = state.nombre,
                onValueChange = viewModel::onNombreChange,
                label = { Text("Nombre completo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de usuario", color = TextoPrincipal)
            listOf("ESTUDIANTE" to "Estudiante", "PROFESOR" to "Profesor", "TRABAJADOR" to "Trabajador").forEach { (code,label) ->
                Row(Modifier.fillMaxWidth().clickable(enabled = !state.isLoading) { viewModel.onTipoChange(code) },
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = state.tipoUsuario == code, onClick = { viewModel.onTipoChange(code) }, enabled = !state.isLoading)
                    Text(label, color = TextoPrincipal)
                }
            }
            OutlinedTextField(
                value = state.boleta,
                onValueChange = viewModel::onBoletaChange,
                label = { Text("Boleta o número de empleado") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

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

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Contraseña") },
                supportingText = { Text("Mínimo 8 caracteres y sin tu boleta") },
                singleLine = true,
                visualTransformation = transformacionPassword,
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
                                "Ocultar contraseñas"
                            } else {
                                "Mostrar contraseñas"
                            }
                        )
                    }
                },
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.confirmarPassword,
                onValueChange = viewModel::onConfirmarPasswordChange,
                label = { Text("Confirmar contraseña") },
                singleLine = true,
                visualTransformation = transformacionPassword,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Documentos de identidad", color = TextoPrincipal, fontWeight = FontWeight.SemiBold)
            OutlinedButton(onClick = { inePicker.launch(arrayOf("image/jpeg", "image/png", "application/pdf")) }, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.ineUri == null) "Adjuntar INE" else "INE lista · cambiar")
            }
            OutlinedButton(onClick = { credentialPicker.launch(arrayOf("image/jpeg", "image/png", "application/pdf")) }, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.credencialUri == null) "Adjuntar credencial institucional" else "Credencial lista · cambiar")
            }
            Text("JPG, PNG o PDF · máximo 8 MB por documento.", color = TextoSecundario, fontSize = 12.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !state.isLoading) { viewModel.toggleAviso() }
            ) {
                Checkbox(
                    checked = state.aceptoAviso,
                    onCheckedChange = { viewModel.toggleAviso() },
                    enabled = !state.isLoading,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AzulProfundo,
                        uncheckedColor = TextoSecundario,
                        checkmarkColor = Color.White
                    )
                )
                Text(
                    "Acepto el aviso de privacidad y el uso de mis datos para el control de acceso.",
                    color = TextoPrincipal,
                    fontSize = 13.sp
                )
            }

            state.errorMessage?.let { mensaje ->
                Text(mensaje, color = ErrorRojo, fontSize = 13.sp)
            }

            Button(
                onClick = viewModel::registrar,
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
                    Text("Enviar solicitud", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            TextButton(
                onClick = onIrALogin,
                enabled = !state.isLoading,
                colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Ya tengo cuenta", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}