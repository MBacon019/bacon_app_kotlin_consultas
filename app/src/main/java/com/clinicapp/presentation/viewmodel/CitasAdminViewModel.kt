package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.domain.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CitasAdminUiState(
    val citas:         List<Cita> = emptyList(),
    val isLoading:     Boolean    = false,
    val isLoadingMore: Boolean    = false,
    val error:         String?    = null,
    val total:         Int        = 0,
    val hasMore:       Boolean    = false,
    val estadoFilter:  String     = "",
    val page:          Int        = 1,
)

@HiltViewModel
class CitasAdminViewModel @Inject constructor(
    private val repository: CitaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CitasAdminUiState())
    val state: StateFlow<CitasAdminUiState> = _state.asStateFlow()

    init { load() }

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
            repository.getCitas(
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

    fun changeEstado(citaId: Int, newEstado: CitaEstado) {
        val prevEstado = _state.value.citas.find { it.id == citaId }?.estado ?: return
        _state.update { s ->
            s.copy(citas = s.citas.map { c ->
                if (c.id == citaId) c.copy(estado = newEstado) else c
            })
        }
        viewModelScope.launch {
            repository.updateEstado(citaId, newEstado)
                .onFailure {
                    _state.update { s ->
                        s.copy(citas = s.citas.map { c ->
                            if (c.id == citaId) c.copy(estado = prevEstado) else c
                        })
                    }
                }
        }
    }

    fun confirmarCita(id: Int) {
        viewModelScope.launch {
            repository.confirmarCita(id)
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

    fun cancelarCita(id: Int) {
        viewModelScope.launch {
            repository.cancelarCita(id)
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
