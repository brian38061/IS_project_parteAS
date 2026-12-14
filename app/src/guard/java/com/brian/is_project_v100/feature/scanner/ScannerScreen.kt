package com.brian.is_project_v100.feature.scanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.result.ResultUiState
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.components.BotonSecundarioApp
import com.brian.is_project_v100.ui.components.CheckpointBadge
import com.brian.is_project_v100.ui.components.ScreenTopBar
import com.brian.is_project_v100.ui.user.*

@Composable
fun ScannerScreen(
    nombreEntrada: String,
    onQrValidado: (token: String, validacion: ValidacionQr) -> Unit,
    onError: (ResultUiState.Error) -> Unit,
    onBackAlMenu: () -> Unit,
    viewModel: ScannerViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler(onBack = onBackAlMenu)

    LaunchedEffect(Unit) {
        viewModel.iniciar()
    }

    var tienePermiso by remember { mutableStateOf(permisoCamara(context)) }
    var permisoNegado by remember { mutableStateOf(false) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        tienePermiso = concedido
        permisoNegado = !concedido
    }

    // Si el guardia da el permiso desde Ajustes y regresa, la cámara se abre sola.
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) tienePermiso = permisoCamara(context)
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }

    LaunchedEffect(state.validacion, state.error) {
        val token = state.tokenValidado
        val validacion = state.validacion
        val error = state.error
        when {
            token != null && validacion != null -> {
                viewModel.onNavegacionHecha()
                onQrValidado(token, validacion)
            }
            error != null -> {
                viewModel.onNavegacionHecha()
                onError(error)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        ScreenTopBar(onBack = onBackAlMenu, titulo = "Escanear QR")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            CheckpointBadge(nombreEntrada = nombreEntrada)
            Text(
                text = "Escanea el QR del usuario",
                color = TextoPrincipal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(18.dp))

            val forma = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(forma)
                    .background(if (tienePermiso && !state.errorCamara) Color.Black else Color.White)
                    .border(1.dp, Borde, forma),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !tienePermiso -> AvisoCamara(
                        icono = Icons.Outlined.PhotoCamera,
                        texto = if (permisoNegado) {
                            "Sin permiso de cámara no se pueden leer los códigos QR. Puedes darlo en Ajustes > Aplicaciones > Permisos."
                        } else {
                            "Para leer los códigos QR, la app necesita usar la cámara del celular."
                        }
                    )

                    state.errorCamara -> AvisoCamara(
                        icono = Icons.Outlined.NoPhotography,
                        texto = "No se pudo abrir la cámara. Cierra otras apps que la estén usando e intenta de nuevo."
                    )

                    else -> {
                        // key: cada vez que se abre el escáner se crea la cámara de nuevo y vuelve a leer.
                        key(state.intento) {
                            CamaraQr(
                                onCodigoLeido = { token -> viewModel.onCodigoLeido(token, nombreEntrada) },
                                onErrorCamara = viewModel::onErrorCamara,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (state.validando) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.55f)),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = Color.White)
                                Spacer(Modifier.height(12.dp))
                                Text("Validando QR…", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when {
                !tienePermiso -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPrimarioApp(
                        texto = "Permitir cámara",
                        onClick = { pedirPermiso.launch(Manifest.permission.CAMERA) }
                    )
                    if (permisoNegado) {
                        BotonSecundarioApp(texto = "Abrir ajustes", onClick = { abrirAjustes(context) })
                    }
                }

                state.errorCamara -> BotonPrimarioApp(texto = "Intentar de nuevo", onClick = viewModel::iniciar)

                else -> Text(
                    "Apunta la cámara al código QR que muestra el usuario en su celular.",
                    color = TextoSecundario,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AvisoCamara(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icono, contentDescription = null, tint = AzulProfundo, modifier = Modifier.size(48.dp))
        Text(texto, color = TextoPrincipal, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
    }
}

private fun permisoCamara(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun abrirAjustes(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
