package com.clinicapp.domain.model

data class Paciente(
    val id:         Int,
    val nombres:    String,
    val apellidos:  String,
    val cedula:     String,
    val telefono:   String,
    val email:      String,
    val isActive:   Boolean,
    val totalCitas: Int,
) {
    val nombreCompleto get() = "$nombres $apellidos"
}

data class PacientePayload(
    val nombres:   String,
    val apellidos: String,
    val cedula:    String,
    val telefono:  String,
    val email:     String,
    val isActive:  Boolean,
)
