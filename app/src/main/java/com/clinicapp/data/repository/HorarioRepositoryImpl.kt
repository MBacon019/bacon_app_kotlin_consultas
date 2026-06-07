package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.HorarioApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Horario
import com.clinicapp.domain.model.HorarioPayload
import com.clinicapp.domain.repository.HorarioRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HorarioRepositoryImpl @Inject constructor(
    private val api: HorarioApi,
) : HorarioRepository {

    override suspend fun getHorarios(medicoId: Int?, diaSemana: String?): Result<List<Horario>> =
        runCatching {
            val response = api.getHorarios(medico = medicoId, diaSemana = diaSemana)
            if (response.isSuccessful) response.body()!!.results.map { it.toDomain() }
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun getHorario(id: Int): Result<Horario> = runCatching {
        val response = api.getHorario(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createHorario(payload: HorarioPayload): Result<Horario> = runCatching {
        val response = api.createHorario(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateHorario(id: Int, payload: HorarioPayload): Result<Horario> =
        runCatching {
            val response = api.updateHorario(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteHorario(id: Int): Result<Unit> = runCatching {
        val response = api.deleteHorario(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
