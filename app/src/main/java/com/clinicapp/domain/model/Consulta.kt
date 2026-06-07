package com.clinicapp.domain.model

data class Consulta(
    val id:             Int,
    val citaId:         Int,
    val citaPaciente:   String,
    val citaMedico:     String,
    val citaFechaHora:  String,
    val motivoConsulta: String,
    val diagnostico:    String,
    val observaciones:  String,
    val createdAt:      String,
    val updatedAt:      String,
)

data class ConsultaPayload(
    val citaId:         Int,
    val motivoConsulta: String,
    val diagnostico:    String,
    val observaciones:  String,
)
