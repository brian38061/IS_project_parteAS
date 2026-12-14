package com.brian.is_project_v100.feature.user.moto

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.ui.user.*

@Composable
fun RegistroMotoScreen(
    // true: primera moto justo después de crear la cuenta o sin motos ("Paso 2 de 2"); false: desde "Mis motos".
    esPrimeraMoto: Boolean,
    onRegistroExitoso: () -> Unit,
    onSalir: () -> Unit,
    viewModel: RegistroMotoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val coloresCampo = coloresCampoUser()

    val selectorFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.onFotoSeleccionada(uri) }

    val selectorPlaca = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onFotoPlacaSeleccionada(uri)
    }
    val selectorTarjeta = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> viewModel.onTarjetaSeleccionada(uri) }

    BackHandler(onBack = onSalir)

    LaunchedEffect(state.registroExitoso) {
        if (state.registroExitoso) {
            viewModel.onNavegacionHecha()
            onRegistroExitoso()
        }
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
            IconButton(onClick = onSalir) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (esPrimeraMoto) "Salir" else "Regresar",
                    tint = TextoPrincipal
                )
            }
            Text(
                if (esPrimeraMoto) "Tu motocicleta" else "Registrar otra motocicleta",
                color = TextoPrincipal,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            if (esPrimeraMoto) {
                Text(
                    "Paso 2 de 2",
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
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
                "DOCUMENTOS",
                color = TextoSecundario,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CajaDocumento(
                    titulo = "Foto de la moto",
                    detalle = if (state.fotoUri != null) "Lista · toca para cambiar" else "De lado, placa visible",
                    listo = state.fotoUri != null,
                    icono = Icons.Filled.PhotoCamera,
                    enabled = !state.isLoading,
                    onClick = {
                        selectorFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                CajaDocumento(
                    titulo = "Tarjeta de circulación",
                    detalle = if (state.tarjetaUri != null) state.tarjetaNombre ?: "Lista" else "Foto o PDF",
                    listo = state.tarjetaUri != null,
                    icono = Icons.Filled.Description,
                    enabled = !state.isLoading,
                    onClick = { selectorTarjeta.launch(arrayOf("image/*", "application/pdf")) },
                    modifier = Modifier.weight(1f)
                )
            }

            CajaDocumento(
                titulo = "Fotografía de la placa",
                detalle = if (state.fotoPlacaUri != null) "Lista · toca para cambiar" else "Placa completa y legible",
                listo = state.fotoPlacaUri != null,
                icono = Icons.Filled.PhotoCamera,
                enabled = !state.isLoading,
                onClick = { selectorPlaca.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Los tres documentos son obligatorios. La placa de la tarjeta debe coincidir con la que captures abajo.",
                color = TextoSecundario,
                fontSize = 12.sp
            )

            OutlinedTextField(
                value = state.placa,
                onValueChange = viewModel::onPlacaChange,
                label = { Text("Placa") },
                placeholder = { Text("ABC-123") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.marca,
                    onValueChange = viewModel::onMarcaChange,
                    label = { Text("Marca") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    enabled = !state.isLoading,
                    colors = coloresCampo,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = state.color,
                    onValueChange = viewModel::onColorChange,
                    label = { Text("Color") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    enabled = !state.isLoading,
                    colors = coloresCampo,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = state.modelo,
                onValueChange = viewModel::onModeloChange,
                label = { Text("Modelo y año") },
                placeholder = { Text("FT150 · 2021") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                enabled = !state.isLoading,
                colors = coloresCampo,
                modifier = Modifier.fillMaxWidth()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE6F3F7))
                    .border(1.dp, Color(0xFFB7DCE8), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Tu registro queda en revisión: un administrador verifica que la tarjeta esté vigente y coincida con tu moto. Tu QR se activa cuando lo aprueben.",
                    color = TextoSobreAzul,
                    fontSize = 13.sp
                )
                Text(
                    "Puedes tener hasta 2 motocicletas entre aprobadas, suspendidas y en revisión.",
                    color = TextoSobreAzul,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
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
                    Text("Enviar a revisión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CajaDocumento(
    titulo: String,
    detalle: String,
    listo: Boolean,
    icono: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .height(140.dp)
            .clip(forma)
            .background(if (listo) Color(0xFFE6F3F7) else Color.White)
            .border(1.5.dp, if (listo) AzulProfundo else Borde, forma)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (listo) Icons.Filled.CheckCircle else icono,
            contentDescription = null,
            tint = if (listo) AzulProfundo else TextoSecundario,
            modifier = Modifier.size(28.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            titulo,
            color = TextoPrincipal,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            detalle,
            color = TextoSecundario,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}