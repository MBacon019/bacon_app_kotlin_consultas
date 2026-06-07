// presentation/ui/admin/dashboard/DashboardScreen.kt
package com.clinicapp.presentation.ui.admin.dashboard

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
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.components.citaEstadoColor
import com.clinicapp.presentation.viewmodel.DashboardStats
import com.clinicapp.presentation.viewmodel.DashboardUiState
import com.clinicapp.presentation.viewmodel.DashboardViewModel
import com.clinicapp.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel:  DashboardViewModel = hiltViewModel(),
) {
    val state       by viewModel.state.collectAsState()
    val lastUpdated by viewModel.lastUpdated.collectAsState()

    when (val s = state) {
        is DashboardUiState.Loading ->
            LoadingScreen("Cargando dashboard...")
        is DashboardUiState.Error   -> {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚠️ ${s.message}", color = Error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = viewModel::load,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                        Text("Reintentar", color = AccentOnDark)
                    }
                }
            }
        }
        is DashboardUiState.Success ->
            DashboardContent(
                stats       = s.stats,
                lastUpdated = lastUpdated,
                onNavigate  = onNavigate,
                onRefresh   = viewModel::load,
            )
    }
}

@Composable
private fun DashboardContent(
    stats:       DashboardStats,
    lastUpdated: Long,
    onNavigate:  (String) -> Unit,
    onRefresh:   () -> Unit,
) {
    val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timeStr = if (lastUpdated > 0) timeFmt.format(Date(lastUpdated)) else "—"

    LazyColumn(
        modifier            = Modifier.fillMaxSize().background(Background),
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header
        item {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text       = "Dashboard",
                        style      = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color      = TextPrimary,
                    )
                    Text(
                        text  = "Actualizado: $timeStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextFaint,
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Accent)
                }
            }
        }

        // ── KPIs fila 1: Especialidades + Médicos ─────────────
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title    = "Especialidades",
                    value    = stats.especialidadesActivas.toString(),
                    subtitle = "${stats.totalEspecialidades} total",
                    icon     = Icons.Default.LocalHospital,
                    color    = Info,
                    onClick  = { onNavigate("admin/especialidades") },
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    title    = "Médicos activos",
                    value    = stats.medicosActivos.toString(),
                    subtitle = "${stats.totalMedicos} total",
                    icon     = Icons.Default.Person,
                    color    = Accent,
                    onClick  = { onNavigate("admin/medicos") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // ── KPIs fila 2: Pacientes + Citas ────────────────────
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title    = "Pacientes",
                    value    = stats.pacientesActivos.toString(),
                    subtitle = "${stats.totalPacientes} registrados",
                    icon     = Icons.Default.Group,
                    color    = Success,
                    onClick  = { onNavigate("admin/pacientes") },
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    title    = "Citas totales",
                    value    = stats.totalCitas.toString(),
                    subtitle = if (stats.citasPendientes > 0)
                        "${stats.citasPendientes} pendientes" else null,
                    icon     = Icons.Default.DateRange,
                    color    = Warning,
                    hasAlert = stats.citasPendientes > 0,
                    onClick  = { onNavigate("admin/citas") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // ── KPI fila 3: Consultas ─────────────────────────────
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard(
                    title   = "Consultas",
                    value   = stats.totalConsultas.toString(),
                    icon    = Icons.Default.Assignment,
                    color   = Info,
                    onClick = { onNavigate("admin/consultas") },
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    title   = "Citas confirmadas",
                    value   = stats.citasConfirmadas.toString(),
                    icon    = Icons.Default.CheckCircle,
                    color   = Success,
                    onClick = { onNavigate("admin/citas") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // ── Citas por estado ──────────────────────────────────
        if (stats.citasPorEstado.isNotEmpty()) {
            item {
                Surface(
                    color    = Surface,
                    shape    = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically,
                        ) {
                            Text(
                                text       = "Citas por estado",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color      = TextPrimary,
                            )
                            TextButton(onClick = { onNavigate("admin/citas") }) {
                                Text("Ver todas", color = Accent, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Spacer(Modifier.height(16.dp))

                        val total = stats.totalCitas.coerceAtLeast(1)
                        stats.citasPorEstado.entries.forEach { (estadoValue, count) ->
                            val estado = CitaEstado.fromValue(estadoValue)
                            val color  = citaEstadoColor(estado)
                            val pct    = (count.toFloat() / total).coerceIn(0.02f, 1f)

                            Column(modifier = Modifier.padding(bottom = 10.dp)) {
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text  = estado.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                    Text(
                                        text       = count.toString(),
                                        style      = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color      = color,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .background(Surface2, MaterialTheme.shapes.extraSmall),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pct)
                                            .fillMaxHeight()
                                            .background(color, MaterialTheme.shapes.extraSmall),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Acciones rápidas ──────────────────────────────────
        item {
            Surface(
                color    = Surface,
                shape    = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "⚡ Acciones rápidas",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = TextPrimary,
                        modifier   = Modifier.padding(bottom = 12.dp),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(
                            Triple("+ Especialidad", Info,    "admin/especialidades"),
                            Triple("+ Médico",       Accent,  "admin/medicos"),
                            Triple("Ver citas",      Warning, "admin/citas"),
                            Triple("Pacientes",      Success, "admin/pacientes"),
                            Triple("Horarios",       Info,    "admin/horarios"),
                        )) { (label, color, route) ->
                            Surface(
                                onClick  = { onNavigate(route) },
                                color    = color.copy(alpha = 0.1f),
                                shape    = MaterialTheme.shapes.medium,
                            ) {
                                Text(
                                    text       = label,
                                    color      = color,
                                    fontWeight = FontWeight.Bold,
                                    style      = MaterialTheme.typography.bodySmall,
                                    modifier   = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
