package com.brian.is_project_v100.feature.user.miqr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserCuentaRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MiQrViewModel : ViewModel() {

    private val repositorio = UserCuentaRepositorio()

    private val _uiState = MutableStateFlow(MiQrUiState())
    val uiState: StateFlow<MiQrUiState> = _uiState

    private var rotacion: Job? = null

    /**
     * Pide un QR y, cuando se le acaba la vigencia, pide otro. Se llama al mostrarse la pantalla
     * y se detiene al salir o al mandar la app a segundo plano, para no pedir tokens que nadie ve.
     */
    fun iniciar() {
        if (rotacion?.isActive == true) return
        _uiState.value = MiQrUiState()

        rotacion = viewModelScope.launch {
            while (isActive) {
                if (!pedirQr()) break
                // La cuenta regresiva usa la vigencia que manda el servidor, no el reloj del celular.
                while (_uiState.value.segundosRestantes > 0) {
                    delay(1_000)
                    _uiState.update { it.copy(segundosRestantes = it.segundosRestantes - 1) }
                }
            }
        }
    }

    fun detener() {
        rotacion?.cancel()
        rotacion = null
    }

    fun reintentar() {
        detener()
        iniciar()
    }

    fun onNavegacionHecha() {
        _uiState.update { it.copy(sesionExpirada = false) }
    }

    /** Devuelve true si obtuvo un QR nuevo; si no, deja el error en el estado y la rotación se detiene. */
    private suspend fun pedirQr(): Boolean {
        _uiState.update { it.copy(renovando = true, errorCarga = null) }
        when (val resultado = repositorio.generarQr()) {
            is Resultado.Exito -> {
                val qr = resultado.datos
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        renovando = false,
                        qr = qr,
                        segundosRestantes = qr.segundosVigencia
                    )
                }
                return true
            }
            // 401: la sesión se borra sola (RetrofitInstance) y la app regresa al login.
            is Resultado.Error -> when (resultado.codigo) {
                403 -> mostrarError("Tu cuenta no está vigente. Acude a la administración de la escuela.")
                409 -> _uiState.update {
                    it.copy(isLoading = false, renovando = false, qr = null, motoNoAprobada = true)
                }
                else -> mostrarError(resultado.mensajeParaUsuario())
            }
            Resultado.SinConexion -> mostrarError(MENSAJE_SIN_CONEXION)
        }
        return false
    }

    // Un QR vencido no sirve en la caseta, así que ante un error se deja de mostrar.
    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(isLoading = false, renovando = false, qr = null, errorCarga = mensaje) }
    }
}
