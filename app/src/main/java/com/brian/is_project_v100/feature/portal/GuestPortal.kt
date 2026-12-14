package com.brian.is_project_v100.feature.portal
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.brian.is_project_v100.feature.auth.*
import com.brian.is_project_v100.feature.user.registro.RegistroUserScreen
import com.brian.is_project_v100.feature.user.revision.CuentaEnRevisionScreen

@Composable
fun GuestPortal(auth: UnifiedAuthState, model: UnifiedAuthViewModel) {
    var screen by rememberSaveable { mutableStateOf("login") }
    var reason by rememberSaveable { mutableStateOf<String?>(null) }
    when(screen) {
        "login" -> UnifiedLoginScreen(auth,model,onRegister={screen="registro"},
            onRecover={screen="recuperar"},
            onReview={reason=it;screen="revision"})
        "registro" -> RegistroUserScreen(onRegistroExitoso={reason=null;screen="revision"},onIrALogin={screen="login"})
        "revision" -> CuentaEnRevisionScreen(onIrALogin={screen="login"},motivo=reason)
        "recuperar" -> Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(28.dp),
            verticalArrangement=Arrangement.Center) {
            Text("Recuperar acceso",style=MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))
            Text("Solicita a administración el restablecimiento de tu contraseña. Después de comprobar tu identidad, recibirás una contraseña temporal y la cambiarás al entrar.")
            Spacer(Modifier.height(16.dp))
            Button(onClick={screen="login"}) { Text("Volver a iniciar sesión") }
        }
    }
}
