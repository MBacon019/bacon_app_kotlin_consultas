package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface CitaApi {
    @GET("citas/")
    suspend fun getCitas(
        @Query("page")   page:   Int?    = null,
        @Query("estado") estado: String? = null,
    ): Response<PaginatedDto<CitaDto>>

    @GET("citas/{id}/")
    suspend fun getCita(@Path("id") id: Int): Response<CitaDto>

    @POST("citas/agendar/")
    suspend fun agendarCita(@Body body: AgendarCitaRequestDto): Response<CitaDto>

    @POST("citas/{id}/confirmar/")
    suspend fun confirmarCita(@Path("id") id: Int): Response<CitaDto>

    @POST("citas/{id}/cancelar/")
    suspend fun cancelarCita(@Path("id") id: Int): Response<CitaDto>

    @POST("citas/{id}/cambiar-estado/")
    suspend fun updateEstado(
        @Path("id") id: Int,
        @Body body: UpdateEstadoRequestDto,
    ): Response<CitaDto>

    @GET("citas/stats/")
    suspend fun getStats(): Response<CitaStatsDto>
}
