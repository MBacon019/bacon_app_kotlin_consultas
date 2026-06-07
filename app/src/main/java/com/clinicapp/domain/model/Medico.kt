package com.clinicapp.domain.model

data class Medico(
    val id:                 Int,
    val nombre:             String,
    val apellido:           String,
    val cedula:             String,
    val especialidadId:     Int?,
    val especialidadNombre: String?,
    val email:              String,
    val telefono:           String,
    val activo:             Boolean,
    val createdAt:          String,
) {
    val nombreCompleto get() = "$nombre $apellido"
}

data class MedicoPayload(
    val nombre:        String,
    val apellido:      String,
    val cedula:        String,
    val especialidadId: Int,
    val email:         String,
    val telefono:      String,
    val activo:        Boolean,
)
