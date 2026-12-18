package io.github.lkboto.notarea

import android.content.Context
import io.github.lkboto.notarea.data.local.NotareaDatabase
import io.github.lkboto.notarea.data.repository.TaskRepository
import io.github.lkboto.notarea.domain.SystemClock
import io.github.lkboto.notarea.domain.UuidGenerator

/**
 * Inyección de dependencias manual: aquí se crean, una sola vez, la base de datos y los
 * repositorios. `by lazy` = no se crean hasta que alguien los usa (arranque más rápido).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database by lazy { NotareaDatabase.crear(appContext) }

    val taskRepository by lazy {
        TaskRepository(database.taskDao(), SystemClock, UuidGenerator)
    }
}
