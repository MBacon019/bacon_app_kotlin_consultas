package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Paciente
import com.clinicapp.domain.model.PacientePayload

data class PacienteDto(
    val id:                                              Int,
    @SerializedName("nombres")    val nombres:           String,
    @SerializedName("apellidos")  val apellidos:         String,
    val cedula:                                          String,
    val telefono:                                        String,
    val email:                                           String,
    @SerializedName("is_active")  val isActive:          Boolean,
    @SerializedName("total_citas") val totalCitas:       Int,
)

data class PacienteRequestDto(
    @SerializedName("nombres")    val nombres:           String,
    @SerializedName("apellidos")  val apellidos:         String,
    val cedula:                                          String,
    val telefono:                                        String,
    val email:                                           String,
    @SerializedName("is_active")  val isActive:          Boolean,
)

data class ToggleActivoPacienteDto(
    val message:                              String,
    @SerializedName("is_active") val isActive: Boolean,
)

data class PacienteStatsDto(
    val total:     Int,
    val activos:   Int,
    val inactivos: Int,
)

// ── Mappers ───────────────────────────────────────────────────

fun PacienteDto.toDomain() = Paciente(
    id         = id,
    nombres    = nombres,
    apellidos  = apellidos,
    cedula     = cedula,
    telefono   = telefono,
    email      = email,
    isActive   = isActive,
    totalCitas = totalCitas,
)

fun PacientePayload.toRequest() = PacienteRequestDto(
    nombres   = nombres,
    apellidos = apellidos,
    cedula    = cedula,
    telefono  = telefono,
    email     = email,
    isActive  = isActive,
)
