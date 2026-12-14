package com.brian.is_project_v100.feature.user.recuperar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

@Composable
fun RecuperarCorreoScreen(
    correoInicial: String,
    onCodigoEnviado: (correo: String) -> Unit,
    onRegresar: () -> Unit,
    viewModel: RecuperarCorreoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BackHandler(onBack = onRegresar)

    LaunchedEffect(Unit) {
        viewModel.iniciar(correoInicial)
    }

    LaunchedEffect(state.codigoEnviado) {
        if (state.codigoEnviado) {
            val correo = state.correo
            viewModel.onNavegacionHecha()
            onCodigoEnviado(correo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        BarraSuperiorPaso(titulo = "Recuperar contraseña", paso = "Paso 1 de 2", onRegresar = onRegresar)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(AzulPastel, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = TextoSobreAzul,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    "¿Olvidaste tu contraseña?",
                    color = TextoPrincipal,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Escribe tu correo institucional y te enviamos un código para crear una nueva.",
                    color = TextoSecundario,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center
                )
            }

            OutlinedTextField(
                value = state.correo,
                onValueChange = viewModel::onCorreoChange,
                label = { Text("Correo institucional") },
                placeholder = { Text("tu.cuenta@alumno.ipn.mx") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(onSend = { viewModel.enviarCodigo() }),
                enabled = !state.isLoading,
                colors = coloresCampoUser(),
                modifier = Modifier.fillMaxWidth()
            )

            state.errorMessage?.let { mensaje ->
                Text(mensaje, color = ErrorRojo, fontSize = 13.sp)
            }

            BotonPrincipal(
                texto = "Enviar código",
                isLoading = state.isLoading,
                onClick = viewModel::enviarCodigo
            )

            Text(
                "Si el correo está registrado, recibirás el código en unos minutos. Revisa también tu carpeta de spam.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(
                onClick = onRegresar,
                enabled = !state.isLoading,
                colors = ButtonDefaults.textButtonColors(contentColor = AzulProfundo),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Volver a iniciar sesión", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** Barra superior de las dos pantallas de recuperación: regresar, título y paso. */
@Composable
internal fun BarraSuperiorPaso(titulo: String, paso: String, onRegresar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .height(64.dp)
            .padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onRegresar) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Regresar",
                tint = TextoPrincipal
            )
        }
        Text(
            titulo,
            color = TextoPrincipal,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(paso, color = TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(color = Borde)
}

@Composable
internal fun BotonPrincipal(texto: String, isLoading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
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
