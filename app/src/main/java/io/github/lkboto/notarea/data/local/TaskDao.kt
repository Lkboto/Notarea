package io.github.lkboto.notarea.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Consultas SQL de la tabla `tasks`. Room las comprueba al compilar. */
@Dao
interface TaskDao {

    /** Tareas no borradas. El Flow emite de nuevo cada vez que cambia la tabla. */
    @Query("SELECT * FROM tasks WHERE deleted_at IS NULL")
    fun observarNoBorradas(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun obtener(id: String): TaskEntity?

    @Insert
    suspend fun insertar(tarea: TaskEntity)

    @Update
    suspend fun actualizar(tarea: TaskEntity)

    @Query("UPDATE tasks SET completed_at = :completedAt, updated_at = :ahora WHERE id = :id")
    suspend fun marcarCompletada(id: String, completedAt: Long?, ahora: Long)

    @Query("UPDATE tasks SET deleted_at = :deletedAt, updated_at = :ahora WHERE id = :id")
    suspend fun marcarBorrada(id: String, deletedAt: Long?, ahora: Long)

    /** Borrado físico de lo que lleva borrado desde antes de [limite]. Devuelve cuántas filas. */
    @Query("DELETE FROM tasks WHERE deleted_at IS NOT NULL AND deleted_at < :limite")
    suspend fun purgarBorradasAntesDe(limite: Long): Int
}
