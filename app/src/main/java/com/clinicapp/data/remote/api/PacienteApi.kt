package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface PacienteApi {
    @GET("pacientes/")
    suspend fun getPacientes(
        @Query("search")    search:   String?  = null,
        @Query("is_staff")  isStaff:  Boolean? = null,
        @Query("is_active") isActive: Boolean? = null,
        @Query("page")      page:     Int?     = null,
    ): Response<PaginatedDto<PacienteDto>>

    @GET("pacientes/{id}/")
    suspend fun getPaciente(@Path("id") id: Int): Response<PacienteDto>

    @POST("pacientes/")
    suspend fun createPaciente(@Body body: PacienteRequestDto): Response<PacienteDto>

    @PATCH("pacientes/{id}/")
    suspend fun updatePaciente(
        @Path("id") id: Int,
        @Body body: PacienteRequestDto,
    ): Response<PacienteDto>

    @DELETE("pacientes/{id}/")
    suspend fun deletePaciente(@Path("id") id: Int): Response<Unit>

    @POST("pacientes/{id}/toggle-activo/")
    suspend fun toggleActivo(@Path("id") id: Int): Response<ToggleActivoPacienteDto>

    @GET("pacientes/profile/")
    suspend fun getProfile(): Response<PacienteDto>

    @GET("pacientes/stats/")
    suspend fun getStats(): Response<PacienteStatsDto>
}
