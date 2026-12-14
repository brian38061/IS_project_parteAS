package com.brian.is_project_v100.data
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Envía datos y documentos para revisión administrativa. No crea una sesión. */
class UserAuthRepositorio(private val api: UserAuthApi = RetrofitInstance.retrofit.create(UserAuthApi::class.java)) {
    suspend fun registrar(nombre: String, boleta: String, correo: String, password: String, tipoUsuario: String,
                          ine: ArchivoAdjunto, credencial: ArchivoAdjunto): Resultado<Unit> {
        val result=llamarApi("UserAuthRepo") {
            fun texto(value: String)=value.toRequestBody("text/plain".toMediaType())
            fun archivo(value: ArchivoAdjunto,campo: String)=MultipartBody.Part.createFormData(
                campo,value.nombre,value.bytes.toRequestBody(value.tipo.toMediaType()))
            api.registro(texto(nombre),texto(boleta),texto(correo),texto(password),texto(tipoUsuario),texto("1"),
                archivo(ine,"ine"),archivo(credencial,"credencial"))
        }
        return when (result) {
            is Resultado.Exito -> if (result.datos.estadoCuenta=="EN_REVISION" && result.datos.aprobacionRequerida==true)
                Resultado.Exito(Unit) else Resultado.Error(502,"Actualiza DevShark y el portal para enviar la solicitud a revisión.")
            is Resultado.Error -> result
            Resultado.SinConexion -> Resultado.SinConexion
        }
    }
}
