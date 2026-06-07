package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.MedicoPayload
import com.clinicapp.domain.repository.EspecialidadRepository
import com.clinicapp.domain.repository.MedicoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MedicoFilter(val label: String) {
    ALL("Todos"),
    ACTIVOS("Activos"),
    INACTIVOS("Inactivos"),
}

data class MedicosAdminUiState(
    val medicos:    List<Medico>  = emptyList(),
    val isLoading:  Boolean       = false,
    val error:      String?       = null,
    val search:     String        = "",
    val filter:     MedicoFilter  = MedicoFilter.ALL,
)

sealed interface MedicoFormState {
    data object Idle                       : MedicoFormState
    data object Saving                     : MedicoFormState
    data class  Success(val msg: String)   : MedicoFormState
    data class  Error(val message: String) : MedicoFormState
}

@HiltViewModel
class MedicosAdminViewModel @Inject constructor(
    private val repository:             MedicoRepository,
    private val especialidadRepository: EspecialidadRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MedicosAdminUiState())
    val state: StateFlow<MedicosAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<MedicoFormState>(MedicoFormState.Idle)
    val formState: StateFlow<MedicoFormState> = _formState.asStateFlow()

    private val _especialidades = MutableStateFlow<List<Especialidad>>(emptyList())
    val especialidades: StateFlow<List<Especialidad>> = _especialidades.asStateFlow()

    val filtered: StateFlow<List<Medico>> = _state
        .map { s ->
            s.medicos
                .filter { m ->
                    s.search.isBlank() ||
                    m.nombre.contains(s.search, ignoreCase = true) ||
                    m.apellido.contains(s.search, ignoreCase = true) ||
                    m.especialidadNombre?.contains(s.search, ignoreCase = true) == true
                }
                .filter { m ->
                    when (s.filter) {
                        MedicoFilter.ALL      -> true
                        MedicoFilter.ACTIVOS  -> m.activo
                        MedicoFilter.INACTIVOS -> !m.activo
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        load()
        loadEspecialidades()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getMedicos()
                .onSuccess { list ->
                    _state.update { it.copy(medicos = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    private fun loadEspecialidades() {
        viewModelScope.launch {
            especialidadRepository.getEspecialidades()
                .onSuccess { _especialidades.value = it }
        }
    }

    fun setSearch(query: String)         = _state.update { it.copy(search = query) }
    fun setFilter(filter: MedicoFilter)  = _state.update { it.copy(filter = filter) }

    fun toggleActivo(id: Int, activo: Boolean) {
        _state.update { s ->
            s.copy(medicos = s.medicos.map { if (it.id == id) it.copy(activo = activo) else it })
        }
        viewModelScope.launch {
            val m = _state.value.medicos.first { it.id == id }
            repository.updateMedico(id, MedicoPayload(
                nombre         = m.nombre,
                apellido       = m.apellido,
                cedula         = m.cedula,
                especialidadId = m.especialidadId ?: 0,
                email          = m.email,
                telefono       = m.telefono,
                activo         = activo,
            )).onFailure {
                _state.update { s ->
                    s.copy(medicos = s.medicos.map { m2 ->
                        if (m2.id == id) m2.copy(activo = !activo) else m2
                    })
                }
            }
        }
    }

    fun createMedico(payload: MedicoPayload) {
        _formState.value = MedicoFormState.Saving
        viewModelScope.launch {
            repository.createMedico(payload)
                .onSuccess { created ->
                    _state.update { s -> s.copy(medicos = listOf(created) + s.medicos) }
                    _formState.value = MedicoFormState.Success("Médico creado")
                }
                .onFailure { e ->
                    _formState.value = MedicoFormState.Error(e.message ?: "Error al crear")
                }
        }
    }

    fun updateMedico(id: Int, payload: MedicoPayload) {
        _formState.value = MedicoFormState.Saving
        viewModelScope.launch {
            repository.updateMedico(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(medicos = s.medicos.map { if (it.id == id) updated else it })
                    }
                    _formState.value = MedicoFormState.Success("Médico actualizado")
                }
                .onFailure { e ->
                    _formState.value = MedicoFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteMedico(id: Int) {
        viewModelScope.launch {
            repository.deleteMedico(id)
                .onSuccess {
                    _state.update { s -> s.copy(medicos = s.medicos.filter { it.id != id }) }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = MedicoFormState.Idle }
}
