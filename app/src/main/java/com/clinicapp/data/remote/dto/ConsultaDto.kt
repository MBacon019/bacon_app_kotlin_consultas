package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Consulta
import com.clinicapp.domain.model.ConsultaPayload

data class CitaInfoDto(
    val id:                                            Int,
    val paciente:                                      String,
    val medico:                                        String,
    @SerializedName("fecha_hora") val fechaHora:       String,
    val estado:                                        String,
)

data class ConsultaDto(
    val id:                                                     Int,
    val cita:                                                   Int,
    @SerializedName("cita_info")       val citaInfo:            CitaInfoDto?,
    @SerializedName("motivo_consulta") val motivoConsulta:      String,
    val anamnesis:                                              String,
    @SerializedName("examen_fisico")   val examenFisico:        String,
    val diagnostico:                                            String,
    val tratamiento:                                            String,
    val observaciones:                                          String,
    @SerializedName("created_at")      val createdAt:           String,
    @SerializedName("updated_at")      val updatedAt:           String,
)

data class ConsultaRequestDto(
    val cita:                                                    Int,
    @SerializedName("motivo_consulta") val motivoConsulta:      String,
    val diagnostico:                                            String,
    val observaciones:                                          String,
)

data class ConsultaStatsDto(
    @SerializedName("total_consultas") val totalConsultas: Int,
    @SerializedName("total_recetas")   val totalRecetas:   Int,
)

// ── Mappers ───────────────────────────────────────────────────

fun ConsultaDto.toDomain() = Consulta(
    id             = id,
    citaId         = cita,
    citaPaciente   = citaInfo?.paciente ?: "",
    citaMedico     = citaInfo?.medico   ?: "",
    citaFechaHora  = citaInfo?.fechaHora ?: "",
    motivoConsulta = motivoConsulta,
    diagnostico    = diagnostico,
    observaciones  = observaciones,
    createdAt      = createdAt,
    updatedAt      = updatedAt,
)

fun ConsultaPayload.toRequest() = ConsultaRequestDto(
    cita           = citaId,
    motivoConsulta = motivoConsulta,
    diagnostico    = diagnostico,
    observaciones  = observaciones,
)
