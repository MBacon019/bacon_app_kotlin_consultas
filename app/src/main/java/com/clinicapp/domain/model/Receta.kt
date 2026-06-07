package com.clinicapp.domain.model

data class Receta(
    val id: Int,
    val consultaId: Int,
    val medicamento: String,
    val dosis: String,
    val frecuencia: String,
    val duracion: String,
    val instrucciones: String,
)

data class RecetaPayload(
    val consultaId: Int,
    val medicamento: String,
    val dosis: String,
    val frecuencia: String,
    val duracion: String,
    val instrucciones: String,
)
