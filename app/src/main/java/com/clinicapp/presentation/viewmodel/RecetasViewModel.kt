package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload
import com.clinicapp.domain.repository.RecetaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecetasUiState(
    val recetas:    List<Receta> = emptyList(),
    val isLoading:  Boolean      = false,
    val error:      String?      = null,
    val consultaId: Int?         = null,
)

sealed interface RecetaFormState {
    data object Idle                       : RecetaFormState
    data object Saving                     : RecetaFormState
    data class  Success(val msg: String)   : RecetaFormState
    data class  Error(val message: String) : RecetaFormState
}

@HiltViewModel
class RecetasViewModel @Inject constructor(
    private val repository: RecetaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RecetasUiState())
    val state: StateFlow<RecetasUiState> = _state.asStateFlow()

    private val _formState = MutableStateFlow<RecetaFormState>(RecetaFormState.Idle)
    val formState: StateFlow<RecetaFormState> = _formState.asStateFlow()

    fun loadForConsulta(consultaId: Int) {
        _state.update { it.copy(consultaId = consultaId, isLoading = true, error = null) }
        viewModelScope.launch {
            repository.getRecetas(consultaId = consultaId)
                .onSuccess { list ->
                    _state.update { it.copy(recetas = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun createReceta(payload: RecetaPayload) {
        _formState.value = RecetaFormState.Saving
        viewModelScope.launch {
            repository.createReceta(payload)
                .onSuccess { created ->
                    _state.update { s -> s.copy(recetas = s.recetas + created) }
                    _formState.value = RecetaFormState.Success("Receta agregada")
                }
                .onFailure { e ->
                    _formState.value = RecetaFormState.Error(e.message ?: "Error al agregar")
                }
        }
    }

    fun updateReceta(id: Int, payload: RecetaPayload) {
        _formState.value = RecetaFormState.Saving
        viewModelScope.launch {
            repository.updateReceta(id, payload)
                .onSuccess { updated ->
                    _state.update { s ->
                        s.copy(recetas = s.recetas.map { if (it.id == id) updated else it })
                    }
                    _formState.value = RecetaFormState.Success("Receta actualizada")
                }
                .onFailure { e ->
                    _formState.value = RecetaFormState.Error(e.message ?: "Error al actualizar")
                }
        }
    }

    fun deleteReceta(id: Int) {
        viewModelScope.launch {
            repository.deleteReceta(id)
                .onSuccess {
                    _state.update { s -> s.copy(recetas = s.recetas.filter { it.id != id }) }
                }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }

    fun resetFormState() { _formState.value = RecetaFormState.Idle }
}
