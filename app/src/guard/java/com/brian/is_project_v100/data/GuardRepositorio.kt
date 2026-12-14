package com.brian.is_project_v100.data

/** Todo lo que la caseta habla con el servidor. Los ViewModels usan esto, nunca [GuardApi] directo. */
class GuardRepositorio(
    private val api: GuardApi = RetrofitInstance.retrofit.create(GuardApi::class.java)
) {

    /** No registra nada: dice si es ENTRADA o SALIDA y con qué motos, y aparta el QR 60 s. */
    suspend fun validarQr(token: String, caseta: String): Resultado<ValidacionQr> =
        llamarApi("GuardRepo") { api.validar(ValidarQrRequest(token, caseta)) }

    /** Registra la entrada o salida con la moto elegida y consume el QR. */
    suspend fun registrarAcceso(token: String, caseta: String, motoId: Long): Resultado<RegistroAcceso> =
        llamarApi("GuardRepo") { api.registrarAcceso(AccesoRequest(token, caseta, motoId)) }

    suspend fun levantarIncidencia(tipo: String, descripcion: String, caseta: String, placa: String?): Resultado<Unit> =
        llamarApi("GuardRepo") { api.levantarIncidencia(IncidenciaRequest(tipo, descripcion, caseta, placa)) }

    suspend fun resumenHoy(caseta: String): Resultado<ResumenHoy> =
        llamarApi("GuardRepo") { api.resumenHoy(caseta) }
}
