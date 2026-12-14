package com.brian.is_project_v100.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnifiedAuthState(
    val session: MobileSession? = null,
    val restoring: Boolean = false, val restoreError: String? = null,
    val identifier: String = "", val password: String = "", val passwordVisible: Boolean = false,
    val loginLoading: Boolean = false, val error: String? = null, val reviewMessage: String? = null
)
class UnifiedAuthViewModel : ViewModel() {
    private val repository=UnifiedAuthRepository()
    private val _state=MutableStateFlow(UnifiedAuthState(restoring=SesionGuardada.token!=null))
    val state: StateFlow<UnifiedAuthState> = _state
    init {
        viewModelScope.launch {
            SesionGuardada.activa.collectLatest { active ->
                if (!active) {
                    _state.value=UnifiedAuthState()
                } else if (_state.value.session?.token!=SesionGuardada.token) {
                    restore()
                }
            }
        }
    }
    fun identifier(value: String) { _state.update { it.copy(identifier=value.take(254),error=null) } }
    fun password(value: String) { _state.update { it.copy(password=value.take(128),error=null) } }
    fun togglePassword() { _state.update { it.copy(passwordVisible=!it.passwordVisible) } }
    fun navigationHandled() { _state.update { it.copy(reviewMessage=null,password="") } }
    fun login() {
        val input=_state.value
        if (input.loginLoading) return
        if (input.identifier.isBlank() || input.password.isBlank()) {
            _state.update { it.copy(error="Completa tu identificador y contraseña") };return
        }
        viewModelScope.launch {
            _state.update { it.copy(loginLoading=true,error=null) }
            when (val result=repository.login(input.identifier,input.password)) {
                is Resultado.Exito -> {
                    repository.persist(result.datos)
                    _state.value=UnifiedAuthState(session=result.datos)
                }
                is Resultado.Error -> {
                    if (result.codigo==403 && result.extra["estadoCuenta"] in listOf("EN_REVISION","RECHAZADA")) {
                        _state.update { it.copy(loginLoading=false,password="",reviewMessage=result.mensajeParaUsuario() +
                            result.extra["motivoRevision"]?.takeIf { reason -> reason.isNotBlank() }?.let { reason -> "\n$reason" }.orEmpty()) }
                    } else {
                        _state.update { it.copy(loginLoading=false,password="",error=result.mensajeParaUsuario()) }
                    }
                }
                Resultado.SinConexion -> _state.update { it.copy(loginLoading=false,error=MENSAJE_SIN_CONEXION) }
            }
        }
    }
    private suspend fun restore() {
        val token=SesionGuardada.token ?: return
        _state.update { it.copy(restoring=true,restoreError=null) }
        val result=repository.restore(token)
        if (SesionGuardada.token!=token) return
        when (result) {
            is Resultado.Exito -> {
                repository.persist(result.datos)
                _state.value=UnifiedAuthState(session=result.datos)
            }
            is Resultado.Error -> _state.update { it.copy(session=null,restoring=false,restoreError=result.mensajeParaUsuario()) }
            Resultado.SinConexion -> _state.update { it.copy(session=null,restoring=false,restoreError=MENSAJE_SIN_CONEXION) }
        }
    }
    fun retry() {
        if (!_state.value.restoring) viewModelScope.launch { restore() }
    }
    fun logout() {
        SesionGuardada.cerrar()
        _state.value=UnifiedAuthState()
    }
}
