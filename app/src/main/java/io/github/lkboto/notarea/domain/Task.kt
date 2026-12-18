package io.github.lkboto.notarea.domain

/**
 * Una tarea. Kotlin puro: no depende de Android ni de Room.
 * Todas las fechas son milisegundos UTC (ver docs/esquema.sql).
 */
data class Task(
    val id: String,
    val title: String,
    /** Fecha límite; null = sin fecha. Si [dueHasTime] es false, son las 00:00 hora local de ese día. */
    val dueAt: Long?,
    val dueHasTime: Boolean,
    /** Avisar en [dueAt]. Solo tiene sentido con hora; se programa a partir de la fase 5. */
    val reminder: Boolean,
    /** null = pendiente. */
    val completedAt: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    /** null = no borrada (borrado lógico). */
    val deletedAt: Long?,
) {
    val isCompleted: Boolean get() = completedAt != null
}

/**
 * Orden de la lista: primero las pendientes por fecha (las que no tienen fecha, al final);
 * después las completadas, la más reciente primero. A igualdad, la más antigua primero.
 */
fun List<Task>.ordenadas(): List<Task> {
    val (completadas, pendientes) = partition { it.isCompleted }
    return pendientes.sortedWith(
        compareBy<Task, Long?>(nullsLast()) { it.dueAt }.thenBy { it.createdAt },
    ) + completadas.sortedByDescending { it.completedAt }
}
