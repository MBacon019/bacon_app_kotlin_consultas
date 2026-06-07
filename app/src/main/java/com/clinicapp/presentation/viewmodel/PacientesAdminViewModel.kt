package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Paciente
import com.clinicapp.domain.model.PacientePayload
import com.clinicapp.domain.repository.PacienteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

enum class PacienteRoleFilter(val label: String) {
    ALL("Todos"),
    ACTIVOS("Activos"),
    INACTIVOS("Inactivos"),
}

data class PacientesAdminUiState(
    val pacientes:  List<Paciente>      = emptyList(),
    val isLoading:  Boolean             = false,
    val error:      String?             = null,
    val total:      Int                 = 0,
    val search:     String              = "",
    val roleFilter: PacienteRoleFilter  = PacienteRoleFilter.ALL,
)

sealed interface PacienteFormState {
    data object Idle                       : PacienteFormState
    data object Saving                     : PacienteFormState
    data class  Success(val msg: String)   : PacienteFormState
    data class  Error(val message: String) : PacienteFormState
}

@HiltViewModel
class PacientesAdminViewModel @Inject constructor(
    private val repository: PacienteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PacientesAdminUiState())
    val state: StateFlow<PacientesAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<PacienteFormState>(PacienteFormState.Idle)
    val formState: StateFlow<PacienteFormState> = _formState.asStateFlow()

    val filtered: StateFlow<List<Paciente>> = _state
        .map { s ->
            s.pacientes
                .filter { p ->
                    s.search.isBlank() ||
                    p.nombres.contains(s.search, ignoreCase = true) ||
                    p.apellidos.contains(s.search, ignoreCase = true) ||
                    p.email.contains(s.search, ignoreCase = true) ||
                    p.cedula.contains(s.search, ignoreCase = true)
                }
                .filter { p ->
                    when (s.roleFilter) {
                        PacienteRoleFilter.ALL       -> true
                        PacienteRoleFilter.ACTIVOS   -> p.isActive
                        PacienteRoleFilter.INACTIVOS -> !p.isActive
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var searchJob: Job? = null

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getPacientes()
                .onSuccess { (list, total) ->
                    _state.update { it.copy(pacientes = list, total = total, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(300) }
    }

    fun setRoleFilter(filter: PacienteRoleFilter) = _state.update { it.copy(roleFilter = filter) }

    fun toggleActivo(id: Int) {
        val paciente = _state.value.pacientes.find { it.id == id } ?: return
        val next = !paciente.isActive
        _state.update { s ->
            s.copy(pacientes = s.pacientes.map { p ->
                if (p.id == id) p.copy(isActive = next) else p
            })
        }
        viewModelScope.launch {
            repository.toggleActivo(id)
                .onSuccess { serverActive ->
                    _state.update { s ->
                        s.copy(pacientes = s.pacientes.map { p ->
                            if (p.id == id) p.copy(isActive = serverActive) else p
                        })
                    }
                }
                .onFailure {
                    _state.update { s ->
                        s.copy(pacientes = s.pacientes.map { p ->
                            if (p.id == id) p.copy(isActive = !next) else p
                        })
                    }
                }
        }
    }

    fun createPaciente(payload: PacientePayload) {
        _formState.value = PacienteFormState.Saving
        viewModelScope.launch {
            repository.createPaciente(payload)
                .onSuccess { created ->
                    _state.update { s ->
                        s.copy(pacientes = listOf(created) + s.pacientes, total = s.total + 1)
                    }
                    _formState.value = PacienteFormState.Success("Paciente creado")
                }
                .onFailure { e ->
                    _formState.value = PacienteFormState.Error(e.message ?: "Error al crear")
                }
        }
    }

    fun updatePaciente(id: Int, payload: PacientePayload) {
        _formState.value = PacienteFormState.Saving
        viewModelScope.launch {
            repository.updatePaciente(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(pacientes = s.pacientes.map { if (it.id == id) updated else it })
                    }
                    _formState.value = PacienteFormState.Success("Paciente actualizado")
                }
                .onFailure { e ->
                    _formState.value = PacienteFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deletePaciente(id: Int) {
        viewModelScope.launch {
            repository.deletePaciente(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(pacientes = s.pacientes.filter { it.id != id }, total = s.total - 1)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = PacienteFormState.Idle }
}
