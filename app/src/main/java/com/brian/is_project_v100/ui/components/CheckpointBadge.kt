package com.brian.is_project_v100.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brian.is_project_v100.ui.user.AzulProfundo
import com.brian.is_project_v100.ui.user.TextoSobreAzul

/** Insignia con el estacionamiento donde está el guardia (mismo estilo que las insignias de estado del usuario). */
@Composable
fun CheckpointBadge(nombreEntrada: String) {
    Row(
        modifier = Modifier
            .padding(bottom = 12.dp)
            .clip(CircleShape)
            .background(Color(0xFFE6F3F7))
            .border(1.dp, Color(0xFFB7DCE8), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = AzulProfundo,
            modifier = Modifier.size(16.dp)
        )
        Text(text = nombreEntrada, color = TextoSobreAzul, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
