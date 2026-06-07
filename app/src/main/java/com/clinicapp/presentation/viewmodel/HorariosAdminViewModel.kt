package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Horario
import com.clinicapp.domain.model.HorarioPayload
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.repository.HorarioRepository
import com.clinicapp.domain.repository.MedicoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HorariosAdminUiState(
    val horarios:        List<Horario> = emptyList(),
    val isLoading:       Boolean       = false,
    val error:           String?       = null,
    val medicoFilter:    Int?          = null,
    val diaSemanaFilter: Int           = -1,
)

sealed interface HorarioFormState {
    data object Idle                       : HorarioFormState
    data object Saving                     : HorarioFormState
    data class  Success(val msg: String)   : HorarioFormState
    data class  Error(val message: String) : HorarioFormState
}

@HiltViewModel
class HorariosAdminViewModel @Inject constructor(
    private val repository:     HorarioRepository,
    private val medicoRepository: MedicoRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HorariosAdminUiState())
    val state: StateFlow<HorariosAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<HorarioFormState>(HorarioFormState.Idle)
    val formState: StateFlow<HorarioFormState> = _formState.asStateFlow()

    private val _medicos = MutableStateFlow<List<Medico>>(emptyList())
    val medicos: StateFlow<List<Medico>> = _medicos.asStateFlow()

    val filtered: StateFlow<List<Horario>> = _state
        .map { s ->
            s.horarios.filter { h ->
                (s.medicoFilter == null || h.medicoId == s.medicoFilter) &&
                (s.diaSemanaFilter < 0 || h.diaSemana == s.diaSemanaFilter)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        load()
        loadMedicos()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getHorarios()
                .onSuccess { list ->
                    _state.update { it.copy(horarios = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    private fun loadMedicos() {
        viewModelScope.launch {
            medicoRepository.getMedicos()
                .onSuccess { _medicos.value = it }
        }
    }

    fun setMedicoFilter(medicoId: Int?)       = _state.update { it.copy(medicoFilter = medicoId) }
    fun setDiaSemanaFilter(dia: Int)           = _state.update { it.copy(diaSemanaFilter = dia) }

    fun createHorario(payload: HorarioPayload) {
        _formState.value = HorarioFormState.Saving
        viewModelScope.launch {
            repository.createHorario(payload)
                .onSuccess { created ->
                    _state.update { s -> s.copy(horarios = listOf(created) + s.horarios) }
                    _formState.value = HorarioFormState.Success("Horario creado")
                }
                .onFailure { e ->
                    _formState.value = HorarioFormState.Error(e.message ?: "Error al crear")
                }
        }
    }

    fun updateHorario(id: Int, payload: HorarioPayload) {
        _formState.value = HorarioFormState.Saving
        viewModelScope.launch {
            repository.updateHorario(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(horarios = s.horarios.map { if (it.id == id) updated else it })
                    }
                    _formState.value = HorarioFormState.Success("Horario actualizado")
                }
                .onFailure { e ->
                    _formState.value = HorarioFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteHorario(id: Int) {
        viewModelScope.launch {
            repository.deleteHorario(id)
                .onSuccess {
                    _state.update { s -> s.copy(horarios = s.horarios.filter { it.id != id }) }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = HorarioFormState.Idle }
}
