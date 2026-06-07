package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.RecetaApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload
import com.clinicapp.domain.repository.RecetaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecetaRepositoryImpl @Inject constructor(
    private val api: RecetaApi,
) : RecetaRepository {

    override suspend fun getRecetas(consultaId: Int?): Result<List<Receta>> = runCatching {
        val response = api.getRecetas(consulta = consultaId)
        if (response.isSuccessful) response.body()!!.results.map { it.toDomain() }
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getReceta(id: Int): Result<Receta> = runCatching {
        val response = api.getReceta(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createReceta(payload: RecetaPayload): Result<Receta> = runCatching {
        val response = api.createReceta(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateReceta(id: Int, payload: RecetaPayload): Result<Receta> =
        runCatching {
            val response = api.updateReceta(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteReceta(id: Int): Result<Unit> = runCatching {
        val response = api.deleteReceta(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
