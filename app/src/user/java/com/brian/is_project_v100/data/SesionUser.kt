package com.brian.is_project_v100.data

object SesionUser {

    var token: String? = null
        private set
    var nombre: String = ""
        private set
    var correo: String = ""
        private set
    var estadoMoto: String = "SIN_MOTO"

    val encabezadoAuth: String
        get() = "Bearer ${token.orEmpty()}"

    fun iniciar(token: String, nombre: String, correo: String, estadoMoto: String) {
        this.token = token
        this.nombre = nombre
        this.correo = correo
        this.estadoMoto = estadoMoto
    }

    fun cerrar() {
        token = null
        nombre = ""
        correo = ""
        estadoMoto = "SIN_MOTO"
    }
}