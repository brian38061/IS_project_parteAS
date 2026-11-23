package com.brian.is_project_v100

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.brian.is_project_v100.feature.auth.ChangePasswordScreen
import com.brian.is_project_v100.feature.auth.LoginPantalla
import com.brian.is_project_v100.feature.checkpoint.CheckpointScreen
import com.brian.is_project_v100.feature.incident.IncidentScreen
import com.brian.is_project_v100.feature.menu.MenuScreen
import com.brian.is_project_v100.feature.scanner.ScannerScreen
import com.brian.is_project_v100.feature.verification.VerificationScreen
import com.brian.is_project_v100.ui.theme.IS_Project_v100Theme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IS_Project_v100Theme(darkTheme = false, dynamicColor = false) {
                var pantallaActual by remember { mutableStateOf("login") }
                var numEmpleadoGuardado by remember { mutableStateOf("") }
                var nombreEntrada by remember { mutableStateOf("") }
                var correoOwnerEscaneado by remember { mutableStateOf("") }
                var contadorEntradas by remember { mutableStateOf(0) }
                var contadorSalidas by remember { mutableStateOf(0) }

                when (pantallaActual) {
                    "login" -> LoginPantalla(
                        onLoginSucces = { pantallaActual = "checkpoint" },
                        onPasswordChange = { numEmpleado ->
                            numEmpleadoGuardado = numEmpleado
                            pantallaActual = "changePassword"
                        }
                    )

                    "changePassword" -> ChangePasswordScreen(
                        numEmpleado = numEmpleadoGuardado,
                        onPasswordChanged = { pantallaActual = "checkpoint" }
                    )

                    "checkpoint" -> CheckpointScreen(
                        onEntradaConfirmada = { nombre ->
                            nombreEntrada = nombre
                            pantallaActual = "menu"
                        },
                        onRegresarALogin = { pantallaActual = "login" }
                    )

                    "menu" -> MenuScreen(
                        nombreEntrada = nombreEntrada,
                        entradasHoy = contadorEntradas,
                        salidasHoy = contadorSalidas,
                        onEscanearClick = { pantallaActual = "scanner" },
                        onIncidenciaClick = { pantallaActual = "incident" },
                        onCerrarSesion = {
                            contadorEntradas = 0
                            contadorSalidas = 0
                            pantallaActual = "login"
                        }
                    )

                    "scanner" -> ScannerScreen(
                        nombreEntrada = nombreEntrada,
                        onQrEscaneado = { correo ->
                            correoOwnerEscaneado = correo
                            pantallaActual = "verification"
                        },
                        onBackAlMenu = { pantallaActual = "menu" }
                    )

                    "verification" -> VerificationScreen(
                        nombreEntrada = nombreEntrada,
                        correoOwner = correoOwnerEscaneado,
                        onConfirmarEntrada = {
                            contadorEntradas++
                            pantallaActual = "menu"
                        },
                        onConfirmarSalida = {
                            contadorSalidas++
                            pantallaActual = "menu"
                        },
                        onBackAlMenu = { pantallaActual = "menu" }
                    )

                    "incident" -> IncidentScreen(
                        nombreEntrada = nombreEntrada,
                        onIncidenciaRegistrada = { pantallaActual = "menu" }
                    )
                }
            }
        }
    }
}