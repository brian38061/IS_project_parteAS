package com.brian.is_project_v100.data

enum class AppRole {
    PROPIETARIO, GUARDIA;
    companion object {
        fun fromServer(code: String?): AppRole? = entries.firstOrNull { it.name == code }
    }
}
data class MobileSession(
    val token: String, val userId: Long, val role: AppRole,
    val nombre: String, val loginId: String, val correo: String,
    val estadoMoto: String, val changePassword: Boolean
) {
    fun initialScreen(checkpointSelected: Boolean = false): String = if (changePassword) "changePassword" else when (role) {
        AppRole.GUARDIA -> when {
            changePassword -> "changePassword"
            checkpointSelected -> "menu"
            else -> "checkpoint"
        }
        AppRole.PROPIETARIO -> when (estadoMoto) {
            "SIN_MOTO" -> "registroMoto"
            "APROBADA" -> "miQr"
            else -> "miMoto"
        }
    }
}
data class MobileSessionResponse(
    val token: String? = null, val userId: Long = 0, val role: String? = null,
    val nombre: String? = null, val loginId: String? = null, val correo: String? = null,
    val estadoMoto: String? = null, val changePassword: Boolean = false
)
fun validatedMobileSession(response: MobileSessionResponse, storedToken: String? = null): MobileSession? {
    val role=AppRole.fromServer(response.role) ?: return null
    val token=response.token ?: storedToken ?: return null
    if (response.userId<=0 || !Regex("^[A-Za-z0-9_-]{43}$").matches(token) || response.nombre.isNullOrBlank()) return null
    return MobileSession(token,response.userId,role,response.nombre,response.loginId.orEmpty(),response.correo.orEmpty(),
        response.estadoMoto ?: "SIN_MOTO",response.changePassword)
}
