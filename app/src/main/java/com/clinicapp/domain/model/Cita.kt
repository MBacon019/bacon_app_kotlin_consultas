package com.clinicapp.domain.model

enum class CitaEstado(val value: String, val label: String) {
    PENDIENTE("pendiente",   "Pendiente"),
    CONFIRMADA("confirmada", "Confirmada"),
    CANCELADA("cancelada",   "Cancelada"),
    ATENDIDA("atendida",     "Atendida");

    companion object {
        fun fromValue(value: String): CitaEstado =
            entries.firstOrNull { it.value == value } ?: PENDIENTE
    }
}

data class Cita(
    val id:              Int,
    val pacienteId:      Int,
    val pacienteNombre:  String,
    val medicoId:        Int,
    val medicoNombre:    String,
    val fechaHora:       String,
    val estado:          CitaEstado,
    val motivo:          String,
    val tieneConsulta:   Boolean,
    val createdAt:       String,
    val updatedAt:       String,
)

data class CitaPayload(
    val pacienteId: Int,
    val medicoId:   Int,
    val fechaHora:  String,   // formato: "2026-06-10T10:00:00"
    val motivo:     String,
)
