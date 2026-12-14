package com.brian.is_project_v100.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Archivo elegido por el usuario (foto o tarjeta de circulación), ya leído del teléfono. */
class ArchivoAdjunto(val nombre: String, val tipo: String, val bytes: ByteArray)

/** Máximo de motos por usuario entre PENDIENTE y APROBADA (el servidor también lo valida). */
const val MAX_MOTOS = 2

/** APROBADA si alguna lo está; si no PENDIENTE; si no RECHAZADA; si no SIN_MOTO (igual que el servidor). */
fun resumenEstadoMoto(motos: List<Moto>): String {
    val estados = motos.map { it.estado }.toSet()
    return listOf("APROBADA", "PENDIENTE", "SUSPENDIDA", "RECHAZADA").firstOrNull { it in estados } ?: "SIN_MOTO"
}

class UserMotoRepositorio(
    private val api: UserMotoApi = RetrofitInstance.retrofit.create(UserMotoApi::class.java)
) {

    /** También actualiza el resumen guardado en la sesión (decide si se muestra la barra inferior). */
    suspend fun listar(): Resultado<List<Moto>> =
        llamarApi("UserMotoRepo") { api.listarMotos() }.mapear { motos ->
            SesionUser.estadoMoto = resumenEstadoMoto(motos)
            motos
        }

    suspend fun registrar(
        placa: String,
        marca: String,
        modelo: String,
        color: String,
        foto: ArchivoAdjunto,
        fotoPlaca: ArchivoAdjunto,
        tarjeta: ArchivoAdjunto
    ): Resultado<Moto> = llamarApi("UserMotoRepo") {
        api.registrarMoto(
            placa = placa.comoTexto(),
            marca = marca.comoTexto(),
            modelo = modelo.comoTexto(),
            color = color.comoTexto(),
            foto = foto.comoParte("foto"),
            fotoPlaca = fotoPlaca.comoParte("fotoPlaca"),
            tarjeta = tarjeta.comoParte("tarjeta")
        )
    }

    /** PENDIENTE o RECHAZADA se cancela; APROBADA se da de baja. El historial se conserva. */
    suspend fun eliminar(id: Long): Resultado<Unit> =
        llamarApi("UserMotoRepo") { api.eliminarMoto(id) }

    private fun String.comoTexto(): RequestBody = trim().toRequestBody("text/plain".toMediaType())

    private fun ArchivoAdjunto.comoParte(campo: String): MultipartBody.Part =
        MultipartBody.Part.createFormData(campo, nombre, bytes.toRequestBody(tipo.toMediaType()))
}
