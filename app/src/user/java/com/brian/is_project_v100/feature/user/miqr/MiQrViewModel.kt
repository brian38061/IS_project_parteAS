package com.brian.is_project_v100.feature.user.miqr

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserQrApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MiQrViewModel : ViewModel() {

    private val api: UserQrApi = RetrofitInstance.retrofit.create(UserQrApi::class.java)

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
        try {
            val response = api.generarQr(SesionUser.encabezadoAuth)
            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    mostrarError("Respuesta vacía del servidor")
                    return false
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        renovando = false,
                        qr = body,
                        segundosRestantes = body.segundosVigencia
                    )
                }
                return true
            }

            when (response.code()) {
                401 -> _uiState.update {
                    it.copy(isLoading = false, renovando = false, qr = null, sesionExpirada = true)
                }
                403 -> mostrarError("Tu cuenta no está vigente. Acude a la administración de la escuela.")
                409 -> _uiState.update {
                    it.copy(isLoading = false, renovando = false, qr = null, motoNoAprobada = true)
                }
                else -> mostrarError("Error del servidor (${response.code()})")
            }
        } catch (e: Exception) {
            Log.e("MiQrVM", "Falló la generación del QR", e)
            mostrarError("No se pudo conectar al servidor")
        }
        return false
    }

    // Un QR vencido no sirve en la caseta, así que ante un error se deja de mostrar.
    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(isLoading = false, renovando = false, qr = null, errorCarga = mensaje) }
    }
}
