package com.brian.is_project_v100

import com.brian.is_project_v100.data.*
import org.junit.Assert.*
import org.junit.Test

class SessionRoutingTest {
    private val token="A".repeat(43)
    private fun response(role: String, mustChange: Boolean=false, moto: String="APROBADA") =
        MobileSessionResponse(token=token,userId=42,role=role,nombre="Prueba",loginId="cuenta",
            correo="test@example.test",estadoMoto=moto,changePassword=mustChange)

    @Test fun guardWithApprovedMotorcycleStillOpensGuardPortal() {
        val session=validatedMobileSession(response("GUARDIA"))!!
        assertEquals(AppRole.GUARDIA,session.role)
        assertEquals("checkpoint",session.initialScreen())
        assertEquals("menu",session.initialScreen(checkpointSelected=true))
    }
    @Test fun temporaryGuardPasswordTakesPrecedenceOverSavedCheckpoint() {
        val session=validatedMobileSession(response("GUARDIA",mustChange=true))!!
        assertEquals("changePassword",session.initialScreen(checkpointSelected=true))
    }
    @Test fun ownerOpensQrOrRegistrationAccordingToServerState() {
        assertEquals("miQr",validatedMobileSession(response("PROPIETARIO"))!!.initialScreen())
        assertEquals("registroMoto",validatedMobileSession(response("PROPIETARIO",moto="SIN_MOTO"))!!.initialScreen())
        assertEquals("miMoto",validatedMobileSession(response("PROPIETARIO",moto="PENDIENTE"))!!.initialScreen())
    }
    @Test fun unexpectedServerRoleHasNoFallbackPortal() {
        assertNull(validatedMobileSession(response("SUPERADMINISTRADOR")))
        assertNull(validatedMobileSession(response("ADMIN")))
        assertNull(validatedMobileSession(response("GUARDIA").copy(role=null)))
    }
    @Test fun restoreNeedsValidTokenAndUsesFreshServerRole() {
        val restored=validatedMobileSession(response("PROPIETARIO").copy(token=null),token)!!
        assertEquals(AppRole.PROPIETARIO,restored.role)
        assertNull(validatedMobileSession(response("GUARDIA").copy(token=null)))
        assertNull(validatedMobileSession(response("GUARDIA").copy(token="bad")))
        assertNull(validatedMobileSession(response("GUARDIA").copy(userId=0)))
    }

    @org.junit.Test fun ownerTemporaryPasswordRequiresChange() {
        val session = MobileSession("A".repeat(43),5,AppRole.PROPIETARIO,"Propietario","owner:1:5","test@example.test","APROBADA",true)
        org.junit.Assert.assertEquals("changePassword",session.initialScreen())
    }
}
