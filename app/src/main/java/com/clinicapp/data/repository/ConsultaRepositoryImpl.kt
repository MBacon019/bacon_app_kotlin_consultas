package com.clinicapp.data.repository

import com.clinicapp.data.remote.api.ConsultaApi
import com.clinicapp.data.remote.dto.toDomain
import com.clinicapp.data.remote.dto.toRequest
import com.clinicapp.domain.model.Consulta
import com.clinicapp.domain.model.ConsultaPayload
import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload
import com.clinicapp.domain.repository.ConsultaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsultaRepositoryImpl @Inject constructor(
    private val api: ConsultaApi,
) : ConsultaRepository {

    override suspend fun getConsultas(page: Int?): Result<Pair<List<Consulta>, Int>> = runCatching {
        val response = api.getConsultas(page = page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun getConsulta(id: Int): Result<Consulta> = runCatching {
        val response = api.getConsulta(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createConsulta(payload: ConsultaPayload): Result<Consulta> = runCatching {
        val response = api.createConsulta(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun updateConsulta(id: Int, payload: ConsultaPayload): Result<Consulta> =
        runCatching {
            val response = api.updateConsulta(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun deleteConsulta(id: Int): Result<Unit> = runCatching {
        val response = api.deleteConsulta(id)
        if (!response.isSuccessful) error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }

    override suspend fun agregarReceta(consultaId: Int, payload: RecetaPayload): Result<Receta> =
        runCatching {
            val response = api.agregarReceta(consultaId, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else error("Error ${response.code()}: ${response.errorBody()?.string()}")
        }

    override suspend fun getRecetasDeConsulta(consultaId: Int): Result<List<Receta>> = runCatching {
        val response = api.getRecetasDeConsulta(consultaId)
        if (response.isSuccessful) response.body()!!.map { it.toDomain() }
        else error("Error ${response.code()}")
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val body = response.body()!!
            mapOf(
                "total_consultas" to body.totalConsultas,
                "total_recetas"   to body.totalRecetas,
            )
        } else error("Error ${response.code()}: ${response.errorBody()?.string()}")
    }
}
