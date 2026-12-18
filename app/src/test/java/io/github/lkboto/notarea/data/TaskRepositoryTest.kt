package io.github.lkboto.notarea.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.lkboto.notarea.IdsFalsos
import io.github.lkboto.notarea.RelojFalso
import io.github.lkboto.notarea.UN_DIA
import io.github.lkboto.notarea.data.local.NotareaDatabase
import io.github.lkboto.notarea.data.repository.TaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Prueba el repositorio contra una base de datos Room real, en memoria. */
@RunWith(RobolectricTestRunner::class)
class TaskRepositoryTest {
    private lateinit var db: NotareaDatabase
    private lateinit var reloj: RelojFalso
    private lateinit var repo: TaskRepository

    @Before
    fun preparar() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NotareaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        reloj = RelojFalso()
        repo = TaskRepository(db.taskDao(), reloj, IdsFalsos())
    }

    @After
    fun cerrar() = db.close()

    @Test
    fun crear_guardaTareaPendienteConFechasDeCreacion() = runTest {
        val id = repo.crear("  Comprar pan  ", dueAt = null, dueHasTime = false, reminder = false)

        val tarea = repo.obtener(id)!!
        assertEquals("id-1", id)
        assertEquals("Comprar pan", tarea.title) // quita espacios
        assertNull(tarea.completedAt)
        assertNull(tarea.deletedAt)
        assertEquals(reloj.ahora, tarea.createdAt)
        assertEquals(reloj.ahora, tarea.updatedAt)
    }

    @Test(expected = IllegalArgumentException::class)
    fun crear_conTituloVacio_falla() = runTest {
        repo.crear("   ", dueAt = null, dueHasTime = false, reminder = false)
    }

    @Test
    fun crear_sinFecha_ignoraHoraYRecordatorio() = runTest {
        val id = repo.crear("A", dueAt = null, dueHasTime = true, reminder = true)
        val tarea = repo.obtener(id)!!
        assertFalse(tarea.dueHasTime)
        assertFalse(tarea.reminder)
    }

    @Test
    fun crear_soloDia_noPermiteRecordatorio() = runTest {
        val id = repo.crear("A", dueAt = 5_000L, dueHasTime = false, reminder = true)
        assertFalse(repo.obtener(id)!!.reminder)
    }

    @Test
    fun editar_cambiaDatosYActualizaUpdatedAt() = runTest {
        val id = repo.crear("A", dueAt = null, dueHasTime = false, reminder = false)
        val creada = reloj.ahora
        reloj.avanzar(1000)

        repo.editar(id, "B", dueAt = 9_000L, dueHasTime = true, reminder = true)

        val tarea = repo.obtener(id)!!
        assertEquals("B", tarea.title)
        assertEquals(9_000L, tarea.dueAt)
        assertTrue(tarea.dueHasTime)
        assertTrue(tarea.reminder)
        assertEquals(creada, tarea.createdAt)
        assertEquals(creada + 1000, tarea.updatedAt)
    }

    @Test
    fun completarYDescompletar() = runTest {
        val id = repo.crear("A", dueAt = null, dueHasTime = false, reminder = false)
        reloj.avanzar(500)

        repo.completar(id, true)
        assertEquals(reloj.ahora, repo.obtener(id)!!.completedAt)
        assertEquals(reloj.ahora, repo.obtener(id)!!.updatedAt)

        repo.completar(id, false)
        assertNull(repo.obtener(id)!!.completedAt)
    }

    @Test
    fun borrar_ocultaDeLaLista_yRestaurarLaDevuelve() = runTest {
        val id = repo.crear("A", dueAt = null, dueHasTime = false, reminder = false)

        repo.borrar(id)
        assertTrue(repo.tareas.first().isEmpty())
        assertNotNull(repo.obtener(id)!!.deletedAt) // sigue en la base de datos

        repo.restaurar(id)
        assertEquals(listOf(id), repo.tareas.first().map { it.id })
        assertNull(repo.obtener(id)!!.deletedAt)
    }

    @Test
    fun tareas_salenOrdenadas() = runTest {
        val sinFecha = repo.crear("sin fecha", dueAt = null, dueHasTime = false, reminder = false)
        val tarde = repo.crear("tarde", dueAt = 2_000_000L, dueHasTime = false, reminder = false)
        val pronto = repo.crear("pronto", dueAt = 1_500_000L, dueHasTime = false, reminder = false)
        val hecha = repo.crear("hecha", dueAt = 1_000L, dueHasTime = false, reminder = false)
        repo.completar(hecha, true)

        assertEquals(listOf(pronto, tarde, sinFecha, hecha), repo.tareas.first().map { it.id })
    }

    @Test
    fun purgar_eliminaSoloLasBorradasHaceMasDe30Dias() = runTest {
        val vieja = repo.crear("vieja", dueAt = null, dueHasTime = false, reminder = false)
        repo.borrar(vieja)
        reloj.avanzar(20 * UN_DIA)
        val reciente = repo.crear("reciente", dueAt = null, dueHasTime = false, reminder = false)
        repo.borrar(reciente)
        val viva = repo.crear("viva", dueAt = null, dueHasTime = false, reminder = false)
        reloj.avanzar(11 * UN_DIA) // la vieja lleva 31 días borrada; la reciente, 11

        assertEquals(1, repo.purgarBorradasAntiguas())
        assertNull(repo.obtener(vieja))
        assertNotNull(repo.obtener(reciente))
        assertNotNull(repo.obtener(viva))
    }
}
