package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Cita
import com.clinicapp.domain.model.CitaEstado
import com.clinicapp.domain.model.CitaPayload

data class PacienteSummaryDto(
    val id:                                         Int,
    @SerializedName("nombres")   val nombres:       String,
    @SerializedName("apellidos") val apellidos:     String,
)

data class MedicoSummaryDto(
    val id:                                         Int,
    @SerializedName("nombres")   val nombres:       String,
    @SerializedName("apellidos") val apellidos:     String,
)

data class CitaDto(
    val id:                                                    Int,
    val paciente:                                              PacienteSummaryDto,
    val medico:                                                MedicoSummaryDto,
    @SerializedName("fecha_hora")     val fechaHora:           String,
    val estado:                                                String,
    val motivo:                                                String,
    @SerializedName("tiene_consulta") val tieneConsulta:       Boolean,
    @SerializedName("created_at")     val createdAt:           String,
    @SerializedName("updated_at")     val updatedAt:           String,
)

data class AgendarCitaRequestDto(
    @SerializedName("paciente_id") val pacienteId: Int,
    @SerializedName("medico_id")   val medicoId:   Int,
    @SerializedName("fecha_hora")  val fechaHora:  String,
    val motivo:                                    String,
)

data class UpdateEstadoRequestDto(
    val estado: String,
)

data class CitaStatsDto(
    @SerializedName("total_citas") val totalCitas: Int,
    @SerializedName("por_estado")  val porEstado:  Map<String, Int>,
)

// ── Mappers ───────────────────────────────────────────────────

fun CitaDto.toDomain() = Cita(
    id             = id,
    pacienteId     = paciente.id,
    pacienteNombre = "${paciente.nombres} ${paciente.apellidos}",
    medicoId       = medico.id,
    medicoNombre   = "${medico.nombres} ${medico.apellidos}",
    fechaHora      = fechaHora,
    estado         = CitaEstado.fromValue(estado),
    motivo         = motivo,
    tieneConsulta  = tieneConsulta,
    createdAt      = createdAt,
    updatedAt      = updatedAt,
)

fun CitaPayload.toRequest() = AgendarCitaRequestDto(
    pacienteId = pacienteId,
    medicoId   = medicoId,
    fechaHora  = fechaHora,
    motivo     = motivo,
)
