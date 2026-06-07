// presentation/ui/uipublic/home/HomeScreen.kt
package com.clinicapp.presentation.ui.uipublic.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.presentation.viewmodel.EspecialidadesAdminViewModel
import com.clinicapp.theme.*

@Composable
fun HomeScreen(
    onMisCitasClick: () -> Unit,
    viewModel:       EspecialidadesAdminViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier       = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // ── Hero ──────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Surface2, Background),
                        ),
                    )
                    .padding(horizontal = 24.dp, vertical = 48.dp),
            ) {
                Column {
                    Text(
                        text       = "Tu salud,",
                        fontSize   = 32.sp,
                        fontWeight = FontWeight.Normal,
                        color      = TextSecondary,
                    )
                    Text(
                        text       = "nuestra prioridad",
                        fontSize   = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Accent,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text  = "Consulta con los mejores especialistas médicos.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onMisCitasClick,
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor   = AccentOnDark,
                        ),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mis citas", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ── Especialidades disponibles ────────────────────────
        val especialidades = state.especialidades.filter { it.activa }
        if (especialidades.isNotEmpty()) {
            item {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        text       = "Especialidades",
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color      = TextPrimary,
                    )
                    TextButton(onClick = onMisCitasClick) {
                        Text("Agendar cita", color = Accent, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(especialidades.take(8)) { esp ->
                        EspecialidadChip(especialidad = esp, onClick = onMisCitasClick)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // ── Info cards ────────────────────────────────────────
        item {
            Column(
                modifier            = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text       = "¿Cómo funciona?",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary,
                    modifier   = Modifier.padding(bottom = 4.dp),
                )
                InfoCard(
                    number = "1",
                    title  = "Elige especialidad",
                    desc   = "Selecciona la especialidad médica que necesitas.",
                    color  = Info,
                )
                InfoCard(
                    number = "2",
                    title  = "Agenda tu cita",
                    desc   = "Escoge el médico, horario y fecha disponibles.",
                    color  = Accent,
                )
                InfoCard(
                    number = "3",
                    title  = "Recibe atención",
                    desc   = "El médico registrará la consulta y receta si aplica.",
                    color  = Success,
                )
            }
        }
    }
}

// ── Composables locales ───────────────────────────────────────

@Composable
private fun EspecialidadChip(
    especialidad: Especialidad,
    onClick:      () -> Unit,
) {
    Surface(
        onClick        = onClick,
        shape          = MaterialTheme.shapes.large,
        color          = Surface,
        tonalElevation = 0.dp,
        modifier       = Modifier.width(130.dp),
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("🏥", fontSize = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text       = especialidad.nombre,
                style      = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color      = TextPrimary,
                maxLines   = 2,
            )
            Text(
                text  = "${especialidad.totalMedicos} médico(s)",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = Accent,
            )
        }
    }
}

@Composable
private fun InfoCard(
    number: String,
    title:  String,
    desc:   String,
    color:  androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape    = MaterialTheme.shapes.large,
        color    = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier         = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text       = number,
                    color      = color,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 16.sp,
                )
            }
            Column {
                Text(
                    text       = title,
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color      = TextPrimary,
                )
                Text(
                    text  = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
