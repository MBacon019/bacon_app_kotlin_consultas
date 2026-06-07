package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface HorarioApi {
    @GET("horarios/")
    suspend fun getHorarios(
        @Query("medico")      medico:      Int?     = null,
        @Query("dia_semana")  diaSemana:   String?  = null,
        @Query("disponible")  disponible:  Boolean? = null,
        @Query("page")        page:        Int?     = null,
    ): Response<PaginatedDto<HorarioDto>>

    @GET("horarios/{id}/")
    suspend fun getHorario(@Path("id") id: Int): Response<HorarioDto>

    @POST("horarios/")
    suspend fun createHorario(@Body body: HorarioRequestDto): Response<HorarioDto>

    @PATCH("horarios/{id}/")
    suspend fun updateHorario(
        @Path("id") id: Int,
        @Body body: HorarioRequestDto,
    ): Response<HorarioDto>

    @DELETE("horarios/{id}/")
    suspend fun deleteHorario(@Path("id") id: Int): Response<Unit>
}
