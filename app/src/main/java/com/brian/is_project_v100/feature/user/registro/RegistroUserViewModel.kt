package com.brian.is_project_v100.feature.user.registro

import android.app.Application
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroUserViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = UserAuthRepositorio()
    private val _uiState = MutableStateFlow(RegistroUserUiState())
    val uiState: StateFlow<RegistroUserUiState> = _uiState
    fun onNombreChange(value: String) { _uiState.update { it.copy(nombre=value,errorMessage=null) } }
    fun onBoletaChange(value: String) { _uiState.update { it.copy(boleta=value.filter { c -> c.isLetterOrDigit() || c == '-' }.take(50),errorMessage=null) } }
    fun onTipoChange(value: String) { if (value in listOf("ESTUDIANTE","PROFESOR","TRABAJADOR")) _uiState.update { it.copy(tipoUsuario=value,errorMessage=null) } }
    fun onCorreoChange(value: String) { _uiState.update { it.copy(correo=value.trim(),errorMessage=null) } }
    fun onPasswordChange(value: String) { _uiState.update { it.copy(password=value,errorMessage=null) } }
    fun onConfirmarPasswordChange(value: String) { _uiState.update { it.copy(confirmarPassword=value,errorMessage=null) } }
    fun togglePasswordVisible() { _uiState.update { it.copy(passwordVisible=!it.passwordVisible) } }
    fun toggleAviso() { _uiState.update { it.copy(aceptoAviso=!it.aceptoAviso,errorMessage=null) } }
    fun onIne(uri: Uri?) { if (uri!=null) _uiState.update { it.copy(ineUri=uri,errorMessage=null) } }
    fun onCredencial(uri: Uri?) { if (uri!=null) _uiState.update { it.copy(credencialUri=uri,errorMessage=null) } }
    fun onNavegacionHecha() { _uiState.value=RegistroUserUiState() }
    fun registrar() {
        val current=_uiState.value
        if (current.isLoading) return
        val email=current.correo.lowercase()
        val error=when {
            current.nombre.isBlank() || current.boleta.isBlank() || email.isBlank() -> "Completa tus datos"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Escribe un correo válido"
            current.password.length !in 8..128 -> "La contraseña debe tener entre 8 y 128 caracteres"
            current.password.contains(current.boleta) -> "La contraseña no debe contener tu boleta"
            current.password!=current.confirmarPassword -> "Las contraseñas no coinciden"
            current.ineUri==null || current.credencialUri==null -> "Adjunta tu INE y credencial institucional"
            !current.aceptoAviso -> "Debes aceptar el aviso de privacidad"
            else -> null
        }
        if (error!=null) { _uiState.update { it.copy(errorMessage=error) }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading=true,errorMessage=null) }
            val documents=withContext(Dispatchers.IO) {
                runCatching {
                    leerAdjunto(getApplication(),current.ineUri!!) to leerAdjunto(getApplication(),current.credencialUri!!)
                }
            }
            if (documents.isFailure) {
                _uiState.update { it.copy(isLoading=false,errorMessage="Selecciona documentos JPG, PNG o PDF de hasta 8 MB.") }
                return@launch
            }
            val (ine,credencial)=documents.getOrThrow()
            when (val response=repositorio.registrar(current.nombre.trim(),current.boleta,email,current.password,current.tipoUsuario,ine,credencial)) {
                is Resultado.Exito -> _uiState.update { it.copy(isLoading=false,correo=email,registroExitoso=true) }
                is Resultado.Error -> _uiState.update { it.copy(isLoading=false,errorMessage=response.mensajeParaUsuario()) }
                Resultado.SinConexion -> _uiState.update { it.copy(isLoading=false,errorMessage=MENSAJE_SIN_CONEXION) }
            }
        }
    }
}
