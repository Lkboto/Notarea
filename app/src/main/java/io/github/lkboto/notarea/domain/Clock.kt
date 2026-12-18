package io.github.lkboto.notarea.domain

import java.util.UUID

/** Da la hora actual. Es una interfaz para que los tests usen una hora fija. */
fun interface Clock {
    fun now(): Long
}

/** Reloj real: milisegundos UTC desde 1970. */
object SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}

/** Genera identificadores. Es una interfaz para que los tests usen IDs predecibles. */
fun interface IdGenerator {
    fun newId(): String
}

/** IDs reales: UUID aleatorio en texto (nunca autoincremental, pensando en sincronizar). */
object UuidGenerator : IdGenerator {
    override fun newId(): String = UUID.randomUUID().toString()
}
