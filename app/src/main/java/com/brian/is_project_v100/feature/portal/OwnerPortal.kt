package com.brian.is_project_v100.feature.portal

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.brian.is_project_v100.data.SesionGuardada
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.feature.user.historial.HistorialScreen
import com.brian.is_project_v100.feature.user.mimoto.MiMotoScreen
import com.brian.is_project_v100.feature.user.miqr.MiQrScreen
import com.brian.is_project_v100.feature.user.moto.RegistroMotoScreen
import com.brian.is_project_v100.feature.user.perfil.PerfilScreen
import com.brian.is_project_v100.feature.user.registro.RegistroUserScreen
import com.brian.is_project_v100.feature.user.revision.CuentaEnRevisionScreen
import com.brian.is_project_v100.feature.auth.ChangePasswordScreen
import androidx.compose.runtime.Composable
import com.brian.is_project_v100.data.MobileSession

@Composable
fun OwnerPortal(session: MobileSession, onLogout: () -> Unit) {
    // Con sesión guardada se entra directo; las pantallas cargan del servidor el estado real.
    var pantallaActual by remember {
        mutableStateOf(
            session.copy(estadoMoto = SesionUser.estadoMoto, changePassword = SesionUser.cambioPendiente).initialScreen()
        )
    }
    // Perfil se abre desde varias pantallas; aquí se recuerda a cuál regresar.
    var pantallaAntesDePerfil by remember { mutableStateOf("miMoto") }
    val cerrarSesion = onLogout

    when (pantallaActual) {
        "changePassword" -> ChangePasswordScreen(numEmpleado = session.loginId,
            onPasswordChanged = { pantallaActual = session.copy(changePassword=false,estadoMoto=SesionUser.estadoMoto).initialScreen() })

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
