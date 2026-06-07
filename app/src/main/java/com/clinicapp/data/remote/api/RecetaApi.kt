package com.clinicapp.data.remote.api

import com.clinicapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface RecetaApi {
    @GET("recetas/")
    suspend fun getRecetas(
        @Query("consulta") consulta: Int? = null,
        @Query("page")     page:     Int? = null,
    ): Response<PaginatedDto<RecetaDto>>

    @GET("recetas/{id}/")
    suspend fun getReceta(@Path("id") id: Int): Response<RecetaDto>

    @POST("recetas/")
    suspend fun createReceta(@Body body: RecetaRequestDto): Response<RecetaDto>

    @PATCH("recetas/{id}/")
    suspend fun updateReceta(
        @Path("id") id: Int,
        @Body body: RecetaRequestDto,
    ): Response<RecetaDto>

    @DELETE("recetas/{id}/")
    suspend fun deleteReceta(@Path("id") id: Int): Response<Unit>
}
