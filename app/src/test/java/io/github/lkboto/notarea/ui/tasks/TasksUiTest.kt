package io.github.lkboto.notarea.ui.tasks

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.lkboto.notarea.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Recorre la app de verdad (MainActivity, ViewModel, Room) como lo haría una persona.
 * Sirve para pillar cierres inesperados de la interfaz antes de llegar al móvil.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TasksUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val espera = 5_000L

    @Test
    fun crearTareaConFechaYHora_editarla_borrarla_yDeshacer() {
        compose.onNodeWithText("No hay tareas").assertExists()

        // Crear
        compose.onNodeWithContentDescription("Nueva tarea").performClick()
        compose.onNodeWithText("Título").performTextInput("Comprar pan")
        compose.onNodeWithText("Añadir fecha").performClick()
        compose.onNodeWithText("Aceptar").performClick() // hoy
        compose.onNodeWithText("Añadir hora").performClick()
        compose.onNodeWithText("Aceptar").performClick() // 09:00
        compose.onNodeWithText("09:00").assertExists()
        compose.onNodeWithText("Recordatorio").assertExists()
        compose.onNodeWithText("Guardar").performClick()
        compose.waitUntilAtLeastOneExists(hasText("Comprar pan"), espera)

        // Editar
        compose.onNodeWithText("Comprar pan").performClick()
        compose.onNodeWithText("Editar tarea").assertExists()

        // Borrar desde la hoja y deshacer
        compose.onNodeWithText("Borrar").performClick()
        compose.waitUntilAtLeastOneExists(hasText("Tarea borrada"), espera)
        compose.waitUntilDoesNotExist(hasText("Comprar pan"), espera)
        compose.onNodeWithText("Deshacer").performClick()
        compose.waitUntilAtLeastOneExists(hasText("Comprar pan"), espera)
    }

    @Test
    fun intro_enElTitulo_guardaLaTarea() {
        compose.onNodeWithContentDescription("Nueva tarea").performClick()
        compose.onNodeWithText("Título").performTextInput("Llamar")
        compose.onNodeWithText("Llamar").performTextInput("\n")
        compose.waitUntilDoesNotExist(hasText("Guardar"), espera) // la hoja se ha cerrado
        compose.waitUntilAtLeastOneExists(hasText("Llamar"), espera)
    }
}
