// presentation/ui/admin/citas/CitasAdminScreen.kt
package com.clinicapp.presentation.ui.admin.citas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.presentation.components.CitaEstadoBadge
import com.clinicapp.presentation.components.ErrorScreen
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.components.citaEstadoColor
import com.clinicapp.presentation.utils.formatearFechaCita
import com.clinicapp.presentation.viewmodel.CitasAdminViewModel
import com.clinicapp.theme.*

private val ESTADO_FILTERS = listOf(
    "" to "Todos",
    CitaEstado.PENDIENTE.value  to "Pendientes",
    CitaEstado.CONFIRMADA.value to "Confirmadas",
    CitaEstado.CANCELADA.value  to "Canceladas",
    CitaEstado.ATENDIDA.value   to "Atendidas",
)

@Composable
fun CitasAdminScreen(
    viewModel: CitasAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val listState  = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total       = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 2 && !state.isLoadingMore && state.hasMore
        }
    }
    LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) viewModel.loadMore() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        Surface(color = Surface, tonalElevation = 0.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            "Citas",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            "${state.total} cita(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, null, tint = TextSecondary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ESTADO_FILTERS) { (value, label) ->
                        FilterChip(
                            selected = state.estadoFilter == value,
                            onClick  = { viewModel.setEstadoFilter(value) },
                            label    = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Accent,
                                selectedLabelColor     = AccentOnDark,
                                containerColor         = Surface2,
                                labelColor             = TextSecondary,
                            ),
                        )
                    }
                }
            }
        }

        when {
            state.isLoading && state.citas.isEmpty() -> LoadingScreen("Cargando citas...")
            state.error != null && state.citas.isEmpty() -> ErrorScreen(state.error!!, onRetry = viewModel::refresh)
            state.citas.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📅", fontSize = 52.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text       = "Sin citas",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            text  = if (state.estadoFilter.isBlank()) "Aún no hay citas"
                            else "Sin citas con este estado",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    state          = listState,
                    modifier       = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.citas, key = { it.id }) { cita ->
                        CitaAdminCard(
                            cita        = cita,
                            onConfirmar = { viewModel.confirmarCita(cita.id) },
                            onCancelar  = { viewModel.cancelarCita(cita.id) },
                            onEstado    = { nuevoEstado -> viewModel.changeEstado(cita.id, nuevoEstado) },
                        )
                    }

                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier         = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color       = Accent,
                                    modifier    = Modifier.size(28.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── CitaAdminCard ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CitaAdminCard(
    cita:        Cita,
    onConfirmar: () -> Unit,
    onCancelar:  () -> Unit,
    onEstado:    (CitaEstado) -> Unit,
) {
    var estadoExpanded by remember { mutableStateOf(false) }

    Surface(
        shape    = MaterialTheme.shapes.large,
        color    = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = "Cita #${cita.id}",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = TextPrimary,
                    )
                    Text(
                        text  = cita.pacienteNombre,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Text(
                        text  = "Dr. ${cita.medicoNombre}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Accent,
                        fontWeight = FontWeight.Medium,
                    )
                }

                // Estado dropdown
                ExposedDropdownMenuBox(
                    expanded         = estadoExpanded,
                    onExpandedChange = { estadoExpanded = it },
                ) {
                    CitaEstadoBadge(
                        estado   = cita.estado,
                        modifier = Modifier.menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded         = estadoExpanded,
                        onDismissRequest = { estadoExpanded = false },
                        containerColor   = Surface2,
                    ) {
                        CitaEstado.entries.forEach { e ->
                            DropdownMenuItem(
                                text    = {
                                    Text(
                                        text  = e.label,
                                        color = citaEstadoColor(e),
                                        fontWeight = if (e == cita.estado) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = { onEstado(e); estadoExpanded = false },
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text  = "Fecha: ${formatearFechaCita(cita.fechaHora)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (cita.motivo.isNotBlank()) {
                        Text(
                            text     = cita.motivo,
                            style    = MaterialTheme.typography.bodySmall,
                            color    = TextFaint,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (cita.estado == CitaEstado.PENDIENTE) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick  = onCancelar,
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Error),
                        border   = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(Error.copy(alpha = 0.5f)),
                        ),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        shape    = MaterialTheme.shapes.medium,
                    ) {
                        Text("Cancelar", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick  = onConfirmar,
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = StatusConfirmed,
                            contentColor   = AccentOnDark,
                        ),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        shape          = MaterialTheme.shapes.medium,
                    ) {
                        Text("Confirmar", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
