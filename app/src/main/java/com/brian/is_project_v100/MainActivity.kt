package com.brian.is_project_v100

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brian.is_project_v100.data.AppRole
import com.brian.is_project_v100.data.SesionGuardada
import com.brian.is_project_v100.feature.auth.UnifiedAuthViewModel
import com.brian.is_project_v100.feature.portal.*
import com.brian.is_project_v100.ui.theme.IS_Project_v100Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle=SystemBarStyle.light(android.graphics.Color.TRANSPARENT,android.graphics.Color.TRANSPARENT),
            navigationBarStyle=SystemBarStyle.light(android.graphics.Color.TRANSPARENT,android.graphics.Color.TRANSPARENT))
        SesionGuardada.inicializar(this)
        setContent {
            IS_Project_v100Theme(darkTheme=false,dynamicColor=false) { DevSharkApp() }
        }
    }
}
@Composable
private fun DevSharkApp(model: UnifiedAuthViewModel = viewModel()) {
    val state by model.state.collectAsState()
    val session=state.session
    when {
        state.restoring -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { CircularProgressIndicator() }
        state.restoreError!=null -> Column(
            Modifier.fillMaxSize().padding(28.dp),verticalArrangement=Arrangement.Center,
            horizontalAlignment=Alignment.CenterHorizontally) {
            Text(state.restoreError.orEmpty())
            Spacer(Modifier.height(16.dp))
            Button(onClick=model::retry) { Text("Reintentar") }
            TextButton(onClick=model::logout) { Text("Usar otra cuenta") }
        }
        session==null -> ScopedViewModels("guest") { GuestPortal(state,model) }
        else -> ScopedViewModels(session.token) {
            // La sesión validada por el servidor decide el único árbol de pantallas activo.
            when (session.role) {
                AppRole.PROPIETARIO -> OwnerPortal(session,model::logout)
                AppRole.GUARDIA -> GuardPortal(session,model::logout)
            }
        }
    }
}
private class PortalViewModelOwner(application: Application) : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
    override val viewModelStore=ViewModelStore()
    override val defaultViewModelProviderFactory=ViewModelProvider.AndroidViewModelFactory.getInstance(application)
}
@Composable
private fun ScopedViewModels(sessionKey: String, content: @Composable () -> Unit) {
    val application=LocalContext.current.applicationContext as Application
    val owner=remember(sessionKey) { PortalViewModelOwner(application) }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    key(sessionKey) {
        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { content() }
    }
}
