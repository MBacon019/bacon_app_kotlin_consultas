package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.EspecialidadPayload
import com.clinicapp.domain.repository.EspecialidadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EspecialidadesAdminUiState(
    val especialidades: List<Especialidad> = emptyList(),
    val isLoading:      Boolean            = false,
    val error:          String?            = null,
    val search:         String             = "",
)

sealed interface EspecialidadFormState {
    data object Idle                       : EspecialidadFormState
    data object Saving                     : EspecialidadFormState
    data class  Success(val msg: String)   : EspecialidadFormState
    data class  Error(val message: String) : EspecialidadFormState
}

@HiltViewModel
class EspecialidadesAdminViewModel @Inject constructor(
    private val repository: EspecialidadRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EspecialidadesAdminUiState())
    val state: StateFlow<EspecialidadesAdminUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<EspecialidadFormState>(EspecialidadFormState.Idle)
    val formState: StateFlow<EspecialidadFormState> = _formState.asStateFlow()

    val filtered: StateFlow<List<Especialidad>> = _state
        .map { s ->
            if (s.search.isBlank()) s.especialidades
            else s.especialidades.filter {
                it.nombre.contains(s.search, ignoreCase = true) ||
                it.descripcion.contains(s.search, ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getEspecialidades()
                .onSuccess { list ->
                    _state.update { it.copy(especialidades = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }

    fun toggleActiva(id: Int, activa: Boolean) {
        _state.update { s ->
            s.copy(especialidades = s.especialidades.map {
                if (it.id == id) it.copy(activa = activa) else it
            })
        }
        viewModelScope.launch {
            val esp = _state.value.especialidades.first { it.id == id }
            repository.updateEspecialidad(id, EspecialidadPayload(esp.nombre, esp.descripcion, activa))
                .onFailure {
                    _state.update { s ->
                        s.copy(especialidades = s.especialidades.map { e ->
                            if (e.id == id) e.copy(activa = !activa) else e
                        })
                    }
                }
        }
    }

    fun createEspecialidad(payload: EspecialidadPayload) {
        _formState.value = EspecialidadFormState.Saving
        viewModelScope.launch {
            repository.createEspecialidad(payload)
                .onSuccess { created ->
                    _state.update { s ->
                        s.copy(especialidades = listOf(created) + s.especialidades)
                    }
                    _formState.value = EspecialidadFormState.Success("Especialidad creada")
                }
                .onFailure { e ->
                    _formState.value = EspecialidadFormState.Error(e.message ?: "Error al crear")
                }
        }
    }

    fun updateEspecialidad(id: Int, payload: EspecialidadPayload) {
        _formState.value = EspecialidadFormState.Saving
        viewModelScope.launch {
            repository.updateEspecialidad(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(especialidades = s.especialidades.map {
                            if (it.id == id) updated else it
                        })
                    }
                    _formState.value = EspecialidadFormState.Success("Especialidad actualizada")
                }
                .onFailure { e ->
                    _formState.value = EspecialidadFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteEspecialidad(id: Int) {
        viewModelScope.launch {
            repository.deleteEspecialidad(id)
                .onSuccess {
                    _state.update { s ->
                        s.copy(especialidades = s.especialidades.filter { it.id != id })
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = EspecialidadFormState.Idle }
}
