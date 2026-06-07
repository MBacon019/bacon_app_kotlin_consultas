package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.CitaApi
import com.clinicapp.data.remote.dto.UpdateEstadoRequestDto
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.domain.model.CitaPayload
import com.clinicapp.domain.repository.CitaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CitaRepositoryImpl @Inject constructor(
    private val api: CitaApi,
) : CitaRepository {

    override suspend fun getCitas(page: Int?, estado: String?): Result<Pair<List<Cita>, Int>> =
        runCatching {
            val response = api.getCitas(page = page, estado = estado)
            if (response.isSuccessful) {
                val body = response.body()!!
                Pair(body.results.map { it.toDomain() }, body.count)
            } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun getCita(id: Int): Result<Cita> = runCatching {
        val response = api.getCita(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createCita(payload: CitaPayload): Result<Cita> = runCatching {
        val response = api.agendarCita(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun confirmarCita(id: Int): Result<Cita> = runCatching {
        val response = api.confirmarCita(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun cancelarCita(id: Int): Result<Cita> = runCatching {
        val response = api.cancelarCita(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateEstado(id: Int, estado: CitaEstado): Result<Cita> = runCatching {
        val response = api.updateEstado(id, UpdateEstadoRequestDto(estado.value))
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf("total" to s.totalCitas, "por_estado" to s.porEstado)
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
