package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Consulta
import com.clinicapp.domain.model.ConsultaPayload
import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload

interface ConsultaRepository {
    suspend fun getConsultas(page: Int? = null): Result<Pair<List<Consulta>, Int>>
    suspend fun getConsulta(id: Int): Result<Consulta>
    suspend fun createConsulta(payload: ConsultaPayload): Result<Consulta>
    suspend fun updateConsulta(id: Int, payload: ConsultaPayload): Result<Consulta>
    suspend fun deleteConsulta(id: Int): Result<Unit>
    suspend fun agregarReceta(consultaId: Int, payload: RecetaPayload): Result<Receta>
    suspend fun getRecetasDeConsulta(consultaId: Int): Result<List<Receta>>
    suspend fun getStats(): Result<Map<String, Any>>
}
