// presentation/viewmodel/DashboardViewModel.kt
package com.clinicapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinicapp.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardStats(
    val totalEspecialidades:    Int              = 0,
    val especialidadesActivas:  Int              = 0,
    val totalMedicos:           Int              = 0,
    val medicosActivos:         Int              = 0,
    val totalPacientes:         Int              = 0,
    val pacientesActivos:       Int              = 0,
    val totalCitas:             Int              = 0,
    val citasPorEstado:         Map<String, Int> = emptyMap(),
    val citasPendientes:        Int              = 0,
    val citasConfirmadas:       Int              = 0,
    val totalConsultas:         Int              = 0,
)

sealed interface DashboardUiState {
    data object Loading                            : DashboardUiState
    data class  Success(val stats: DashboardStats) : DashboardUiState
    data class  Error(val message: String)         : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val especialidadRepository: EspecialidadRepository,
    private val medicoRepository:       MedicoRepository,
    private val pacienteRepository:     PacienteRepository,
    private val citaRepository:         CitaRepository,
    private val consultaRepository:     ConsultaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    private val _lastUpdated = MutableStateFlow(0L)
    val lastUpdated: StateFlow<Long> = _lastUpdated.asStateFlow()

    init { load() }

    private fun toInt(value: Any?): Int = when (value) {
        is Int    -> value
        is Double -> value.toInt()
        is Long   -> value.toInt()
        is Float  -> value.toInt()
        is String -> value.toIntOrNull() ?: 0
        else      -> 0
    }

    fun load() {
        viewModelScope.launch {
            _state.value = DashboardUiState.Loading
            try {
                val espD = async { especialidadRepository.getStats() }
                val medD = async { medicoRepository.getStats() }
                val pacD = async { pacienteRepository.getStats() }
                val citD = async { citaRepository.getStats() }
                val conD = async { consultaRepository.getStats() }

                val espStats = espD.await().getOrThrow()
                val medStats = medD.await().getOrThrow()
                val pacStats = pacD.await().getOrThrow()
                val citStats = citD.await().getOrThrow()
                val conStats = conD.await().getOrNull()

                @Suppress("UNCHECKED_CAST")
                val porEstado = (citStats["por_estado"] as? Map<String, Int>) ?: emptyMap()

                _state.value = DashboardUiState.Success(
                    DashboardStats(
                        totalEspecialidades   = toInt(espStats["total"]),
                        especialidadesActivas = toInt(espStats["activas"]),
                        totalMedicos          = toInt(medStats["total"]),
                        medicosActivos        = toInt(medStats["activos"]),
                        totalPacientes        = toInt(pacStats["total"]),
                        pacientesActivos      = toInt(pacStats["activos"]),
                        totalCitas            = toInt(citStats["total"]),
                        citasPorEstado        = porEstado,
                        citasPendientes       = toInt(porEstado["pendiente"]),
                        citasConfirmadas      = toInt(porEstado["confirmada"]),
                        totalConsultas        = toInt(conStats?.get("total_consultas")),
                    )
                )
                _lastUpdated.value = System.currentTimeMillis()

            } catch (e: Exception) {
                _state.value = DashboardUiState.Error(e.message ?: "Error al cargar el dashboard")
            }
        }
    }
}
