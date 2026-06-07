package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Horario
import com.clinicapp.domain.model.HorarioPayload

interface HorarioRepository {
    suspend fun getHorarios(medicoId: Int? = null, diaSemana: String? = null): Result<List<Horario>>
    suspend fun getHorario(id: Int): Result<Horario>
    suspend fun createHorario(payload: HorarioPayload): Result<Horario>
    suspend fun updateHorario(id: Int, payload: HorarioPayload): Result<Horario>
    suspend fun deleteHorario(id: Int): Result<Unit>
}
