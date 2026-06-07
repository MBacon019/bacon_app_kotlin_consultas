package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Medico
import com.clinicapp.domain.model.MedicoPayload

data class EspecialidadEnMedicoDto(
    val id:     Int,
    val nombre: String,
)

data class MedicoDto(
    val id:                                              Int,
    @SerializedName("nombres")    val nombre:            String,
    @SerializedName("apellidos")  val apellido:          String,
    val cedula:                                          String,
    val especialidad:                                    EspecialidadEnMedicoDto?,
    val email:                                           String,
    val telefono:                                        String,
    @SerializedName("is_active")  val activo:            Boolean,
    @SerializedName("created_at") val createdAt:         String,
)

data class MedicoRequestDto(
    @SerializedName("nombres")          val nombre:        String,
    @SerializedName("apellidos")        val apellido:      String,
    val cedula:                                            String,
    @SerializedName("especialidad_id")  val especialidadId: Int,
    val email:                                             String,
    val telefono:                                          String,
    @SerializedName("is_active")        val activo:        Boolean,
)

data class MedicoStatsDto(
    val total:     Int,
    val activos:   Int,
    val inactivos: Int,
)

// ── Mappers ───────────────────────────────────────────────────

fun MedicoDto.toDomain() = Medico(
    id                 = id,
    nombre             = nombre,
    apellido           = apellido,
    cedula             = cedula,
    especialidadId     = especialidad?.id,
    especialidadNombre = especialidad?.nombre,
    email              = email,
    telefono           = telefono,
    activo             = activo,
    createdAt          = createdAt,
)

fun MedicoPayload.toRequest() = MedicoRequestDto(
    nombre         = nombre,
    apellido       = apellido,
    cedula         = cedula,
    especialidadId = especialidadId,
    email          = email,
    telefono       = telefono,
    activo         = activo,
)
