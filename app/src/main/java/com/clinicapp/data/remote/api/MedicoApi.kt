package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface MedicoApi {
    @GET("medicos/")
    suspend fun getMedicos(
        @Query("search")       search:       String?  = null,
        @Query("especialidad") especialidad: Int?     = null,
        @Query("activo")       activo:       Boolean? = null,
        @Query("page")         page:         Int?     = null,
    ): Response<PaginatedDto<MedicoDto>>

    @GET("medicos/{id}/")
    suspend fun getMedico(@Path("id") id: Int): Response<MedicoDto>

    @POST("medicos/")
    suspend fun createMedico(@Body body: MedicoRequestDto): Response<MedicoDto>

    @PATCH("medicos/{id}/")
    suspend fun updateMedico(
        @Path("id") id: Int,
        @Body body: MedicoRequestDto,
    ): Response<MedicoDto>

    @DELETE("medicos/{id}/")
    suspend fun deleteMedico(@Path("id") id: Int): Response<Unit>

    @GET("medicos/stats/")
    suspend fun getStats(): Response<MedicoStatsDto>
}
