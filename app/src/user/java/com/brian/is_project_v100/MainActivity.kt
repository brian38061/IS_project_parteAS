package com.brian.is_project_v100

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.brian.is_project_v100.data.SesionGuardada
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
import com.brian.is_project_v100.feature.user.revision.CuentaEnRevisionScreen
import com.brian.is_project_v100.feature.user.verificar.VerificarCorreoScreen
import com.brian.is_project_v100.ui.theme.IS_Project_v100Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema claro forzado: íconos oscuros en las barras del sistema (si no, en algunos celulares salen blancos sobre blanco).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        SesionGuardada.inicializar(this)
        setContent {
            IS_Project_v100Theme(darkTheme = false, dynamicColor = false) {
                // Con sesión guardada se entra directo; las pantallas cargan del servidor el estado real.
                var pantallaActual by remember {
                    mutableStateOf(
                        if (SesionUser.token != null) pantallaSegunEstado(SesionUser.estadoMoto) else "login"
                    )
                }
                // Perfil se abre desde varias pantallas; aquí se recuerda a cuál regresar.
                var pantallaAntesDePerfil by remember { mutableStateOf("miMoto") }
                // Correo que se escribió en el paso 1 de "Recuperar contraseña" y se usa en el paso 2.
                var correoRecuperacion by remember { mutableStateOf("") }
                // Correo por confirmar (viene de "Crear cuenta" o de un login sin correo confirmado).
                var correoVerificacion by remember { mutableStateOf("") }
                // A dónde regresa "Verificar correo" con la flecha.
                var pantallaAntesDeVerificar by remember { mutableStateOf("login") }

                val cerrarSesion = {
                    SesionUser.cerrar()
                    pantallaActual = "login"
                }

                // Si el servidor rechaza el token (401), la sesión se borra sola y se regresa al login.
                val sesionActiva by SesionGuardada.activa.collectAsState()
                LaunchedEffect(sesionActiva) {
                    if (!sesionActiva && pantallaActual !in PANTALLAS_SIN_SESION) pantallaActual = "login"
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
                        },
                        onCorreoNoVerificado = { correo ->
                            correoVerificacion = correo
                            pantallaAntesDeVerificar = "login"
                            pantallaActual = "verificarCorreo"
                        },
                        onCuentaEnRevision = { pantallaActual = "cuentaRevision" }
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
                        onRegistroExitoso = { correo ->
                            correoVerificacion = correo
                            pantallaAntesDeVerificar = "registro"
                            pantallaActual = "verificarCorreo"
                        },
                        onIrALogin = { pantallaActual = "login" }
                    )

                    "verificarCorreo" -> VerificarCorreoScreen(
                        correo = correoVerificacion,
                        onSesionIniciada = { estadoMoto ->
                            pantallaActual = pantallaSegunEstado(estadoMoto)
                        },
                        onCuentaEnRevision = { pantallaActual = "cuentaRevision" },
                        onRegresar = { pantallaActual = pantallaAntesDeVerificar }
                    )

                    "cuentaRevision" -> CuentaEnRevisionScreen(
                        onIrALogin = { pantallaActual = "login" }
                    )

                    // Primera moto ("Paso 2 de 2"): al crear la cuenta o al entrar sin motos.
                    "registroMoto" -> RegistroMotoScreen(
                        esPrimeraMoto = true,
                        onRegistroExitoso = { pantallaActual = "miMoto" },
                        onSalir = cerrarSesion
                    )

                    // Segunda moto, desde "Mis motos".
                    "registrarOtraMoto" -> RegistroMotoScreen(
                        esPrimeraMoto = false,
                        onRegistroExitoso = { pantallaActual = "miMoto" },
                        onSalir = { pantallaActual = "miMoto" }
                    )

                    "miMoto" -> MiMotoScreen(
                        onIrAQr = { pantallaActual = "miQr" },
                        onIrAHistorial = { pantallaActual = "historial" },
                        onRegistrarOtra = { pantallaActual = "registrarOtraMoto" },
                        onSinMotos = { pantallaActual = "registroMoto" },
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

private val PANTALLAS_SIN_SESION = setOf(
    "login", "registro", "recuperarCorreo", "recuperarCodigo", "verificarCorreo", "cuentaRevision"
)

/** Según el resumen de motos: APROBADA → Mi QR; PENDIENTE o RECHAZADA → Mis motos; SIN_MOTO → registrar. */
private fun pantallaSegunEstado(estadoMoto: String): String = when (estadoMoto) {
    "SIN_MOTO" -> "registroMoto"
    "APROBADA" -> "miQr"
    else -> "miMoto"
}
