package io.github.lkboto.notarea.ui.tasks

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val espanol: Locale = Locale.forLanguageTag("es-ES")
private val diaMes = DateTimeFormatter.ofPattern("EEE d MMM", espanol)
private val diaMesAnio = DateTimeFormatter.ofPattern("EEE d MMM yyyy", espanol)
private val horaMinutos = DateTimeFormatter.ofPattern("HH:mm", espanol)

/** «jue 24 dic»; si no es de este año, «jue 24 dic 2027». */
fun formatearFecha(fecha: LocalDate, hoy: LocalDate = LocalDate.now()): String =
    (if (fecha.year == hoy.year) diaMes else diaMesAnio).format(fecha)

/** «18:30». */
fun formatearHora(hora: LocalTime): String = horaMinutos.format(hora)

// El selector de fecha de Material 3 trabaja con milisegundos de las 00:00 UTC del día.
fun LocalDate.aMillisSelector(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
fun millisSelectorAFecha(ms: Long): LocalDate = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()
