package com.clinicapp.domain.model

val DIAS_SEMANA_LABELS = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

fun Int.diaSemanaLabel(): String = DIAS_SEMANA_LABELS.getOrElse(this) { "Día $this" }

data class Horario(
    val id:           Int,
    val medicoId:     Int,
    val medicoNombre: String,
    val diaSemana:    Int,
    val horaInicio:   String,
    val horaFin:      String,
    val disponible:   Boolean,
)

data class HorarioPayload(
    val medicoId:   Int,
    val diaSemana:  Int,
    val horaInicio: String,
    val horaFin:    String,
    val disponible: Boolean,
)
