package com.clinicapp.domain.repository

import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload

interface RecetaRepository {
    suspend fun getRecetas(consultaId: Int? = null): Result<List<Receta>>
    suspend fun getReceta(id: Int): Result<Receta>
    suspend fun createReceta(payload: RecetaPayload): Result<Receta>
    suspend fun updateReceta(id: Int, payload: RecetaPayload): Result<Receta>
    suspend fun deleteReceta(id: Int): Result<Unit>
}
