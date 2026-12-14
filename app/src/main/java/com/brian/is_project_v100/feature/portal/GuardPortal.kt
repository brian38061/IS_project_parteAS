package com.brian.is_project_v100.feature.portal

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.brian.is_project_v100.data.SesionGuardada
import com.brian.is_project_v100.data.SesionGuardia
import com.brian.is_project_v100.data.ValidacionQr
import com.brian.is_project_v100.feature.auth.ChangePasswordScreen
import com.brian.is_project_v100.feature.checkpoint.CheckpointScreen
import com.brian.is_project_v100.feature.incident.IncidentScreen
import com.brian.is_project_v100.feature.menu.MenuScreen
import com.brian.is_project_v100.feature.result.ResultScreen
import com.brian.is_project_v100.feature.result.ResultUiState
import com.brian.is_project_v100.feature.scanner.ScannerScreen
import com.brian.is_project_v100.feature.verification.VerificationScreen
import androidx.compose.runtime.Composable
import com.brian.is_project_v100.data.MobileSession

@Composable
fun GuardPortal(session: MobileSession, onLogout: () -> Unit) {
    // Con sesión guardada se entra directo: al menú si ya eligió caseta, si no a elegirla.
    var pantallaActual by remember {
        mutableStateOf(
            session.copy(changePassword = SesionGuardia.cambioPendiente).initialScreen(SesionGuardia.caseta != null)
        )
    }
    var numEmpleadoGuardado by remember { mutableStateOf(SesionGuardia.numEmpleado) }
    var caseta by remember { mutableStateOf(SesionGuardia.caseta.orEmpty()) }

    // QR validado que se muestra en la ficha.
    var tokenEscaneado by remember { mutableStateOf("") }
    var validacion by remember { mutableStateOf<ValidacionQr?>(null) }
    // Lo que muestra la pantalla de resultado.
    var resultado by remember { mutableStateOf<ResultUiState?>(null) }
    // Datos con los que se abre la incidencia (si viene de una ficha o un resultado).
    var placaIncidencia by remember { mutableStateOf<String?>(null) }
    var tipoIncidencia by remember { mutableStateOf<String?>(null) }

    val abrirIncidencia = { placa: String?, tipo: String? ->
        placaIncidencia = placa
        tipoIncidencia = tipo
        pantallaActual = "incident"
    }

    val cerrarSesion = onLogout

    when (pantallaActual) {
        "changePassword" -> ChangePasswordScreen(
            numEmpleado = numEmpleadoGuardado,
            onPasswordChanged = { pantallaActual = "checkpoint" }
        )

        "checkpoint" -> CheckpointScreen(
            onEntradaConfirmada = { nombre ->
                caseta = nombre
                pantallaActual = "menu"
            },
            onRegresarALogin = cerrarSesion
        )

        "menu" -> MenuScreen(
            nombreGuardia = SesionGuardia.nombre,
            nombreEntrada = caseta,
            onEscanearClick = { pantallaActual = "scanner" },
            onIncidenciaClick = { abrirIncidencia(null, null) },
            onCerrarSesion = cerrarSesion
        )

        "scanner" -> ScannerScreen(
            nombreEntrada = caseta,
            onQrValidado = { token, datos ->
                tokenEscaneado = token
                validacion = datos
                pantallaActual = "verification"
            },
            onError = { error ->
                resultado = error
                pantallaActual = "result"
            },
            onBackAlMenu = { pantallaActual = "menu" }
        )

        "verification" -> {
            val datos = validacion
            if (datos == null) {
                pantallaActual = "menu"
            } else {
                VerificationScreen(
                    nombreEntrada = caseta,
                    token = tokenEscaneado,
                    validacion = datos,
                    onResultado = {
                        resultado = it
                        pantallaActual = "result"
                    },
                    onIncidencia = { placa -> abrirIncidencia(placa, null) },
                    onBackAlMenu = { pantallaActual = "menu" }
                )
            }
        }

        "result" -> {
            val estado = resultado
            if (estado == null) {
                pantallaActual = "menu"
            } else {
                ResultScreen(
                    nombreEntrada = caseta,
                    estado = estado,
                    onEscanearOtro = { pantallaActual = "scanner" },
                    onIncidencia = abrirIncidencia,
                    onIrAlMenu = { pantallaActual = "menu" }
                )
            }
        }

        "incident" -> IncidentScreen(
            nombreEntrada = caseta,
            placaInicial = placaIncidencia,
            tipoSugerido = tipoIncidencia,
            onIncidenciaRegistrada = { pantallaActual = "menu" },
            onSalir = { pantallaActual = "menu" }
        )
    }
}
