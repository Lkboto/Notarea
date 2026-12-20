package io.github.lkboto.notarea.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.lkboto.notarea.R
import io.github.lkboto.notarea.ui.tasks.AccionesEditor
import io.github.lkboto.notarea.ui.tasks.TaskEditorSheet
import io.github.lkboto.notarea.ui.tasks.TasksScreen
import io.github.lkboto.notarea.ui.tasks.TasksViewModel

/** Pantalla principal con dos pestañas: Tareas y Notas. */
@Composable
fun MainScreen(tareasVm: TasksViewModel = viewModel(factory = TasksViewModel.Factory)) {
    // rememberSaveable: la pestaña elegida sobrevive a girar el móvil.
    var pestana by rememberSaveable { mutableIntStateOf(PESTANA_TAREAS) }
    val avisos = remember { SnackbarHostState() }

    val estadoTareas by tareasVm.uiState.collectAsStateWithLifecycle()
    val editor by tareasVm.editor.collectAsStateWithLifecycle()
    val ultimaBorrada by tareasVm.ultimaBorrada.collectAsStateWithLifecycle()

    // Tras borrar, aviso con «Deshacer» (Long = unos 10 s, para que dé tiempo).
    val textoBorrada = stringResource(R.string.tarea_borrada)
    val textoDeshacer = stringResource(R.string.deshacer)
    LaunchedEffect(ultimaBorrada) {
        if (ultimaBorrada == null) return@LaunchedEffect
        val resultado = avisos.showSnackbar(textoBorrada, textoDeshacer, duration = SnackbarDuration.Long)
        if (resultado == SnackbarResult.ActionPerformed) tareasVm.deshacerBorrado() else tareasVm.avisoBorradoCerrado()
    }

    Scaffold(
        topBar = {
            PrimaryTabRow(
                selectedTabIndex = pestana,
                modifier = Modifier.statusBarsPadding(),
            ) {
                // La pestaña no elegida va en gris para que se distinga de la elegida.
                val gris = MaterialTheme.colorScheme.onSurfaceVariant
                Tab(
                    selected = pestana == PESTANA_TAREAS,
                    onClick = { pestana = PESTANA_TAREAS },
                    text = { Text(stringResource(R.string.pestana_tareas)) },
                    unselectedContentColor = gris,
                )
                Tab(
                    selected = pestana == PESTANA_NOTAS,
                    onClick = { pestana = PESTANA_NOTAS },
                    text = { Text(stringResource(R.string.pestana_notas)) },
                    unselectedContentColor = gris,
                )
            }
        },
        floatingActionButton = {
            if (pestana == PESTANA_TAREAS) {
                FloatingActionButton(onClick = tareasVm::nuevaTarea) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.tarea_nueva))
                }
            }
        },
        snackbarHost = { SnackbarHost(avisos) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        if (pestana == PESTANA_TAREAS) {
            TasksScreen(
                estado = estadoTareas,
                onTocar = tareasVm::editarTarea,
                onCompletar = tareasVm::completar,
                onBorrar = { tareasVm.borrar(it.id) },
                modifier = modifier,
            )
        } else {
            Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(R.string.notas_vacio),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    editor?.let {
        TaskEditorSheet(
            editor = it,
            acciones = AccionesEditor(
                onTitulo = tareasVm::cambiarTitulo,
                onFecha = tareasVm::cambiarFecha,
                onHora = tareasVm::cambiarHora,
                onRecordatorio = tareasVm::cambiarRecordatorio,
                onGuardar = tareasVm::guardar,
                onBorrar = tareasVm::borrar,
                onCerrar = tareasVm::cerrarEditor,
            ),
        )
    }
}

private const val PESTANA_TAREAS = 0
private const val PESTANA_NOTAS = 1
