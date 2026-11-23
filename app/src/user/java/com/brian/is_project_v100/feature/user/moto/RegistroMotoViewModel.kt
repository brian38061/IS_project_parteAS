package com.brian.is_project_v100.feature.user.moto

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brian.is_project_v100.data.RetrofitInstance
import com.brian.is_project_v100.data.SesionUser
import com.brian.is_project_v100.data.UserMotoApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class RegistroMotoViewModel(application: Application) : AndroidViewModel(application) {

    private val api: UserMotoApi = RetrofitInstance.retrofit.create(UserMotoApi::class.java)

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
            try {
                val fotoParte = withContext(Dispatchers.IO) { crearParteArchivo("foto", fotoUri) }
                val tarjetaParte = withContext(Dispatchers.IO) { crearParteArchivo("tarjeta", tarjetaUri) }

                val response = api.registrarMoto(
                    autorizacion = SesionUser.encabezadoAuth,
                    placa = current.placa.comoTexto(),
                    marca = current.marca.comoTexto(),
                    modelo = current.modelo.comoTexto(),
                    color = current.color.comoTexto(),
                    foto = fotoParte,
                    tarjeta = tarjetaParte
                )

                if (response.isSuccessful) {
                    SesionUser.estadoMoto = response.body()?.estadoMoto ?: "PENDIENTE"
                    _uiState.update { it.copy(isLoading = false, registroExitoso = true) }
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "Revisa los datos. La tarjeta debe ser una foto o un PDF."
                        401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
                        403 -> "Ya tienes una motocicleta registrada"
                        409 -> "Esa placa ya está registrada por otro usuario"
                        413 -> "Los archivos son demasiado grandes"
                        else -> "Error del servidor (${response.code()})"
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = mensaje) }
                }
            } catch (e: Exception) {
                Log.e("RegistroMotoVM", "Falló el registro de moto", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "No se pudo conectar al servidor")
                }
            }
        }
    }

    private fun crearParteArchivo(nombreCampo: String, uri: Uri): MultipartBody.Part {
        val resolver = getApplication<Application>().contentResolver
        val tipo = resolver.getType(uri) ?: "application/octet-stream"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("No se pudo leer el archivo")
        val nombre = nombreDeArchivo(uri) ?: "$nombreCampo.bin"
        return MultipartBody.Part.createFormData(
            nombreCampo,
            nombre,
            bytes.toRequestBody(tipo.toMediaType())
        )
    }

    private fun nombreDeArchivo(uri: Uri): String? {
        val resolver = getApplication<Application>().contentResolver
        return resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }

    private fun String.comoTexto(): RequestBody =
        trim().toRequestBody("text/plain".toMediaType())
}