package io.github.lkboto.notarea.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Tests de Kotlin puro: no necesitan Android. */
class DomainTest {
    private val madrid = ZoneId.of("Europe/Madrid")

    private fun tarea(id: String, dueAt: Long? = null, completedAt: Long? = null, createdAt: Long = 0) =
        Task(id, id, dueAt, false, false, completedAt, createdAt, createdAt, null)

    @Test
    fun ordenadas_pendientesPorFecha_sinFechaAlFinal_completadasDespues() {
        val lista = listOf(
            tarea("hecha-antigua", completedAt = 10),
            tarea("sin-fecha"),
            tarea("hecha-reciente", completedAt = 20),
            tarea("manana", dueAt = 200),
            tarea("hoy", dueAt = 100),
        )
        assertEquals(
            listOf("hoy", "manana", "sin-fecha", "hecha-reciente", "hecha-antigua"),
            lista.ordenadas().map { it.id },
        )
    }

    @Test
    fun ordenadas_aIgualFecha_laMasAntiguaPrimero() {
        val lista = listOf(tarea("b", createdAt = 2), tarea("a", createdAt = 1))
        assertEquals(listOf("a", "b"), lista.ordenadas().map { it.id })
    }

    @Test
    fun fecha_idaYVuelta_conHora() {
        val dia = LocalDate.of(2026, 12, 24)
        val hora = LocalTime.of(18, 30)
        val ms = aDueAt(dia, hora, madrid)
        assertEquals(dia, fechaDe(ms, madrid))
        assertEquals(hora, horaDe(ms, madrid))
    }

    @Test
    fun fecha_sinHora_esMedianocheLocal() {
        val dia = LocalDate.of(2026, 7, 1) // horario de verano: UTC+2
        val ms = aDueAt(dia, null, madrid)
        assertEquals(LocalTime.MIDNIGHT, horaDe(ms, madrid))
        assertEquals(dia, fechaDe(ms, madrid))
        assertEquals(1_782_856_800_000L, ms) // 2026-06-30T22:00:00Z
    }
}
