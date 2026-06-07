// presentation/ui/client/miscitas/MisCitasScreen.kt
package com.clinicapp.presentation.ui.client.miscitas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.clinicapp.domain.model.CitaPayload
import com.clinicapp.domain.model.Medico
import com.clinicapp.presentation.components.CitaEstadoBadge
import com.clinicapp.presentation.components.ErrorScreen
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.utils.formatearFechaCita
import com.clinicapp.presentation.viewmodel.MisCitasViewModel
import com.clinicapp.theme.*

private val ESTADO_FILTERS = listOf(
    "" to "Todas",
    CitaEstado.PENDIENTE.value  to "Pendientes",
    CitaEstado.CONFIRMADA.value to "Confirmadas",
    CitaEstado.CANCELADA.value  to "Canceladas",
    CitaEstado.ATENDIDA.value   to "Atendidas",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisCitasScreen(
    viewModel: MisCitasViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val listState  = rememberLazyListState()

    var showForm     by remember { mutableStateOf(false) }
    var cancelTarget by remember { mutableStateOf<Cita?>(null) }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total       = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 2 && !state.isLoadingMore && state.hasMore
        }
    }
    LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) viewModel.loadMore() }

    Scaffold(
        containerColor = Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { showForm = true },
                containerColor = Accent,
                contentColor   = AccentOnDark,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva cita")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                                "Mis Citas",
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
                state.error != null && state.citas.isEmpty() ->
                    ErrorScreen(state.error!!, onRetry = viewModel::refresh)
                state.citas.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📅", fontSize = 52.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Sin citas registradas",
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = TextPrimary,
                            )
                            Text(
                                "Toca + para agendar una cita",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        state               = listState,
                        modifier            = Modifier.fillMaxSize(),
                        contentPadding      = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.citas, key = { it.id }) { cita ->
                            MiCitaCard(
                                cita       = cita,
                                onCancelar = { cancelTarget = cita },
                            )
                        }

                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier         = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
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

    if (showForm) {
        AgendarCitaForm(
            pacienteId     = state.pacienteId,
            pacienteNombre = state.pacienteNombre,
            medicos        = state.medicos,
            isSaving       = false,
            onDismiss      = { showForm = false },
            onSave         = { payload ->
                viewModel.crearCita(payload) { result ->
                    result.onSuccess { showForm = false }
                }
            },
        )
    }

    cancelTarget?.let { cita ->
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            title  = { Text("¿Cancelar cita?", color = TextPrimary) },
            text   = {
                Text(
                    "La cita del ${formatearFechaCita(cita.fechaHora)} con ${cita.medicoNombre} se cancelará.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelarCita(cita.id); cancelTarget = null }) {
                    Text("Sí, cancelar", color = Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) {
                    Text("No", color = TextSecondary)
                }
            },
            containerColor = Surface,
            shape          = MaterialTheme.shapes.large,
        )
    }
}

// ── MiCitaCard ────────────────────────────────────────────────

@Composable
private fun MiCitaCard(
    cita:       Cita,
    onCancelar: () -> Unit,
) {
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
                        text       = "Dr. ${cita.medicoNombre}",
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    Text(
                        text  = "Fecha: ${formatearFechaCita(cita.fechaHora)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                CitaEstadoBadge(estado = cita.estado)
            }

            if (cita.motivo.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text     = cita.motivo,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = TextFaint,
                    maxLines = 2,
                )
            }

            if (cita.estado == CitaEstado.PENDIENTE || cita.estado == CitaEstado.CONFIRMADA) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick        = onCancelar,
                    modifier       = Modifier.fillMaxWidth(),
                    colors         = ButtonDefaults.outlinedButtonColors(contentColor = Error),
                    border         = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Error.copy(alpha = 0.5f)),
                    ),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    shape          = MaterialTheme.shapes.medium,
                ) {
                    Text(
                        "Cancelar cita",
                        style      = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// ── AgendarCitaForm ───────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgendarCitaForm(
    pacienteId:     Int?,
    pacienteNombre: String,
    medicos:        List<Medico>,
    isSaving:       Boolean,
    onDismiss:      () -> Unit,
    onSave:         (CitaPayload) -> Unit,
) {
    var medicoSeleccionado by remember { mutableStateOf<Medico?>(null) }
    var dropdownExpanded   by remember { mutableStateOf(false) }
    var motivo             by remember { mutableStateOf("") }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour       by remember { mutableStateOf(8) }
    var selectedMinute     by remember { mutableStateOf(0) }
    var showDatePicker     by remember { mutableStateOf(false) }
    var showTimePicker     by remember { mutableStateOf(false) }

    val fechaHoraTexto: String = remember(selectedDateMillis, selectedHour, selectedMinute) {
        if (selectedDateMillis == null) return@remember ""
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = selectedDateMillis!! }
        val y  = cal.get(java.util.Calendar.YEAR)
        val mo = cal.get(java.util.Calendar.MONTH) + 1
        val d  = cal.get(java.util.Calendar.DAY_OF_MONTH)
        "%04d-%02d-%02dT%02d:%02d:00".format(y, mo, d, selectedHour, selectedMinute)
    }

    val fechaHoraDisplay: String = remember(selectedDateMillis, selectedHour, selectedMinute) {
        if (selectedDateMillis == null) return@remember ""
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = selectedDateMillis!! }
        val y  = cal.get(java.util.Calendar.YEAR)
        val mo = cal.get(java.util.Calendar.MONTH) + 1
        val d  = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val h12  = if (selectedHour % 12 == 0) 12 else selectedHour % 12
        val ampm = if (selectedHour < 12) "AM" else "PM"
        "%02d/%02d/%04d  %02d:%02d %s".format(d, mo, y, h12, selectedMinute, ampm)
    }

    val canSave = pacienteId != null && medicoSeleccionado != null && selectedDateMillis != null && !isSaving

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor   = Surface,
        sheetState       = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Agendar nueva cita",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            // ── Paciente — solo informativo ───────────────────────
            if (pacienteId != null) {
                Surface(
                    color    = Surface2,
                    shape    = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier              = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Person, null, tint = Accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                "Paciente",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Text(
                                pacienteNombre.ifBlank { "Cargando..." },
                                style      = MaterialTheme.typography.bodyMedium,
                                color      = TextPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color    = Surface2,
                    shape    = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier              = Modifier.padding(16.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color       = Accent,
                        )
                        Text(
                            "Identificando paciente...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Dropdown de médicos
            ExposedDropdownMenuBox(
                expanded         = dropdownExpanded,
                onExpandedChange = { if (!isSaving) dropdownExpanded = it },
            ) {
                OutlinedTextField(
                    value         = medicoSeleccionado?.let { "Dr. ${it.nombreCompleto}" } ?: "",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Médico *") },
                    placeholder   = { Text("Selecciona un médico", color = TextFaint) },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier      = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        focusedLabelColor    = Accent,
                        unfocusedBorderColor = Border,
                        unfocusedLabelColor  = TextSecondary,
                    ),
                    enabled = !isSaving,
                )
                ExposedDropdownMenu(
                    expanded         = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    containerColor   = Surface,
                ) {
                    if (medicos.isEmpty()) {
                        DropdownMenuItem(
                            text    = { Text("Sin médicos disponibles", color = TextSecondary) },
                            onClick = { dropdownExpanded = false },
                        )
                    } else {
                        medicos.forEach { medico ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            "Dr. ${medico.nombreCompleto}",
                                            color      = TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        medico.especialidadNombre?.let {
                                            Text(
                                                it,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    medicoSeleccionado = medico
                                    dropdownExpanded   = false
                                },
                            )
                        }
                    }
                }
            }

            // Fecha y hora — abre los pickers al tocar el ícono
            OutlinedTextField(
                value         = fechaHoraDisplay,
                onValueChange = {},
                readOnly      = true,
                label         = { Text("Fecha y hora *") },
                placeholder   = { Text("Selecciona fecha y hora", color = TextFaint) },
                trailingIcon  = {
                    IconButton(onClick = { if (!isSaving) showDatePicker = true }) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "Seleccionar fecha",
                            tint               = Accent,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors   = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    focusedLabelColor    = Accent,
                    unfocusedBorderColor = Border,
                    unfocusedLabelColor  = TextSecondary,
                    disabledTextColor    = TextPrimary,
                    disabledBorderColor  = Border,
                    disabledLabelColor   = TextSecondary,
                ),
                enabled = false,
            )

            // Motivo
            OutlinedTextField(
                value         = motivo,
                onValueChange = { motivo = it },
                label         = { Text("Motivo de consulta") },
                placeholder   = { Text("¿Por qué solicita la cita?", color = TextFaint) },
                minLines      = 2,
                maxLines      = 4,
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth(),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    focusedLabelColor    = Accent,
                    unfocusedBorderColor = Border,
                    unfocusedLabelColor  = TextSecondary,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick  = { if (!isSaving) onDismiss() },
                    enabled  = !isSaving,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    border   = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Border),
                    ),
                    shape    = MaterialTheme.shapes.medium,
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        onSave(
                            CitaPayload(
                                pacienteId = pacienteId!!,
                                medicoId   = medicoSeleccionado!!.id,
                                fechaHora  = fechaHoraTexto,
                                motivo     = motivo.trim(),
                            )
                        )
                    },
                    enabled  = canSave,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor         = Accent,
                        contentColor           = AccentOnDark,
                        disabledContainerColor = Accent.copy(alpha = 0.4f),
                    ),
                    shape    = MaterialTheme.shapes.medium,
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color       = AccentOnDark,
                            modifier    = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        if (isSaving) "Agendando..." else "Agendar cita",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // ── DatePickerDialog ──────────────────────────────────────
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton    = {
                    TextButton(onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis
                        showDatePicker     = false
                        showTimePicker     = true
                    }) { Text("Siguiente", color = Accent) }
                },
                dismissButton    = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancelar", color = TextSecondary)
                    }
                },
                colors = DatePickerDefaults.colors(containerColor = Surface),
            ) {
                DatePicker(
                    state  = datePickerState,
                    colors = DatePickerDefaults.colors(
                        selectedDayContainerColor  = Accent,
                        selectedDayContentColor    = AccentOnDark,
                        todayDateBorderColor       = Accent,
                        selectedYearContainerColor = Accent,
                        selectedYearContentColor   = AccentOnDark,
                    ),
                )
            }
        }

        // ── TimePickerDialog ──────────────────────────────────────
        if (showTimePicker) {
            val timePickerState = rememberTimePickerState(
                initialHour   = selectedHour,
                initialMinute = selectedMinute,
                is24Hour      = false,
            )
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                containerColor   = Surface,
                title            = {
                    Text("Selecciona la hora", fontWeight = FontWeight.Bold, color = TextPrimary)
                },
                text             = {
                    Box(
                        modifier         = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        TimePicker(
                            state  = timePickerState,
                            colors = TimePickerDefaults.colors(
                                clockDialColor                       = Surface2,
                                selectorColor                        = Accent,
                                containerColor                       = Surface,
                                periodSelectorSelectedContainerColor = Accent,
                                periodSelectorSelectedContentColor   = AccentOnDark,
                                timeSelectorSelectedContainerColor   = Accent,
                                timeSelectorSelectedContentColor     = AccentOnDark,
                            ),
                        )
                    }
                },
                confirmButton    = {
                    TextButton(onClick = {
                        selectedHour   = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePicker = false
                    }) { Text("Confirmar", color = Accent) }
                },
                dismissButton    = {
                    TextButton(onClick = { showTimePicker = false }) {
                        Text("Cancelar", color = TextSecondary)
                    }
                },
            )
        }
    }
}
