package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Especialidad
import com.clinicapp.domain.model.EspecialidadPayload

data class EspecialidadDto(
    val id:                                              Int,
    val nombre:                                          String,
    val slug:                                            String,
    val descripcion:                                     String,
    @SerializedName("is_active")   val activa:           Boolean,
    @SerializedName("total_medicos") val totalMedicos:   Int,
    @SerializedName("created_at")    val createdAt:      String,
)

data class EspecialidadRequestDto(
    val nombre:                                      String,
    val slug:                                        String,
    val descripcion:                                 String,
    @SerializedName("is_active") val isActive:      Boolean,
)

data class EspecialidadStatsDto(
    val total:     Int,
    val activas:   Int,
    val inactivas: Int,
)

// ── Mappers ───────────────────────────────────────────────────

fun EspecialidadDto.toDomain() = Especialidad(
    id           = id,
    nombre       = nombre,
    descripcion  = descripcion,
    activa       = activa,
    totalMedicos = totalMedicos,
    createdAt    = createdAt,
)

fun EspecialidadPayload.toRequest() = EspecialidadRequestDto(
    nombre      = nombre,
    slug        = nombre.lowercase().replace(" ", "-").replace(Regex("[^a-z0-9-]"), ""),
    descripcion = descripcion,
    isActive    = activa,
)
