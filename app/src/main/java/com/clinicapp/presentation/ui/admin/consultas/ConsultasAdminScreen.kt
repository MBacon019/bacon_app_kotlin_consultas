// presentation/ui/admin/consultas/ConsultasAdminScreen.kt
package com.clinicapp.presentation.ui.admin.consultas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.clinicapp.domain.model.Consulta
import com.clinicapp.domain.model.ConsultaPayload
import com.clinicapp.presentation.components.ErrorScreen
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.utils.formatearFechaCita
import com.clinicapp.presentation.viewmodel.ConsultaFormState
import com.clinicapp.presentation.viewmodel.ConsultasAdminViewModel
import com.clinicapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultasAdminScreen(
    viewModel: ConsultasAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val filtered  by viewModel.filtered.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val listState  = rememberLazyListState()

    var showForm     by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<Consulta?>(null) }
    var deleteTarget by remember { mutableStateOf<Consulta?>(null) }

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
                            "Consultas",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            "${state.total} consulta(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = viewModel::refresh) {
                            Icon(Icons.Default.Refresh, null, tint = TextSecondary)
                        }
                        Button(
                            onClick = { editTarget = null; showForm = true },
                            colors  = ButtonDefaults.buttonColors(
                                containerColor = Accent,
                                contentColor   = AccentOnDark,
                            ),
                            shape          = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nueva", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder   = { Text("Buscar por paciente, médico...", color = TextFaint) },
                    leadingIcon   = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    singleLine    = true,
                    modifier      = Modifier.fillMaxWidth(),
                    shape         = MaterialTheme.shapes.medium,
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        unfocusedBorderColor = Border,
                        cursorColor          = Accent,
                    ),
                )
            }
        }

        when {
            state.isLoading && state.consultas.isEmpty() -> LoadingScreen("Cargando consultas...")
            state.error != null && state.consultas.isEmpty() -> ErrorScreen(state.error!!, onRetry = viewModel::refresh)
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📋", fontSize = 52.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Sin consultas",
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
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
                    items(filtered, key = { it.id }) { consulta ->
                        ConsultaAdminCard(
                            consulta = consulta,
                            onEdit   = { editTarget = consulta; showForm = true },
                            onDelete = { deleteTarget = consulta },
                        )
                    }

                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier         = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = Accent, modifier = Modifier.size(28.dp), strokeWidth = 2.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        ConsultaFormSheet(
            initial          = editTarget,
            formState        = formState,
            citasDisponibles = state.citasDisponibles,
            onSave    = { payload ->
                if (editTarget != null) viewModel.updateConsulta(editTarget!!.id, payload)
                else viewModel.createConsulta(payload)
            },
            onDismiss = {
                showForm   = false
                editTarget = null
                viewModel.resetFormState()
            },
        )
    }

    deleteTarget?.let { c ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title  = { Text("¿Eliminar consulta?", color = TextPrimary) },
            text   = { Text("La consulta #${c.id} de ${c.citaPaciente} se eliminará.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteConsulta(c.id); deleteTarget = null }) {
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

// ── ConsultaAdminCard ─────────────────────────────────────────

@Composable
private fun ConsultaAdminCard(
    consulta: Consulta,
    onEdit:   () -> Unit,
    onDelete: () -> Unit,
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
                        text       = consulta.citaPaciente,
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    Text(
                        text  = "Dr. ${consulta.citaMedico}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Accent,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text  = "Fecha: ${formatearFechaCita(consulta.citaFechaHora)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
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

            if (consulta.motivoConsulta.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text     = "Motivo: ${consulta.motivoConsulta}",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = TextFaint,
                    maxLines = 1,
                )
            }
            if (consulta.diagnostico.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text       = consulta.diagnostico,
                    style      = MaterialTheme.typography.bodySmall,
                    color      = TextSecondary,
                    fontWeight = FontWeight.Medium,
                    maxLines   = 2,
                )
            }
        }
    }
}

// ── ConsultaFormSheet ─────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConsultaFormSheet(
    initial:          Consulta?,
    formState:        ConsultaFormState,
    citasDisponibles: List<Cita>,
    onSave:           (ConsultaPayload) -> Unit,
    onDismiss:        () -> Unit,
) {
    val isEdit = initial != null

    var citaSeleccionada by remember { mutableStateOf<Cita?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var motivoConsulta   by remember { mutableStateOf(initial?.motivoConsulta ?: "") }
    var diagnostico      by remember { mutableStateOf(initial?.diagnostico    ?: "") }
    var observaciones    by remember { mutableStateOf(initial?.observaciones  ?: "") }

    LaunchedEffect(formState) {
        if (formState is ConsultaFormState.Success) onDismiss()
    }

    val isSaving = formState is ConsultaFormState.Saving
    val canSave  = (isEdit || citaSeleccionada != null) && diagnostico.isNotBlank() && !isSaving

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
                text       = if (isEdit) "Editar consulta #${initial?.id}" else "Nueva consulta",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            if (formState is ConsultaFormState.Error) {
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

            if (!isEdit) {
                ExposedDropdownMenuBox(
                    expanded         = dropdownExpanded,
                    onExpandedChange = { if (!isSaving) dropdownExpanded = it },
                ) {
                    OutlinedTextField(
                        value         = citaSeleccionada?.let {
                            "Cita #${it.id} — ${it.pacienteNombre} · ${formatearFechaCita(it.fechaHora)}"
                        } ?: "",
                        onValueChange = {},
                        readOnly      = true,
                        label         = { Text("Cita *") },
                        placeholder   = { Text("Selecciona una cita confirmada", color = TextFaint) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier      = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Accent,
                            focusedLabelColor    = Accent,
                            unfocusedBorderColor = Border,
                            unfocusedLabelColor  = TextSecondary,
                        ),
                    )
                    ExposedDropdownMenu(
                        expanded         = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        containerColor   = Surface,
                    ) {
                        if (citasDisponibles.isEmpty()) {
                            DropdownMenuItem(
                                text    = { Text("No hay citas confirmadas", color = TextSecondary) },
                                onClick = { dropdownExpanded = false },
                            )
                        } else {
                            citasDisponibles.forEach { cita ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                cita.pacienteNombre,
                                                color      = TextPrimary,
                                                fontWeight = FontWeight.Medium,
                                            )
                                            Text(
                                                "Dr. ${cita.medicoNombre} · ${formatearFechaCita(cita.fechaHora)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    },
                                    onClick = {
                                        citaSeleccionada = cita
                                        dropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value         = motivoConsulta,
                onValueChange = { motivoConsulta = it },
                label         = { Text("Motivo de consulta") },
                placeholder   = { Text("Motivo de la consulta", color = TextFaint) },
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

            OutlinedTextField(
                value         = diagnostico,
                onValueChange = { diagnostico = it },
                label         = { Text("Diagnóstico *") },
                placeholder   = { Text("Diagnóstico de la consulta", color = TextFaint) },
                minLines      = 3,
                maxLines      = 6,
                enabled       = !isSaving,
                modifier      = Modifier.fillMaxWidth(),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    focusedLabelColor    = Accent,
                    unfocusedBorderColor = Border,
                    unfocusedLabelColor  = TextSecondary,
                ),
            )

            OutlinedTextField(
                value         = observaciones,
                onValueChange = { observaciones = it },
                label         = { Text("Observaciones") },
                placeholder   = { Text("Observaciones adicionales...", color = TextFaint) },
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
                            ConsultaPayload(
                                citaId         = citaSeleccionada?.id ?: (initial?.citaId ?: 0),
                                motivoConsulta = motivoConsulta.trim(),
                                diagnostico    = diagnostico.trim(),
                                observaciones  = observaciones.trim(),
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
                        else "Registrar consulta",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
