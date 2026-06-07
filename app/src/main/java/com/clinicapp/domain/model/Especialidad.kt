package com.clinicapp.domain.model

data class Especialidad(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val activa: Boolean,
    val totalMedicos: Int,
    val createdAt: String,
)

data class EspecialidadPayload(
    val nombre: String,
    val descripcion: String,
    val activa: Boolean,
)
