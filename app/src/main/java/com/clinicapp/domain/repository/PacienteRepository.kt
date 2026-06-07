package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Paciente
import com.clinicapp.domain.model.PacientePayload

interface PacienteRepository {
    suspend fun getPacientes(search: String? = null, page: Int? = null): Result<Pair<List<Paciente>, Int>>
    suspend fun getPaciente(id: Int): Result<Paciente>
    suspend fun createPaciente(payload: PacientePayload): Result<Paciente>
    suspend fun updatePaciente(id: Int, payload: PacientePayload): Result<Paciente>
    suspend fun deletePaciente(id: Int): Result<Unit>
    suspend fun toggleActivo(id: Int): Result<Boolean>
    suspend fun getProfile(): Result<Paciente>
    suspend fun getStats(): Result<Map<String, Any>>
}
