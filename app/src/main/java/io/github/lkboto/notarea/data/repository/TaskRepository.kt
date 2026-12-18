package io.github.lkboto.notarea.data.repository

import io.github.lkboto.notarea.data.local.TaskDao
import io.github.lkboto.notarea.data.local.toDomain
import io.github.lkboto.notarea.data.local.toEntity
import io.github.lkboto.notarea.domain.Clock
import io.github.lkboto.notarea.domain.IdGenerator
import io.github.lkboto.notarea.domain.Task
import io.github.lkboto.notarea.domain.ordenadas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Único punto de acceso a las tareas. Los ViewModels hablan con esta clase, nunca con Room.
 * Todo cambio actualiza `updated_at` (lo leerá la futura sincronización).
 */
class TaskRepository(
    private val dao: TaskDao,
    private val clock: Clock,
    private val ids: IdGenerator,
) {
    /** Tareas no borradas, ya ordenadas para mostrar. */
    val tareas: Flow<List<Task>> = dao.observarNoBorradas().map { filas ->
        filas.map { it.toDomain() }.ordenadas()
    }

    suspend fun obtener(id: String): Task? = dao.obtener(id)?.toDomain()

    /** Crea una tarea pendiente y devuelve su id. */
    suspend fun crear(titulo: String, dueAt: Long?, dueHasTime: Boolean, reminder: Boolean): String {
        val limpio = titulo.trim()
        require(limpio.isNotEmpty()) { "El título no puede estar vacío" }
        val ahora = clock.now()
        val tarea = Task(
            id = ids.newId(),
            title = limpio,
            dueAt = dueAt,
            dueHasTime = dueAt != null && dueHasTime,
            reminder = dueAt != null && dueHasTime && reminder,
            completedAt = null,
            createdAt = ahora,
            updatedAt = ahora,
            deletedAt = null,
        )
        dao.insertar(tarea.toEntity())
        return tarea.id
    }

    /** Cambia título y fecha. No hace nada si la tarea no existe. */
    suspend fun editar(id: String, titulo: String, dueAt: Long?, dueHasTime: Boolean, reminder: Boolean) {
        val limpio = titulo.trim()
        require(limpio.isNotEmpty()) { "El título no puede estar vacío" }
        val actual = dao.obtener(id)?.toDomain() ?: return
        val editada = actual.copy(
            title = limpio,
            dueAt = dueAt,
            dueHasTime = dueAt != null && dueHasTime,
            reminder = dueAt != null && dueHasTime && reminder,
            updatedAt = clock.now(),
        )
        dao.actualizar(editada.toEntity())
    }

    suspend fun completar(id: String, completada: Boolean) {
        val ahora = clock.now()
        dao.marcarCompletada(id, completedAt = if (completada) ahora else null, ahora = ahora)
    }

    /** Borrado lógico: la tarea desaparece de la lista pero se puede [restaurar]. */
    suspend fun borrar(id: String) {
        val ahora = clock.now()
        dao.marcarBorrada(id, deletedAt = ahora, ahora = ahora)
    }

    /** Deshace [borrar]. */
    suspend fun restaurar(id: String) {
        dao.marcarBorrada(id, deletedAt = null, ahora = clock.now())
    }

    /** Elimina de verdad lo que lleva borrado más de 30 días. Devuelve cuántas tareas. */
    suspend fun purgarBorradasAntiguas(): Int =
        dao.purgarBorradasAntesDe(clock.now() - DIAS_PURGA * MS_POR_DIA)

    private companion object {
        const val DIAS_PURGA = 30L
        const val MS_POR_DIA = 24L * 60 * 60 * 1000
    }
}
