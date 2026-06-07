// presentation/ui/admin/horarios/HorariosAdminScreen.kt
package com.clinicapp.presentation.ui.admin.horarios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.clinicapp.domain.model.Horario
import com.clinicapp.domain.model.HorarioPayload
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.diaSemanaLabel
import com.clinicapp.presentation.components.ErrorScreen
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.components.ShopTextField
import com.clinicapp.presentation.viewmodel.HorarioFormState
import com.clinicapp.presentation.viewmodel.HorariosAdminViewModel
import com.clinicapp.theme.*

// Int = código que va al backend, String = etiqueta que ve el usuario
private val DIAS_SEMANA = listOf(
    0 to "Lunes",
    1 to "Martes",
    2 to "Miércoles",
    3 to "Jueves",
    4 to "Viernes",
    5 to "Sábado",
    6 to "Domingo",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorariosAdminScreen(
    viewModel: HorariosAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val filtered  by viewModel.filtered.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val medicos   by viewModel.medicos.collectAsState()

    var showForm     by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<Horario?>(null) }
    var deleteTarget by remember { mutableStateOf<Horario?>(null) }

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
                            "Horarios",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            "${filtered.size} horario(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Button(
                        onClick = { editTarget = null; showForm = true },
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor   = AccentOnDark,
                        ),
                        shape          = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nuevo", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Filtro por médico
                if (medicos.isNotEmpty()) {
                    Text(
                        "Médico:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = state.medicoFilter == null,
                                onClick  = { viewModel.setMedicoFilter(null) },
                                label    = { Text("Todos", style = MaterialTheme.typography.labelSmall) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Accent,
                                    selectedLabelColor     = AccentOnDark,
                                    containerColor         = Surface2,
                                    labelColor             = TextSecondary,
                                ),
                            )
                        }
                        items(medicos) { m ->
                            FilterChip(
                                selected = state.medicoFilter == m.id,
                                onClick  = { viewModel.setMedicoFilter(m.id) },
                                label    = { Text(m.nombreCompleto, style = MaterialTheme.typography.labelSmall) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Accent,
                                    selectedLabelColor     = AccentOnDark,
                                    containerColor         = Surface2,
                                    labelColor             = TextSecondary,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Filtro por día
                Text(
                    "Día:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.diaSemanaFilter < 0,
                            onClick  = { viewModel.setDiaSemanaFilter(-1) },
                            label    = { Text("Todos", style = MaterialTheme.typography.labelSmall) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Accent,
                                selectedLabelColor     = AccentOnDark,
                                containerColor         = Surface2,
                                labelColor             = TextSecondary,
                            ),
                        )
                    }
                    items(DIAS_SEMANA) { (codigo, label) ->
                        FilterChip(
                            selected = state.diaSemanaFilter == codigo,
                            onClick  = { viewModel.setDiaSemanaFilter(codigo) },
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
            state.isLoading -> LoadingScreen("Cargando horarios...")
            state.error != null -> ErrorScreen(state.error!!, onRetry = viewModel::load)
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🗓️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Sin horarios",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier            = Modifier.fillMaxSize(),
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filtered, key = { it.id }) { horario ->
                        HorarioAdminCard(
                            horario  = horario,
                            onToggle = {
                                viewModel.updateHorario(
                                    horario.id,
                                    HorarioPayload(
                                        medicoId   = horario.medicoId,
                                        diaSemana  = horario.diaSemana,
                                        horaInicio = horario.horaInicio,
                                        horaFin    = horario.horaFin,
                                        disponible = !horario.disponible,
                                    )
                                )
                            },
                            onEdit   = { editTarget = horario; showForm = true },
                            onDelete = { deleteTarget = horario },
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        HorarioFormSheet(
            initial   = editTarget,
            formState = formState,
            medicos   = medicos,
            onSave    = { payload ->
                if (editTarget != null) viewModel.updateHorario(editTarget!!.id, payload)
                else viewModel.createHorario(payload)
            },
            onDismiss = {
                showForm   = false
                editTarget = null
                viewModel.resetFormState()
            },
        )
    }

    deleteTarget?.let { h ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title  = { Text("¿Eliminar horario?", color = TextPrimary) },
            text   = { Text("El horario de ${h.medicoNombre} (${h.diaSemana.diaSemanaLabel()}) se eliminará.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteHorario(h.id); deleteTarget = null }) {
                    Text("Eliminar", color = Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = Surface,
            shape          = MaterialTheme.shapes.large,
        )
    }
}

// ── HorarioAdminCard ──────────────────────────────────────────

@Composable
private fun HorarioAdminCard(
    horario:  Horario,
    onToggle: () -> Unit,
    onEdit:   () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape    = MaterialTheme.shapes.large,
        color    = Surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Switch(
                checked         = horario.disponible,
                onCheckedChange = { onToggle() },
                colors          = SwitchDefaults.colors(
                    checkedThumbColor    = AccentOnDark,
                    checkedTrackColor    = Accent,
                    uncheckedTrackColor  = Surface2,
                    uncheckedBorderColor = Border,
                ),
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = horario.medicoNombre,
                    style      = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color      = TextPrimary,
                )
                Text(
                    text       = horario.diaSemana.diaSemanaLabel(),
                    style      = MaterialTheme.typography.bodyMedium,
                    color      = Accent,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text  = "${horario.horaInicio} – ${horario.horaFin}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                if (!horario.disponible) {
                    Surface(
                        color = Error.copy(alpha = 0.12f),
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Text(
                            "No disponible",
                            color      = Error,
                            fontSize   = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Editar", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Eliminar", tint = Error, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// ── HorarioFormSheet ──────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HorarioFormSheet(
    initial:   Horario?,
    formState: HorarioFormState,
    medicos:   List<Medico>,
    onSave:    (HorarioPayload) -> Unit,
    onDismiss: () -> Unit,
) {
    val isEdit = initial != null

    var medicoId       by remember { mutableStateOf(initial?.medicoId) }
    var diaSemana      by remember { mutableStateOf<Int?>(initial?.diaSemana) }
    var horaInicio     by remember { mutableStateOf(initial?.horaInicio   ?: "") }
    var horaFin        by remember { mutableStateOf(initial?.horaFin      ?: "") }
    var disponible     by remember { mutableStateOf(initial?.disponible   ?: true) }
    var medicoExpanded by remember { mutableStateOf(false) }
    var diaExpanded    by remember { mutableStateOf(false) }

    LaunchedEffect(formState) {
        if (formState is HorarioFormState.Success) onDismiss()
    }

    val isSaving = formState is HorarioFormState.Saving
    val canSave  = medicoId != null && diaSemana != null && horaInicio.isNotBlank() && horaFin.isNotBlank() && !isSaving

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor   = Surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text       = if (isEdit) "Editar horario" else "Nuevo horario",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            if (formState is HorarioFormState.Error) {
                Surface(
                    color    = Error.copy(alpha = 0.1f),
                    shape    = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text     = formState.message,
                        color    = Error,
                        style    = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Médico dropdown
            ExposedDropdownMenuBox(
                expanded         = medicoExpanded,
                onExpandedChange = { medicoExpanded = it },
            ) {
                OutlinedTextField(
                    value         = medicos.find { it.id == medicoId }?.nombreCompleto ?: "Seleccionar médico",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Médico *") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = medicoExpanded) },
                    modifier      = Modifier.fillMaxWidth().menuAnchor(),
                    enabled       = !isSaving,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        focusedLabelColor    = Accent,
                        unfocusedBorderColor = Border,
                        unfocusedLabelColor  = TextSecondary,
                    ),
                )
                ExposedDropdownMenu(
                    expanded         = medicoExpanded,
                    onDismissRequest = { medicoExpanded = false },
                    containerColor   = Surface2,
                ) {
                    medicos.forEach { m ->
                        DropdownMenuItem(
                            text    = { Text(m.nombreCompleto, color = TextPrimary) },
                            onClick = { medicoId = m.id; medicoExpanded = false },
                        )
                    }
                }
            }

            // Día semana dropdown
            ExposedDropdownMenuBox(
                expanded         = diaExpanded,
                onExpandedChange = { diaExpanded = it },
            ) {
                OutlinedTextField(
                    value         = DIAS_SEMANA.find { it.first == diaSemana }?.second ?: "Seleccionar día",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Día de la semana *") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = diaExpanded) },
                    modifier      = Modifier.fillMaxWidth().menuAnchor(),
                    enabled       = !isSaving,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        focusedLabelColor    = Accent,
                        unfocusedBorderColor = Border,
                        unfocusedLabelColor  = TextSecondary,
                    ),
                )
                ExposedDropdownMenu(
                    expanded         = diaExpanded,
                    onDismissRequest = { diaExpanded = false },
                    containerColor   = Surface2,
                ) {
                    DIAS_SEMANA.forEach { (codigo, label) ->
                        DropdownMenuItem(
                            text    = { Text(label, color = TextPrimary) },
                            onClick = { diaSemana = codigo; diaExpanded = false },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopTextField(
                    value         = horaInicio,
                    onValueChange = { horaInicio = it },
                    label         = "Hora inicio *",
                    placeholder   = "08:00",
                    enabled       = !isSaving,
                    modifier      = Modifier.weight(1f),
                )
                ShopTextField(
                    value         = horaFin,
                    onValueChange = { horaFin = it },
                    label         = "Hora fin *",
                    placeholder   = "12:00",
                    enabled       = !isSaving,
                    modifier      = Modifier.weight(1f),
                )
            }

            Surface(
                color    = Surface2,
                shape    = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        "Disponible",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    Switch(
                        checked         = disponible,
                        onCheckedChange = { disponible = it },
                        enabled         = !isSaving,
                        colors          = SwitchDefaults.colors(
                            checkedThumbColor    = AccentOnDark,
                            checkedTrackColor    = Accent,
                            uncheckedBorderColor = Border,
                        ),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick  = { if (!isSaving) onDismiss() },
                    enabled  = !isSaving,
                    modifier = Modifier.weight(1f).height(52.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    border   = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Border),
                    ),
                    shape    = MaterialTheme.shapes.medium,
                ) {
                    Text("Cancelar")
                }
                Button(
                    onClick = {
                        onSave(
                            HorarioPayload(
                                medicoId   = medicoId ?: 0,
                                diaSemana  = diaSemana ?: 0,
                                horaInicio = horaInicio.trim(),
                                horaFin    = horaFin.trim(),
                                disponible = disponible,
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
                        CircularProgressIndicator(color = AccentOnDark, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        if (isSaving) "Guardando..."
                        else if (isEdit) "Guardar cambios"
                        else "Crear horario",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
