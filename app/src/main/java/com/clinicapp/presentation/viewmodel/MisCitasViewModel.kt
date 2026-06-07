package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.data.local.TokenDataStore
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaPayload
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.repository.CitaRepository
import com.clinicapp.domain.repository.MedicoRepository
import com.clinicapp.domain.repository.PacienteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MisCitasUiState(
    val citas:         List<Cita>   = emptyList(),
    val isLoading:     Boolean      = false,
    val isLoadingMore: Boolean      = false,
    val error:         String?      = null,
    val total:         Int          = 0,
    val hasMore:       Boolean      = false,
    val estadoFilter:  String       = "",
    val page:          Int          = 1,
    val pacienteId:     Int?         = null,
    val pacienteNombre: String       = "",
    val medicos:        List<Medico> = emptyList(),
    val medicosLoading: Boolean      = false,
)

@HiltViewModel
class MisCitasViewModel @Inject constructor(
    private val citaRepository:     CitaRepository,
    private val medicoRepository:   MedicoRepository,
    private val pacienteRepository: PacienteRepository,
    private val tokenDataStore:     TokenDataStore,
) : ViewModel() {

    private val _state = MutableStateFlow(MisCitasUiState())
    val state: StateFlow<MisCitasUiState> = _state.asStateFlow()

    init {
        load()
        loadPacienteId()
        loadMedicos()
    }

    private fun loadPacienteId() {
        viewModelScope.launch {
            tokenDataStore.userSnapshot.collect { snap ->
                if (snap == null || snap.email.isBlank()) return@collect
                // Buscar el Paciente cuyo email coincide con el del usuario logueado
                pacienteRepository.getPacientes(search = snap.email)
                    .onSuccess { (list, _) ->
                        val match = list.firstOrNull {
                            it.email.equals(snap.email, ignoreCase = true)
                        }
                        if (match != null) {
                            _state.update {
                                it.copy(
                                    pacienteId     = match.id,
                                    pacienteNombre = match.nombreCompleto,
                                )
                            }
                        }
                    }
            }
        }
    }

    private fun loadMedicos() {
        _state.update { it.copy(medicosLoading = true) }
        viewModelScope.launch {
            medicoRepository.getMedicos()
                .onSuccess { list ->
                    _state.update { it.copy(
                        medicos        = list.filter { m -> m.activo },
                        medicosLoading = false,
                    )}
                }
                .onFailure { _state.update { it.copy(medicosLoading = false) } }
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
            citaRepository.getCitas(
                page   = page,
                estado = current.estadoFilter.ifBlank { null },
            ).onSuccess { (citas, total) ->
                _state.update { s ->
                    val merged = if (reset) citas else s.citas + citas
                    s.copy(
                        citas         = merged,
                        total         = total,
                        hasMore       = merged.size < total,
                        isLoading     = false,
                        isLoadingMore = false,
                        page          = page + 1,
                        error         = null,
                    )
                }
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, isLoadingMore = false, error = e.message) }
            }
        }
    }

    fun setEstadoFilter(estado: String) {
        _state.update { it.copy(estadoFilter = estado) }
        load(reset = true)
    }

    fun loadMore() = load(reset = false)
    fun refresh()  = load(reset = true)

    fun buscarPacientePorCedula(cedula: String) {
        if (cedula.isBlank()) return
        viewModelScope.launch {
            pacienteRepository.getPacientes(search = cedula.trim())
                .onSuccess { (list, _) ->
                    val match = list.firstOrNull {
                        it.cedula.equals(cedula.trim(), ignoreCase = true)
                    }
                    _state.update {
                        it.copy(
                            pacienteId     = match?.id,
                            pacienteNombre = match?.nombreCompleto ?: "",
                        )
                    }
                }
        }
    }

    fun limpiarPaciente() =
        _state.update { it.copy(pacienteId = null, pacienteNombre = "") }

    fun crearCita(payload: CitaPayload, onResult: (Result<Cita>) -> Unit) {
        viewModelScope.launch {
            val result = citaRepository.createCita(payload)
            result.onSuccess { created ->
                _state.update { s -> s.copy(citas = listOf(created) + s.citas, total = s.total + 1) }
            }
            onResult(result)
        }
    }

    fun cancelarCita(id: Int) {
        viewModelScope.launch {
            citaRepository.cancelarCita(id)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(citas = s.citas.map { if (it.id == id) updated else it })
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }
}
