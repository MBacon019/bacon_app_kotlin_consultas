package com.clinicapp.presentation.utils

fun formatearFechaCita(fechaIso: String): String {
    return try {
        val formato = java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME
        val fecha   = java.time.OffsetDateTime.parse(fechaIso, formato)

        val dia  = fecha.dayOfMonth
        val mes  = when (fecha.monthValue) {
            1  -> "Ene"; 2  -> "Feb"; 3  -> "Mar"; 4  -> "Abr"
            5  -> "May"; 6  -> "Jun"; 7  -> "Jul"; 8  -> "Ago"
            9  -> "Sep"; 10 -> "Oct"; 11 -> "Nov"; 12 -> "Dic"
            else -> ""
        }
        val anio = fecha.year
        val hora = fecha.hour
        val min  = fecha.minute
        val ampm = if (hora < 12) "AM" else "PM"
        val h12  = when {
            hora == 0  -> 12
            hora <= 12 -> hora
            else       -> hora - 12
        }
        "%d %s %d, %02d:%02d %s".format(dia, mes, anio, h12, min, ampm)
    } catch (e: Exception) {
        fechaIso
    }
}
