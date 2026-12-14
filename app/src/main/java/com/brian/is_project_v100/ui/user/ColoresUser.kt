package com.brian.is_project_v100.ui.user

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AzulPastel = Color(0xFF5FADC7)
val AzulProfundo = Color(0xFF256C85)
val TextoSobreAzul = Color(0xFF14303B)
val Fondo = Color(0xFFF2F7F9)
val TextoPrincipal = Color(0xFF1B1F22)
val TextoSecundario = Color(0xFF55616A)
val Borde = Color(0xFFC9D4DA)
val ErrorRojo = Color(0xFFB3261E)

@Composable
fun coloresCampoUser(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextoPrincipal,
    unfocusedTextColor = TextoPrincipal,
    disabledTextColor = TextoPrincipal.copy(alpha = 0.5f),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color.White,
    focusedBorderColor = AzulProfundo,
    unfocusedBorderColor = Borde,
    focusedLabelColor = AzulProfundo,
    unfocusedLabelColor = TextoSecundario,
    cursorColor = AzulProfundo,
    focusedPlaceholderColor = TextoSecundario,
    unfocusedPlaceholderColor = TextoSecundario,
    focusedTrailingIconColor = TextoSecundario,
    unfocusedTrailingIconColor = TextoSecundario,
    focusedSupportingTextColor = TextoSecundario,
    unfocusedSupportingTextColor = TextoSecundario
)
val FondoFoto = Color(0xFFE4EDF1)
val Divisor = Color(0xFFE1E9ED)

val EstadoVerdeFondo = Color(0xFFE8F2EC)
val EstadoVerdeTexto = Color(0xFF14502F)
val EstadoVerdePunto = Color(0xFF1C6B46)
val EstadoAmbarFondo = Color(0xFFFFF3D6)
val EstadoAmbarTexto = Color(0xFF6B4A00)
val EstadoAmbarPunto = Color(0xFFC28A12)
val EstadoRojoFondo = Color(0xFFFBE9E7)
val EstadoRojoTexto = Color(0xFF7F1D18)
val EstadoRojoPunto = ErrorRojo
