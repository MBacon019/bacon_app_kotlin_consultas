package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.MedicoPayload

interface MedicoRepository {
    suspend fun getMedicos(search: String? = null, especialidad: Int? = null): Result<List<Medico>>
    suspend fun getMedico(id: Int): Result<Medico>
    suspend fun createMedico(payload: MedicoPayload): Result<Medico>
    suspend fun updateMedico(id: Int, payload: MedicoPayload): Result<Medico>
    suspend fun deleteMedico(id: Int): Result<Unit>
    suspend fun getStats(): Result<Map<String, Any>>
}
