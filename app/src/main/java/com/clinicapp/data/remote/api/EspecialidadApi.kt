package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface EspecialidadApi {
    @GET("especialidades/")
    suspend fun getEspecialidades(): Response<PaginatedDto<EspecialidadDto>>

    @GET("especialidades/{id}/")
    suspend fun getEspecialidad(@Path("id") id: Int): Response<EspecialidadDto>

    @POST("especialidades/")
    suspend fun createEspecialidad(@Body body: EspecialidadRequestDto): Response<EspecialidadDto>

    @PATCH("especialidades/{id}/")
    suspend fun updateEspecialidad(
        @Path("id") id: Int,
        @Body body: EspecialidadRequestDto,
    ): Response<EspecialidadDto>

    @DELETE("especialidades/{id}/")
    suspend fun deleteEspecialidad(@Path("id") id: Int): Response<Unit>

    @GET("especialidades/stats/")
    suspend fun getStats(): Response<EspecialidadStatsDto>
}
