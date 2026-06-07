package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.MedicoApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.MedicoPayload
import com.clinicapp.domain.repository.MedicoRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicoRepositoryImpl @Inject constructor(
    private val api: MedicoApi,
) : MedicoRepository {

    override suspend fun getMedicos(search: String?, especialidad: Int?): Result<List<Medico>> =
        runCatching {
            val response = api.getMedicos(search = search, especialidad = especialidad)
            if (response.isSuccessful) response.body()!!.results.map { it.toDomain() }
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun getMedico(id: Int): Result<Medico> = runCatching {
        val response = api.getMedico(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createMedico(payload: MedicoPayload): Result<Medico> = runCatching {
        val response = api.createMedico(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateMedico(id: Int, payload: MedicoPayload): Result<Medico> =
        runCatching {
            val response = api.updateMedico(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteMedico(id: Int): Result<Unit> = runCatching {
        val response = api.deleteMedico(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf("total" to s.total, "activos" to s.activos, "inactivos" to s.inactivos)
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
