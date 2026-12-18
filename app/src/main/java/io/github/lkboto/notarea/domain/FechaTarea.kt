package io.github.lkboto.notarea.domain

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Conversión entre lo que elige el usuario (día y hora locales) y lo que se guarda
 * (milisegundos UTC). Se pasa la zona horaria para poder probarlo en los tests.
 */

/** Día + hora opcional (hora local) → milisegundos UTC. Sin hora = las 00:00 de ese día. */
fun aDueAt(fecha: LocalDate, hora: LocalTime?, zona: ZoneId): Long =
    fecha.atTime(hora ?: LocalTime.MIDNIGHT).atZone(zona).toInstant().toEpochMilli()

fun fechaDe(dueAt: Long, zona: ZoneId): LocalDate =
    Instant.ofEpochMilli(dueAt).atZone(zona).toLocalDate()

fun horaDe(dueAt: Long, zona: ZoneId): LocalTime =
    Instant.ofEpochMilli(dueAt).atZone(zona).toLocalTime()
