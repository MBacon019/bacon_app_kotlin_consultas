// presentation/components/StatusBadge.kt
package com.clinicapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.theme.*

fun citaEstadoColor(estado: CitaEstado): Color = when (estado) {
    CitaEstado.PENDIENTE  -> StatusPending
    CitaEstado.CONFIRMADA -> StatusConfirmed
    CitaEstado.CANCELADA  -> StatusCancelled
    CitaEstado.ATENDIDA   -> StatusDelivered
}

@Composable
fun CitaEstadoBadge(estado: CitaEstado, modifier: Modifier = Modifier) {
    val color = citaEstadoColor(estado)
    Row(
        modifier          = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, RoundedCornerShape(50)),
        )
        Text(
            text       = estado.label,
            color      = color,
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp,
        )
    }
}