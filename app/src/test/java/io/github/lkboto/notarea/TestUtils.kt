package io.github.lkboto.notarea

import io.github.lkboto.notarea.domain.Clock
import io.github.lkboto.notarea.domain.IdGenerator

/** Reloj que solo avanza cuando el test lo pide. */
class RelojFalso(var ahora: Long = 1_000_000L) : Clock {
    override fun now(): Long = ahora
    fun avanzar(ms: Long) { ahora += ms }
}

/** IDs predecibles: "id-1", "id-2"... */
class IdsFalsos : IdGenerator {
    private var n = 0
    override fun newId(): String = "id-${++n}"
}

const val UN_DIA = 24L * 60 * 60 * 1000
