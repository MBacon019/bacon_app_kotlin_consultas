package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ConsultaApi {
    @GET("consultas/")
    suspend fun getConsultas(
        @Query("page") page: Int? = null,
    ): Response<PaginatedDto<ConsultaDto>>

    @GET("consultas/{id}/")
    suspend fun getConsulta(@Path("id") id: Int): Response<ConsultaDto>

    @POST("consultas/")
    suspend fun createConsulta(@Body body: ConsultaRequestDto): Response<ConsultaDto>

    @PATCH("consultas/{id}/")
    suspend fun updateConsulta(
        @Path("id") id: Int,
        @Body body: ConsultaRequestDto,
    ): Response<ConsultaDto>

    @DELETE("consultas/{id}/")
    suspend fun deleteConsulta(@Path("id") id: Int): Response<Unit>

    @POST("consultas/{id}/agregar-receta/")
    suspend fun agregarReceta(
        @Path("id") id: Int,
        @Body body: RecetaRequestDto,
    ): Response<RecetaDto>

    @GET("consultas/{id}/recetas/")
    suspend fun getRecetasDeConsulta(@Path("id") id: Int): Response<List<RecetaDto>>

    @GET("consultas/stats/")
    suspend fun getStats(): Response<ConsultaStatsDto>
}
