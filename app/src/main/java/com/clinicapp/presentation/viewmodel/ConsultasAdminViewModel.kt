package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.Consulta
import com.clinicapp.domain.model.ConsultaPayload
import com.clinicapp.domain.repository.CitaRepository
import com.clinicapp.domain.repository.ConsultaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConsultasAdminUiState(
    val consultas:         List<Consulta> = emptyList(),
    val isLoading:         Boolean        = false,
    val isLoadingMore:     Boolean        = false,
    val error:             String?        = null,
    val total:             Int            = 0,
    val hasMore:           Boolean        = false,
    val search:            String         = "",
    val page:              Int            = 1,
    val citasDisponibles:  List<Cita>     = emptyList(),
    val citasLoading:      Boolean        = false,
)

sealed interface ConsultaFormState {
    data object Idle                       : ConsultaFormState
    data object Saving                     : ConsultaFormState
    data class  Success(val msg: String)   : ConsultaFormState
    data class  Error(val message: String) : ConsultaFormState
}

@HiltViewModel
class ConsultasAdminViewModel @Inject constructor(
    private val repository:     ConsultaRepository,
    private val citaRepository: CitaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ConsultasAdminUiState())
    val state: StateFlow<ConsultasAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<ConsultaFormState>(ConsultaFormState.Idle)
    val formState: StateFlow<ConsultaFormState> = _formState.asStateFlow()

    val filtered: StateFlow<List<Consulta>> = _state
        .map { s ->
            if (s.search.isBlank()) s.consultas
            else s.consultas.filter { c ->
                c.citaPaciente.contains(s.search, ignoreCase = true) ||
                c.citaMedico.contains(s.search, ignoreCase = true) ||
                c.diagnostico.contains(s.search, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        load()
        loadCitasDisponibles()
    }

    fun loadCitasDisponibles() {
        _state.update { it.copy(citasLoading = true) }
        viewModelScope.launch {
            citaRepository.getCitas(estado = "confirmada")
                .onSuccess { (citas, _) ->
                    _state.update { it.copy(
                        citasDisponibles = citas,
                        citasLoading     = false,
                    )}
                }
                .onFailure {
                    _state.update { it.copy(citasLoading = false) }
                }
        }
    }

    fun load(reset: Boolean = true) {
        val current = _state.value
        val page    = if (reset) 1 else current.page

        if (reset) {
            _state.update { it.copy(isLoading = true, error = null, page = 1) }
        } else {
            if (current.isLoadingMore || !current.hasMore) return
            _state.update { it.copy(isLoadingMore = true) }
        }

        viewModelScope.launch {
            repository.getConsultas(page = page)
                .onSuccess { (consultas, total) ->
                    _state.update { s ->
                        val merged = if (reset) consultas else s.consultas + consultas
                        s.copy(
                            consultas     = merged,
                            total         = total,
                            hasMore       = merged.size < total,
                            isLoading     = false,
                            isLoadingMore = false,
                            page          = page + 1,
                            error         = null,
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, isLoadingMore = false, error = e.message) }
                }
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }
    fun loadMore() = load(reset = false)
    fun refresh()  = load(reset = true)

    fun createConsulta(payload: ConsultaPayload) {
        _formState.value = ConsultaFormState.Saving
        viewModelScope.launch {
            repository.createConsulta(payload)
                .onSuccess { created ->
                    _state.update { s ->
                        s.copy(consultas = listOf(created) + s.consultas, total = s.total + 1)
                    }
                    _formState.value = ConsultaFormState.Success("Consulta registrada")
                }
                .onFailure { e ->
                    _formState.value = ConsultaFormState.Error(e.message ?: "Error al registrar")
                }
        }
    }

    fun updateConsulta(id: Int, payload: ConsultaPayload) {
        _formState.value = ConsultaFormState.Saving
        viewModelScope.launch {
            repository.updateConsulta(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(consultas = s.consultas.map { if (it.id == id) updated else it })
                    }
                    _formState.value = ConsultaFormState.Success("Consulta actualizada")
                }
                .onFailure { e ->
                    _formState.value = ConsultaFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteConsulta(id: Int) {
        viewModelScope.launch {
            repository.deleteConsulta(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(consultas = s.consultas.filter { it.id != id }, total = s.total - 1)
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = ConsultaFormState.Idle }
}
