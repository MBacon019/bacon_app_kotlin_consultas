package com.clinicapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.clinicapp.domain.model.Receta
import com.clinicapp.domain.model.RecetaPayload

data class RecetaDto(
    val id:            Int,
    val consulta:      Int,
    val medicamento:   String,
    val dosis:         String,
    val frecuencia:    String,
    val duracion:      String,
    val instrucciones: String,
)

data class RecetaRequestDto(
    @SerializedName("consulta_id") val consultaId: Int,
    val medicamento:   String,
    val dosis:         String,
    val frecuencia:    String,
    val duracion:      String,
    val instrucciones: String,
)

// ── Mappers ───────────────────────────────────────────────────

fun RecetaDto.toDomain() = Receta(
    id            = id,
    consultaId    = consulta,
    medicamento   = medicamento,
    dosis         = dosis,
    frecuencia    = frecuencia,
    duracion      = duracion,
    instrucciones = instrucciones,
)

fun RecetaPayload.toRequest() = RecetaRequestDto(
    consultaId    = consultaId,
    medicamento   = medicamento,
    dosis         = dosis,
    frecuencia    = frecuencia,
    duracion      = duracion,
    instrucciones = instrucciones,
)
