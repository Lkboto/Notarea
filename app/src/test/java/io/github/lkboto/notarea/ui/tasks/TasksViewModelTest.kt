package io.github.lkboto.notarea.ui.tasks

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.lkboto.notarea.IdsFalsos
import io.github.lkboto.notarea.RelojFalso
import io.github.lkboto.notarea.UN_DIA
import io.github.lkboto.notarea.data.local.NotareaDatabase
import io.github.lkboto.notarea.data.repository.TaskRepository
import io.github.lkboto.notarea.domain.aDueAt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TasksViewModelTest {
    private val madrid = ZoneId.of("Europe/Madrid")
    private lateinit var db: NotareaDatabase
    private lateinit var reloj: RelojFalso
    private lateinit var repo: TaskRepository

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main: en los tests lo sustituimos.
        // Room también usa ese planificador, así todo ocurre en orden y sin hilos reales.
        // (Room necesita un StandardTestDispatcher; los dos comparten el mismo planificador.)
        val dispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(dispatcher)
        val dispatcherRoom = StandardTestDispatcher(dispatcher.scheduler)
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NotareaDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryCoroutineContext(dispatcherRoom)
            .build()
        reloj = RelojFalso()
        repo = TaskRepository(db.taskDao(), reloj, IdsFalsos())
    }

    @After
    fun cerrar() {
        db.close()
        Dispatchers.resetMain()
    }

    private fun TestScope.crearViewModel(): TasksViewModel {
        val vm = TasksViewModel(repo) { madrid }
        backgroundScope.launch { vm.uiState.collect {} } // alguien "mira" la pantalla
        return vm
    }

    private suspend fun TasksViewModel.esperarLista(condicion: (TasksUiState) -> Boolean) =
        uiState.first { !it.cargando && condicion(it) }

    @Test
    fun guardarNueva_conFechaYHora_apareceEnPendientes() = runTest {
        val vm = crearViewModel()
        val dia = LocalDate.of(2026, 12, 24)
        val hora = LocalTime.of(18, 30)

        vm.nuevaTarea()
        vm.cambiarTitulo("Cena")
        vm.cambiarFecha(dia)
        vm.cambiarHora(hora)
        vm.cambiarRecordatorio(true)
        vm.guardar()

        assertNull(vm.editor.value) // la hoja se cierra
        val tarea = vm.esperarLista { it.pendientes.isNotEmpty() }.pendientes.single()
        assertEquals("Cena", tarea.title)
        assertEquals(aDueAt(dia, hora, madrid), tarea.dueAt)
        assertTrue(tarea.dueHasTime)
        assertTrue(tarea.reminder)
    }

    @Test
    fun guardar_conTituloVacio_noGuardaYDejaLaHojaAbierta() = runTest {
        val vm = crearViewModel()
        vm.nuevaTarea()
        vm.cambiarTitulo("   ")
        vm.guardar()

        assertNotNull(vm.editor.value)
        assertTrue(repo.tareas.first().isEmpty())
    }

    @Test
    fun quitarFecha_quitaHoraYRecordatorio_yQuitarHoraQuitaRecordatorio() = runTest {
        val vm = crearViewModel()
        vm.nuevaTarea()
        vm.cambiarFecha(LocalDate.of(2026, 1, 1))
        vm.cambiarRecordatorio(true)
        assertFalse("sin hora no hay recordatorio", vm.editor.value!!.recordatorio)

        vm.cambiarHora(LocalTime.NOON)
        vm.cambiarRecordatorio(true)
        vm.cambiarHora(null)
        assertFalse(vm.editor.value!!.recordatorio)

        vm.cambiarHora(LocalTime.NOON)
        vm.cambiarRecordatorio(true)
        vm.cambiarFecha(null)
        val e = vm.editor.value!!
        assertNull(e.hora)
        assertFalse(e.recordatorio)
    }

    @Test
    fun editarTarea_cargaSusDatos_yGuardarLosCambia() = runTest {
        val dia = LocalDate.of(2026, 3, 5)
        val id = repo.crear("Médico", aDueAt(dia, LocalTime.of(9, 15), madrid), dueHasTime = true, reminder = false)
        val vm = crearViewModel()
        val tarea = vm.esperarLista { it.pendientes.isNotEmpty() }.pendientes.single()

        vm.editarTarea(tarea)
        val e = vm.editor.value!!
        assertEquals(id, e.id)
        assertEquals(dia, e.fecha)
        assertEquals(LocalTime.of(9, 15), e.hora)

        vm.cambiarTitulo("Dentista")
        vm.cambiarHora(null)
        vm.guardar()

        val editada = vm.esperarLista { it.pendientes.single().title == "Dentista" }.pendientes.single()
        assertFalse(editada.dueHasTime)
        assertEquals(aDueAt(dia, null, madrid), editada.dueAt)
    }

    @Test
    fun completar_laPasaACompletadas() = runTest {
        repo.crear("A", null, false, false)
        val vm = crearViewModel()
        val tarea = vm.esperarLista { it.pendientes.isNotEmpty() }.pendientes.single()

        vm.completar(tarea, true)

        val estado = vm.esperarLista { it.completadas.isNotEmpty() }
        assertTrue(estado.pendientes.isEmpty())
        assertEquals(tarea.id, estado.completadas.single().id)
    }

    @Test
    fun borrar_yDeshacer() = runTest {
        val id = repo.crear("A", null, false, false)
        val vm = crearViewModel()
        vm.esperarLista { it.pendientes.isNotEmpty() }

        vm.borrar(id)
        vm.esperarLista { it.pendientes.isEmpty() }
        assertEquals(id, vm.ultimaBorrada.first { it != null })

        vm.deshacerBorrado()
        assertNull(vm.ultimaBorrada.value)
        assertEquals(id, vm.esperarLista { it.pendientes.isNotEmpty() }.pendientes.single().id)
    }

    @Test
    fun alCrearse_purgaLoBorradoHaceMasDe30Dias() = runTest {
        val id = repo.crear("vieja", null, false, false)
        repo.borrar(id)
        reloj.avanzar(31 * UN_DIA)

        crearViewModel()

        assertNull(repo.obtener(id))
    }
}
