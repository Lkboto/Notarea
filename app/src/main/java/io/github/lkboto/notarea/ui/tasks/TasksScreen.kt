package io.github.lkboto.notarea.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.lkboto.notarea.R
import io.github.lkboto.notarea.domain.Task
import io.github.lkboto.notarea.domain.fechaDe
import io.github.lkboto.notarea.domain.horaDe
import java.time.ZoneId

/** Lista de tareas: pendientes arriba y completadas abajo. Deslizar a un lado = borrar. */
@Composable
fun TasksScreen(
    estado: TasksUiState,
    onTocar: (Task) -> Unit,
    onCompletar: (Task, Boolean) -> Unit,
    onBorrar: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (estado.cargando) return

    if (estado.pendientes.isEmpty() && estado.completadas.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.tareas_vacio),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.tareas_vacio_ayuda),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val zona = ZoneId.systemDefault()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 88.dp), // que el botón + no tape la última
    ) {
        items(estado.pendientes, key = { it.id }) { tarea ->
            FilaDeslizable(tarea, zona, onTocar, onCompletar, onBorrar, Modifier.animateItem())
        }
        if (estado.completadas.isNotEmpty()) {
            item(key = "cabecera-completadas") {
                Text(
                    stringResource(R.string.tareas_completadas, estado.completadas.size),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.animateItem().padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
                )
            }
            items(estado.completadas, key = { it.id }) { tarea ->
                FilaDeslizable(tarea, zona, onTocar, onCompletar, onBorrar, Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun FilaDeslizable(
    tarea: Task,
    zona: ZoneId,
    onTocar: (Task) -> Unit,
    onCompletar: (Task, Boolean) -> Unit,
    onBorrar: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    val estadoDeslizar = rememberSwipeToDismissBoxState()
    SwipeToDismissBox(
        state = estadoDeslizar,
        modifier = modifier,
        onDismiss = { onBorrar(tarea) },
        backgroundContent = {
            // Solo se pinta mientras se desliza (si no, el rojo asoma por las esquinas redondeadas).
            val direccion = estadoDeslizar.dismissDirection
            if (direccion != SwipeToDismissBoxValue.Settled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 24.dp),
                    contentAlignment = if (direccion == SwipeToDismissBoxValue.StartToEnd) {
                        Alignment.CenterStart
                    } else {
                        Alignment.CenterEnd
                    },
                ) {
                    Icon(
                        painterResource(R.drawable.ic_delete),
                        contentDescription = stringResource(R.string.borrar),
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        },
    ) {
        FilaTarea(tarea, zona, onTocar, onCompletar)
    }
}

@Composable
private fun FilaTarea(
    tarea: Task,
    zona: ZoneId,
    onTocar: (Task) -> Unit,
    onCompletar: (Task, Boolean) -> Unit,
) {
    val hecha = tarea.isCompleted
    ListItem(
        onClick = { onTocar(tarea) },
        leadingContent = {
            Checkbox(checked = hecha, onCheckedChange = { onCompletar(tarea, it) })
        },
        supportingContent = tarea.dueAt?.let { dueAt ->
            {
                val fecha = formatearFecha(fechaDe(dueAt, zona))
                Text(
                    if (tarea.dueHasTime) {
                        stringResource(R.string.fecha_con_hora, fecha, formatearHora(horaDe(dueAt, zona)))
                    } else {
                        fecha
                    },
                )
            }
        },
    ) {
        Text(
            tarea.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textDecoration = if (hecha) TextDecoration.LineThrough else null,
            color = if (hecha) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}
