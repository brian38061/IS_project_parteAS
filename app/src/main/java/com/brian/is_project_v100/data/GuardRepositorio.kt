package com.brian.is_project_v100.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class GuardRepositorio(private val api: GuardApi = RetrofitInstance.retrofit.create(GuardApi::class.java)) {
    suspend fun validarQr(token: String, caseta: String): Resultado<ValidacionQr> =
        llamarApi("GuardRepo") { api.validar(ValidarQrRequest(token, caseta)) }

    suspend fun registrarAcceso(
        scanId: String, caseta: String, motoId: Long, requestKey: String,
        fotoMoto: ByteArray?, fotoPlaca: ByteArray?
    ): Resultado<RegistroAcceso> = llamarApi("GuardRepo") {
        api.registrarAcceso(
            requestKey, scanId.texto(), caseta.texto(), motoId.toString().texto(),
            fotoMoto?.parte("fotoMoto"), fotoPlaca?.parte("fotoPlaca")
        )
    }
    suspend fun levantarIncidencia(tipo: String, descripcion: String, caseta: String, placa: String?): Resultado<Unit> =
        llamarApi("GuardRepo") { api.levantarIncidencia(IncidenciaRequest(tipo, descripcion, caseta, placa)) }
    suspend fun resumenHoy(caseta: String): Resultado<ResumenHoy> = llamarApi("GuardRepo") { api.resumenHoy(caseta) }
    private fun String.texto() = toRequestBody("text/plain".toMediaType())
    private fun ByteArray.parte(name: String) =
        MultipartBody.Part.createFormData(name, "$name.jpg", toRequestBody("image/jpeg".toMediaType()))
}
