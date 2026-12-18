package io.github.lkboto.notarea

import android.app.Application

/** Se crea antes que cualquier pantalla; guarda el contenedor de dependencias. */
class NotareaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
