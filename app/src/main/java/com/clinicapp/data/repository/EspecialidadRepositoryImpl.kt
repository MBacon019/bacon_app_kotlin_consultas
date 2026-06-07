package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.EspecialidadApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.EspecialidadPayload
import com.clinicapp.domain.repository.EspecialidadRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EspecialidadRepositoryImpl @Inject constructor(
    private val api: EspecialidadApi,
) : EspecialidadRepository {

    override suspend fun getEspecialidades(): Result<List<Especialidad>> = runCatching {
        val response = api.getEspecialidades()
        if (response.isSuccessful) response.body()!!.results.map { it.toDomain() }
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getEspecialidad(id: Int): Result<Especialidad> = runCatching {
        val response = api.getEspecialidad(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createEspecialidad(payload: EspecialidadPayload): Result<Especialidad> =
        runCatching {
            val response = api.createEspecialidad(payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun updateEspecialidad(id: Int, payload: EspecialidadPayload): Result<Especialidad> =
        runCatching {
            val response = api.updateEspecialidad(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteEspecialidad(id: Int): Result<Unit> = runCatching {
        val response = api.deleteEspecialidad(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf("total" to s.total, "activas" to s.activas, "inactivas" to s.inactivas)
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
