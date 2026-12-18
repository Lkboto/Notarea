package io.github.lkboto.notarea.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.lkboto.notarea.NotareaApp
import io.github.lkboto.notarea.data.repository.TaskRepository
import io.github.lkboto.notarea.domain.Task
import io.github.lkboto.notarea.domain.aDueAt
import io.github.lkboto.notarea.domain.fechaDe
import io.github.lkboto.notarea.domain.horaDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Lo que muestra la lista de tareas. */
data class TasksUiState(
    val cargando: Boolean = true,
    val pendientes: List<Task> = emptyList(),
    val completadas: List<Task> = emptyList(),
)

/** Lo que se está escribiendo en la hoja de crear/editar. [id] null = tarea nueva. */
data class EditorTarea(
    val id: String? = null,
    val titulo: String = "",
    val fecha: LocalDate? = null,
    val hora: LocalTime? = null,
    val recordatorio: Boolean = false,
) {
    val esNueva: Boolean get() = id == null
    val puedeGuardar: Boolean get() = titulo.isNotBlank()
}

/**
 * Lógica de la pantalla de tareas. La pantalla solo pinta el estado y llama a estas funciones;
 * el ViewModel sobrevive a girar el móvil.
 */
class TasksViewModel(
    private val repo: TaskRepository,
    private val zona: () -> ZoneId = ZoneId::systemDefault,
) : ViewModel() {

    val uiState: StateFlow<TasksUiState> = repo.tareas
        .map { lista ->
            val (completadas, pendientes) = lista.partition { it.isCompleted }
            TasksUiState(cargando = false, pendientes = pendientes, completadas = completadas)
        }
        // Solo escucha la base de datos mientras alguien mira (con 5 s de margen al girar).
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    private val _editor = MutableStateFlow<EditorTarea?>(null)
    /** null = la hoja está cerrada. */
    val editor: StateFlow<EditorTarea?> = _editor.asStateFlow()

    private val _ultimaBorrada = MutableStateFlow<String?>(null)
    /** Id de la última tarea borrada, para ofrecer «Deshacer». */
    val ultimaBorrada: StateFlow<String?> = _ultimaBorrada.asStateFlow()

    init {
        // Al abrir la app: eliminar de verdad lo borrado hace más de 30 días.
        viewModelScope.launch { repo.purgarBorradasAntiguas() }
    }

    // --- Editor ---

    fun nuevaTarea() {
        _editor.value = EditorTarea()
    }

    fun editarTarea(tarea: Task) {
        val dueAt = tarea.dueAt
        _editor.value = EditorTarea(
            id = tarea.id,
            titulo = tarea.title,
            fecha = dueAt?.let { fechaDe(it, zona()) },
            hora = if (dueAt != null && tarea.dueHasTime) horaDe(dueAt, zona()) else null,
            recordatorio = tarea.reminder,
        )
    }

    fun cambiarTitulo(titulo: String) = _editor.update { it?.copy(titulo = titulo) }

    /** Sin fecha no hay hora ni recordatorio. */
    fun cambiarFecha(fecha: LocalDate?) = _editor.update {
        if (fecha == null) it?.copy(fecha = null, hora = null, recordatorio = false) else it?.copy(fecha = fecha)
    }

    /** Sin hora no hay recordatorio. */
    fun cambiarHora(hora: LocalTime?) = _editor.update {
        if (hora == null) it?.copy(hora = null, recordatorio = false) else it?.copy(hora = hora)
    }

    fun cambiarRecordatorio(activo: Boolean) = _editor.update {
        if (it?.hora == null) it else it.copy(recordatorio = activo)
    }

    fun cerrarEditor() {
        _editor.value = null
    }

    fun guardar() {
        val e = _editor.value ?: return
        if (!e.puedeGuardar) return
        _editor.value = null
        val dueAt = e.fecha?.let { aDueAt(it, e.hora, zona()) }
        val conHora = e.hora != null
        viewModelScope.launch {
            if (e.id == null) {
                repo.crear(e.titulo, dueAt, conHora, e.recordatorio)
            } else {
                repo.editar(e.id, e.titulo, dueAt, conHora, e.recordatorio)
            }
        }
    }

    // --- Lista ---

    fun completar(tarea: Task, completada: Boolean) {
        viewModelScope.launch { repo.completar(tarea.id, completada) }
    }

    fun borrar(id: String) {
        if (_editor.value?.id == id) _editor.value = null
        viewModelScope.launch {
            repo.borrar(id)
            _ultimaBorrada.value = id
        }
    }

    fun deshacerBorrado() {
        val id = _ultimaBorrada.value ?: return
        _ultimaBorrada.value = null
        viewModelScope.launch { repo.restaurar(id) }
    }

    /** El aviso de «Deshacer» se cerró sin pulsarlo. */
    fun avisoBorradoCerrado() {
        _ultimaBorrada.value = null
    }

    companion object {
        /** Cómo crear el ViewModel sin Hilt: saca el repositorio del AppContainer. */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NotareaApp
                TasksViewModel(app.container.taskRepository)
            }
        }
    }
}
