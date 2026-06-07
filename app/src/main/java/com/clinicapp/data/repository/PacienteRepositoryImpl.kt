package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.PacienteApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Paciente
import com.clinicapp.domain.model.PacientePayload
import com.clinicapp.domain.repository.PacienteRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PacienteRepositoryImpl @Inject constructor(
    private val api: PacienteApi,
) : PacienteRepository {

    override suspend fun getPacientes(search: String?, page: Int?): Result<Pair<List<Paciente>, Int>> =
        runCatching {
            val response = api.getPacientes(search = search, page = page)
            if (response.isSuccessful) {
                val body = response.body()!!
                Pair(body.results.map { it.toDomain() }, body.count)
            } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun getPaciente(id: Int): Result<Paciente> = runCatching {
        val response = api.getPaciente(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createPaciente(payload: PacientePayload): Result<Paciente> = runCatching {
        val response = api.createPaciente(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updatePaciente(id: Int, payload: PacientePayload): Result<Paciente> =
        runCatching {
            val response = api.updatePaciente(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deletePaciente(id: Int): Result<Unit> = runCatching {
        val response = api.deletePaciente(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun toggleActivo(id: Int): Result<Boolean> = runCatching {
        val response = api.toggleActivo(id)
        if (response.isSuccessful) response.body()!!.isActive
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getProfile(): Result<Paciente> = runCatching {
        val response = api.getProfile()
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf("total" to s.total, "activos" to s.activos, "inactivos" to s.inactivos)
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
