package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.EspecialidadPayload

interface EspecialidadRepository {
    suspend fun getEspecialidades(): Result<List<Especialidad>>
    suspend fun getEspecialidad(id: Int): Result<Especialidad>
    suspend fun createEspecialidad(payload: EspecialidadPayload): Result<Especialidad>
    suspend fun updateEspecialidad(id: Int, payload: EspecialidadPayload): Result<Especialidad>
    suspend fun deleteEspecialidad(id: Int): Result<Unit>
    suspend fun getStats(): Result<Map<String, Any>>
}
