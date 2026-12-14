package com.brian.is_project_v100.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.components.BotonPrimarioApp
import com.brian.is_project_v100.ui.user.*

@Composable
fun UnifiedLoginScreen(
    state: UnifiedAuthState, model: UnifiedAuthViewModel,
    onRegister: () -> Unit, onRecover: (String) -> Unit, onReview: (String) -> Unit
) {
    LaunchedEffect(state.reviewMessage) {
        state.reviewMessage?.let { message -> model.navigationHandled();onReview(message) }
    }
    Column(Modifier.fillMaxSize().background(Fondo).verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(AzulPastel,RoundedCornerShape(bottomEnd=32.dp))
            .statusBarsPadding().padding(horizontal=28.dp,vertical=40.dp)) {
            Text("ESCOM ZACATENCO",color=TextoSobreAzul,fontSize=12.sp,letterSpacing=1.5.sp)
            Spacer(Modifier.height(12.dp))
            Text("DevShark",color=TextoSobreAzul,fontSize=34.sp,fontWeight=FontWeight.Bold)
            Text("Control de acceso de motocicletas",color=TextoSobreAzul,fontSize=14.sp)
        }
        Card(Modifier.padding(horizontal=20.dp).offset(y=(-22).dp).fillMaxWidth(),
            shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
            Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
                Text("Iniciar sesión",fontSize=22.sp,fontWeight=FontWeight.SemiBold,color=TextoPrincipal)
                OutlinedTextField(
                    value=state.identifier,onValueChange=model::identifier,label={Text("Correo o número de empleado")},
                    singleLine=true,enabled=!state.loginLoading,colors=coloresCampoUser(),modifier=Modifier.fillMaxWidth(),
                    keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Text)
                )
                OutlinedTextField(
                    value=state.password,onValueChange=model::password,label={Text("Contraseña")},
                    singleLine=true,enabled=!state.loginLoading,colors=coloresCampoUser(),modifier=Modifier.fillMaxWidth(),
                    visualTransformation=if(state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon={TextButton(onClick=model::togglePassword,enabled=!state.loginLoading) {
                        Text(if(state.passwordVisible) "Ocultar" else "Mostrar",fontSize=11.sp)
                    }}
                )
                state.error?.let { Text(it,color=ErrorRojo,fontSize=13.sp) }
                BotonPrimarioApp("Entrar",onClick=model::login,isLoading=state.loginLoading)
                TextButton(onClick={onRecover(state.identifier.takeIf { '@' in it }.orEmpty())},enabled=!state.loginLoading) {
                    Text("Recuperar contraseña",color=AzulProfundo)
                }
                HorizontalDivider()
                TextButton(onClick=onRegister,enabled=!state.loginLoading) { Text("Crear cuenta",color=AzulProfundo) }
            }
        }
    }
}
