package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Horario
import com.clinicapp.domain.model.HorarioPayload

data class MedicoEnHorarioDto(
    val id:                                         Int,
    @SerializedName("nombres")   val nombres:        String,
    @SerializedName("apellidos") val apellidos:      String,
)

data class HorarioDto(
    val id:                                             Int,
    val medico:                                         MedicoEnHorarioDto,
    @SerializedName("dia_semana")   val diaSemana:      Int,
    @SerializedName("hora_inicio")  val horaInicio:     String,
    @SerializedName("hora_fin")     val horaFin:        String,
    @SerializedName("is_active")    val disponible:     Boolean,
)

data class HorarioRequestDto(
    @SerializedName("medico_id")    val medicoId:       Int,
    @SerializedName("dia_semana")   val diaSemana:      Int,
    @SerializedName("hora_inicio")  val horaInicio:     String,
    @SerializedName("hora_fin")     val horaFin:        String,
    @SerializedName("is_active")    val disponible:     Boolean,
)

// ── Mappers ───────────────────────────────────────────────────

fun HorarioDto.toDomain() = Horario(
    id           = id,
    medicoId     = medico.id,
    medicoNombre = "${medico.nombres} ${medico.apellidos}",
    diaSemana    = diaSemana,
    horaInicio   = horaInicio,
    horaFin      = horaFin,
    disponible   = disponible,
)

fun HorarioPayload.toRequest() = HorarioRequestDto(
    medicoId   = medicoId,
    diaSemana  = diaSemana,
    horaInicio = horaInicio,
    horaFin    = horaFin,
    disponible = disponible,
)
