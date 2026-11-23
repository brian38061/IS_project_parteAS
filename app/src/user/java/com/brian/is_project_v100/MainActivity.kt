package com.brian.is_project_v100

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.feature.user.historial.HistorialScreen
import com.brian.is_project_v100.feature.user.login.LoginUserScreen
import com.brian.is_project_v100.feature.user.mimoto.MiMotoScreen
import com.brian.is_project_v100.feature.user.miqr.MiQrScreen
import com.brian.is_project_v100.feature.user.moto.RegistroMotoScreen
import com.brian.is_project_v100.feature.user.perfil.PerfilScreen
import com.brian.is_project_v100.feature.user.recuperar.RecuperarCodigoScreen
import com.brian.is_project_v100.feature.user.recuperar.RecuperarCorreoScreen
import com.brian.is_project_v100.feature.user.registro.RegistroUserScreen
import com.brian.is_project_v100.ui.theme.IS_Project_v100Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IS_Project_v100Theme(darkTheme = false, dynamicColor = false) {
                var pantallaActual by remember { mutableStateOf("login") }
                // Perfil se abre desde varias pantallas; aquí se recuerda a cuál regresar.
                var pantallaAntesDePerfil by remember { mutableStateOf("miMoto") }
                // Correo que se escribió en el paso 1 de "Recuperar contraseña" y se usa en el paso 2.
                var correoRecuperacion by remember { mutableStateOf("") }

                val cerrarSesion = {
                    SesionUser.cerrar()
                    pantallaActual = "login"
                }

                when (pantallaActual) {
                    "login" -> LoginUserScreen(
                        onLoginExitoso = { estadoMoto ->
                            pantallaActual = pantallaSegunEstado(estadoMoto)
                        },
                        onCrearCuenta = { pantallaActual = "registro" },
                        onOlvideContrasena = { correo ->
                            correoRecuperacion = correo
                            pantallaActual = "recuperarCorreo"
                        }
                    )

                    "recuperarCorreo" -> RecuperarCorreoScreen(
                        correoInicial = correoRecuperacion,
                        onCodigoEnviado = { correo ->
                            correoRecuperacion = correo
                            pantallaActual = "recuperarCodigo"
                        },
                        onRegresar = { pantallaActual = "login" }
                    )

                    "recuperarCodigo" -> RecuperarCodigoScreen(
                        correo = correoRecuperacion,
                        onContrasenaCambiada = { pantallaActual = "login" },
                        onRegresar = { pantallaActual = "recuperarCorreo" }
                    )

                    "registro" -> RegistroUserScreen(
                        onRegistroExitoso = { pantallaActual = "registroMoto" },
                        onIrALogin = { pantallaActual = "login" }
                    )

                    "registroMoto" -> RegistroMotoScreen(
                        onRegistroExitoso = { pantallaActual = "miMoto" },
                        onSalir = cerrarSesion
                    )

                    "miMoto" -> MiMotoScreen(
                        onIrAQr = { pantallaActual = "miQr" },
                        onIrAHistorial = { pantallaActual = "historial" },
                        onBajaExitosa = { pantallaActual = "registroMoto" },
                        onIrAPerfil = {
                            pantallaAntesDePerfil = "miMoto"
                            pantallaActual = "perfil"
                        },
                        onCerrarSesion = cerrarSesion
                    )

                    "perfil" -> PerfilScreen(
                        onRegresar = { pantallaActual = pantallaAntesDePerfil },
                        onIrAMiMoto = { pantallaActual = "miMoto" },
                        onIrARegistrarMoto = { pantallaActual = "registroMoto" },
                        onCerrarSesion = cerrarSesion
                    )

                    "miQr" -> MiQrScreen(
                        onIrAMiMoto = { pantallaActual = "miMoto" },
                        onIrAHistorial = { pantallaActual = "historial" },
                        onIrAPerfil = {
                            pantallaAntesDePerfil = "miQr"
                            pantallaActual = "perfil"
                        },
                        onCerrarSesion = cerrarSesion
                    )

                    "historial" -> HistorialScreen(
                        onIrAQr = { pantallaActual = "miQr" },
                        onIrAMiMoto = { pantallaActual = "miMoto" },
                        onIrAPerfil = {
                            pantallaAntesDePerfil = "historial"
                            pantallaActual = "perfil"
                        },
                        onCerrarSesion = cerrarSesion
                    )
                }
            }
        }
    }
}

private fun pantallaSegunEstado(estadoMoto: String): String = when (estadoMoto) {
    "SIN_MOTO" -> "registroMoto"
    "APROBADA" -> "miQr"
    else -> "miMoto"
}
