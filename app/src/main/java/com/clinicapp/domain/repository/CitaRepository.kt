package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.domain.model.CitaPayload

interface CitaRepository {
    suspend fun getCitas(page: Int? = null, estado: String? = null): Result<Pair<List<Cita>, Int>>
    suspend fun getCita(id: Int): Result<Cita>
    suspend fun createCita(payload: CitaPayload): Result<Cita>
    suspend fun confirmarCita(id: Int): Result<Cita>
    suspend fun cancelarCita(id: Int): Result<Cita>
    suspend fun updateEstado(id: Int, estado: CitaEstado): Result<Cita>
    suspend fun getStats(): Result<Map<String, Any>>
}
