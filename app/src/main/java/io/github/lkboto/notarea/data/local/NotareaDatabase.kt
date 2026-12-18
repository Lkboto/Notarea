package io.github.lkboto.notarea.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos SQLite de la app. Si cambia el esquema: subir [version], añadir la
 * migración y actualizar docs/esquema.sql.
 */
@Database(entities = [TaskEntity::class], version = 1, exportSchema = true)
abstract class NotareaDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        fun crear(context: Context): NotareaDatabase =
            Room.databaseBuilder(context, NotareaDatabase::class.java, "notarea.db").build()
    }
}
