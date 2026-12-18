package io.github.lkboto.notarea.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.lkboto.notarea.domain.Task

/**
 * Fila de la tabla `tasks`. Debe coincidir con docs/esquema.sql.
 * Está separada de [Task] para que el modelo no dependa de Room.
 */
@Entity(
    tableName = "tasks",
    indices = [Index(value = ["deleted_at", "completed_at"], name = "idx_tasks_deleted_completed")],
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    @ColumnInfo(name = "due_at") val dueAt: Long?,
    @ColumnInfo(name = "due_has_time", defaultValue = "0") val dueHasTime: Boolean,
    @ColumnInfo(name = "reminder", defaultValue = "0") val reminder: Boolean,
    @ColumnInfo(name = "completed_at") val completedAt: Long?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)

fun TaskEntity.toDomain() = Task(
    id = id,
    title = title,
    dueAt = dueAt,
    dueHasTime = dueHasTime,
    reminder = reminder,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)

fun Task.toEntity() = TaskEntity(
    id = id,
    title = title,
    dueAt = dueAt,
    dueHasTime = dueHasTime,
    reminder = reminder,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
)
