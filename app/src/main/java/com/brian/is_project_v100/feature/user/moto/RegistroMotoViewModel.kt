package com.brian.is_project_v100.feature.user.moto

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.ArchivoAdjunto
import com.brian.is_project_v100.data.MAX_MOTOS
import com.brian.is_project_v100.data.MENSAJE_SIN_CONEXION
import com.brian.is_project_v100.data.Resultado
import com.brian.is_project_v100.data.UserMotoRepositorio
import com.brian.is_project_v100.data.mensajeParaUsuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroMotoViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = UserMotoRepositorio()

    private val _uiState = MutableStateFlow(RegistroMotoUiState())
    val uiState: StateFlow<RegistroMotoUiState> = _uiState

    private val regexPlaca = Regex("^[A-Z0-9-]{5,8}$")

    fun onPlacaChange(value: String) {
        val limpia = value.uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(8)
        _uiState.update { it.copy(placa = limpia, errorMessage = null) }
    }

    fun onMarcaChange(value: String) {
        _uiState.update { it.copy(marca = value, errorMessage = null) }
    }

    fun onColorChange(value: String) {
        _uiState.update { it.copy(color = value, errorMessage = null) }
    }

    fun onModeloChange(value: String) {
        _uiState.update { it.copy(modelo = value, errorMessage = null) }
    }

    fun onFotoSeleccionada(uri: Uri?) {
        if (uri != null) {
            _uiState.update { it.copy(fotoUri = uri, errorMessage = null) }
        }
    }

    fun onFotoPlacaSeleccionada(uri: Uri?) {
        if (uri != null) _uiState.update { it.copy(fotoPlacaUri = uri, errorMessage = null) }
    }
    fun onTarjetaSeleccionada(uri: Uri?) {
        if (uri != null) {
            _uiState.update {
                it.copy(tarjetaUri = uri, tarjetaNombre = nombreDeArchivo(uri), errorMessage = null)
            }
        }
    }

    fun onNavegacionHecha() {
        _uiState.update { RegistroMotoUiState() }
    }

    fun registrar() {
        val current = _uiState.value
        val fotoUri = current.fotoUri
        val tarjetaUri = current.tarjetaUri

        if (fotoUri == null) {
            _uiState.update { it.copy(errorMessage = "Agrega la foto de la motocicleta") }
            return
        }
        val fotoPlacaUri = current.fotoPlacaUri
        if (fotoPlacaUri == null) {
            _uiState.update { it.copy(errorMessage = "Agrega una fotografía legible de la placa") }
            return
        }
        if (tarjetaUri == null) {
            _uiState.update { it.copy(errorMessage = "Agrega la tarjeta de circulación") }
            return
        }
        if (current.placa.isBlank() || current.marca.isBlank() ||
            current.color.isBlank() || current.modelo.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = "Completa todos los campos") }
            return
        }
        if (!regexPlaca.matches(current.placa)) {
            _uiState.update {
                it.copy(errorMessage = "La placa debe tener de 5 a 8 caracteres: letras, números o guion")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val archivos = withContext(Dispatchers.IO) {
                try {
                    Triple(leerArchivo("foto", fotoUri), leerArchivo("tarjeta", tarjetaUri), leerArchivo("fotoPlaca", fotoPlacaUri))
                } catch (e: Exception) {
                    Log.e("RegistroMotoVM", "No se pudo leer un archivo elegido", e)
                    null
                }
            }
            if (archivos == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No se pudo abrir uno de los archivos. Elígelo de nuevo.")
                }
                return@launch
            }

            val resultado = repositorio.registrar(
                placa = current.placa,
                marca = current.marca,
                modelo = current.modelo,
                color = current.color,
                foto = archivos.first,
                tarjeta = archivos.second,
                fotoPlaca = archivos.third
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update { it.copy(isLoading = false, registroExitoso = true) }
                is Resultado.Error -> {
                    val mensaje = when (resultado.codigo) {
                        400 -> "Revisa los datos. La tarjeta debe ser una foto o un PDF."
                        403 -> "Ya tienes $MAX_MOTOS motocicletas registradas"
                        409 -> "Esa placa ya está registrada"
                        413 -> "Los archivos son demasiado grandes"
                        else -> resultado.mensajeParaUsuario()
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
                Resultado.SinConexion -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = MENSAJE_SIN_CONEXION)
                }
            }
        }
    }

    private fun leerArchivo(nombreCampo: String, uri: Uri): ArchivoAdjunto {
        return com.brian.is_project_v100.data.leerAdjunto(getApplication(), uri)
    }

    private fun nombreDeArchivo(uri: Uri): String? {
        val resolver = getApplication<Application>().contentResolver
        return resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }
}