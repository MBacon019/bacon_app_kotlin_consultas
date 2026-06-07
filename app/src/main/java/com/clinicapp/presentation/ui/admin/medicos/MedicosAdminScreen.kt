// presentation/ui/admin/medicos/MedicosAdminScreen.kt
package com.clinicapp.presentation.ui.admin.medicos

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.MedicoPayload
import com.clinicapp.presentation.components.ErrorScreen
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.components.ShopTextField
import com.clinicapp.presentation.viewmodel.MedicoFilter
import com.clinicapp.presentation.viewmodel.MedicoFormState
import com.clinicapp.presentation.viewmodel.MedicosAdminViewModel
import com.clinicapp.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicosAdminScreen(
    viewModel: MedicosAdminViewModel = hiltViewModel(),
) {
    val state         by viewModel.state.collectAsState()
    val filtered      by viewModel.filtered.collectAsState()
    val formState     by viewModel.formState.collectAsState()
    val especialidades by viewModel.especialidades.collectAsState()

    var showForm     by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<Medico?>(null) }
    var deleteTarget by remember { mutableStateOf<Medico?>(null) }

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
                            text       = "Médicos",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            text  = "${filtered.size} médico(s)",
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

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value         = state.search,
                    onValueChange = viewModel::setSearch,
                    placeholder   = { Text("Buscar médico...", color = TextFaint) },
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

                Spacer(Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MedicoFilter.entries) { f ->
                        FilterChip(
                            selected = state.filter == f,
                            onClick  = { viewModel.setFilter(f) },
                            label    = { Text(f.label, style = MaterialTheme.typography.labelSmall) },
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
            state.isLoading && filtered.isEmpty() -> LoadingScreen("Cargando médicos...")
            state.error != null && filtered.isEmpty() -> ErrorScreen(state.error!!, onRetry = viewModel::load)
            filtered.isEmpty() -> {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👨‍⚕️", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Sin médicos",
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
                    items(filtered, key = { it.id }) { medico ->
                        MedicoAdminCard(
                            medico   = medico,
                            onToggle = { viewModel.toggleActivo(medico.id, !medico.activo) },
                            onEdit   = { editTarget = medico; showForm = true },
                            onDelete = { deleteTarget = medico },
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        MedicoFormSheet(
            initial        = editTarget,
            formState      = formState,
            especialidades = especialidades,
            onSave         = { payload ->
                if (editTarget != null) viewModel.updateMedico(editTarget!!.id, payload)
                else viewModel.createMedico(payload)
            },
            onDismiss = {
                showForm   = false
                editTarget = null
                viewModel.resetFormState()
            },
        )
    }

    deleteTarget?.let { m ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title  = { Text("¿Eliminar médico?", color = TextPrimary) },
            text   = { Text("\"${m.nombreCompleto}\" se eliminará permanentemente.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteMedico(m.id); deleteTarget = null }) {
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

// ── MedicoAdminCard ───────────────────────────────────────────

@Composable
private fun MedicoAdminCard(
    medico:   Medico,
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
                checked         = medico.activo,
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
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text       = medico.nombreCompleto,
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    if (!medico.activo) {
                        Surface(
                            color = Error.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                "Inactivo",
                                color      = Error,
                                fontSize   = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (medico.especialidadNombre != null) {
                    Text(
                        text  = medico.especialidadNombre,
                        style = MaterialTheme.typography.bodySmall,
                        color = Accent,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    text  = medico.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextFaint,
                )
                if (medico.telefono.isNotBlank()) {
                    Text(
                        text  = medico.telefono,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextFaint,
                    )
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

// ── MedicoFormSheet ───────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedicoFormSheet(
    initial:        Medico?,
    formState:      MedicoFormState,
    especialidades: List<Especialidad>,
    onSave:         (MedicoPayload) -> Unit,
    onDismiss:      () -> Unit,
) {
    val isEdit = initial != null

    var nombre          by remember { mutableStateOf(initial?.nombre   ?: "") }
    var apellido        by remember { mutableStateOf(initial?.apellido  ?: "") }
    var cedula          by remember { mutableStateOf(initial?.cedula    ?: "") }
    var email           by remember { mutableStateOf(initial?.email     ?: "") }
    var telefono        by remember { mutableStateOf(initial?.telefono  ?: "") }
    var activo          by remember { mutableStateOf(initial?.activo    ?: true) }
    var especialidadId  by remember { mutableStateOf(initial?.especialidadId) }
    var espExpanded     by remember { mutableStateOf(false) }

    LaunchedEffect(formState) {
        if (formState is MedicoFormState.Success) onDismiss()
    }

    val isSaving    = formState is MedicoFormState.Saving
    val emailError  = email.isNotEmpty() && !email.contains("@")
    val canSave     = nombre.length >= 2 && apellido.isNotEmpty() && cedula.isNotBlank() && email.contains("@") && !isSaving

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
                text       = if (isEdit) "Editar: ${initial?.nombreCompleto}" else "Nuevo médico",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )

            if (formState is MedicoFormState.Error) {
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

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopTextField(
                    value         = nombre,
                    onValueChange = { nombre = it },
                    label         = "Nombre *",
                    enabled       = !isSaving,
                    modifier      = Modifier.weight(1f),
                )
                ShopTextField(
                    value         = apellido,
                    onValueChange = { apellido = it },
                    label         = "Apellido *",
                    enabled       = !isSaving,
                    modifier      = Modifier.weight(1f),
                )
            }

            ShopTextField(
                value         = cedula,
                onValueChange = { cedula = it },
                label         = "Cédula *",
                placeholder   = "Número de cédula",
                enabled       = !isSaving,
            )

            ShopTextField(
                value         = email,
                onValueChange = { email = it },
                label         = "Email *",
                keyboardType  = KeyboardType.Email,
                isError       = emailError,
                errorMessage  = "Email inválido",
                enabled       = !isSaving,
            )

            ShopTextField(
                value         = telefono,
                onValueChange = { telefono = it },
                label         = "Teléfono",
                keyboardType  = KeyboardType.Phone,
                enabled       = !isSaving,
            )

            // Especialidad dropdown
            ExposedDropdownMenuBox(
                expanded        = espExpanded,
                onExpandedChange = { espExpanded = it },
            ) {
                OutlinedTextField(
                    value            = especialidades.find { it.id == especialidadId }?.nombre ?: "Sin especialidad",
                    onValueChange    = {},
                    readOnly         = true,
                    label            = { Text("Especialidad") },
                    trailingIcon     = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = espExpanded) },
                    modifier         = Modifier.fillMaxWidth().menuAnchor(),
                    enabled          = !isSaving,
                    colors           = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Accent,
                        focusedLabelColor    = Accent,
                        unfocusedBorderColor = Border,
                        unfocusedLabelColor  = TextSecondary,
                    ),
                )
                ExposedDropdownMenu(
                    expanded        = espExpanded,
                    onDismissRequest = { espExpanded = false },
                    containerColor  = Surface2,
                ) {
                    especialidades.forEach { esp ->
                        DropdownMenuItem(
                            text    = { Text(esp.nombre, color = TextPrimary) },
                            onClick = { especialidadId = esp.id; espExpanded = false },
                        )
                    }
                }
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
                        "Médico activo",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    Switch(
                        checked         = activo,
                        onCheckedChange = { activo = it },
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
                            MedicoPayload(
                                nombre         = nombre.trim(),
                                apellido       = apellido.trim(),
                                cedula         = cedula.trim(),
                                especialidadId = especialidadId ?: 0,
                                email          = email.trim(),
                                telefono       = telefono.trim(),
                                activo         = activo,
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
                        else "Crear médico",
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
