package io.github.lkboto.notarea.ui.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.lkboto.notarea.R
import java.time.LocalDate
import java.time.LocalTime

/** Acciones de la hoja; las implementa el ViewModel. */
class AccionesEditor(
    val onTitulo: (String) -> Unit,
    val onFecha: (LocalDate?) -> Unit,
    val onHora: (LocalTime?) -> Unit,
    val onRecordatorio: (Boolean) -> Unit,
    val onGuardar: () -> Unit,
    val onBorrar: (String) -> Unit,
    val onCerrar: () -> Unit,
)

/** Hoja inferior para crear o editar una tarea. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(editor: EditorTarea, acciones: AccionesEditor) {
    // Hoja siempre abierta del todo: solo se permiten «oculta» y «expandida» (nada «a medias»).
    val estadoHoja = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    var pidiendoFecha by rememberSaveable { mutableStateOf(false) }
    var pidiendoHora by rememberSaveable { mutableStateOf(false) }
    // El texto se guarda aquí (estado de Compose) para que el cursor no salte al escribir.
    var titulo by rememberSaveable(editor.id) { mutableStateOf(editor.titulo) }
    val foco = remember { FocusRequester() }

    ModalBottomSheet(onDismissRequest = acciones.onCerrar, sheetState = estadoHoja) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(if (editor.esNueva) R.string.tarea_nueva else R.string.tarea_editar),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = { nuevo ->
                    // Intro (teclado físico) al final = guardar; saltos de línea pegados = espacios.
                    val pulsoIntro = nuevo.length == titulo.length + 1 && nuevo.endsWith('\n')
                    titulo = nuevo.trimEnd('\n').replace('\n', ' ')
                    acciones.onTitulo(titulo)
                    if (pulsoIntro) acciones.onGuardar()
                },
                label = { Text(stringResource(R.string.tarea_titulo)) },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { acciones.onGuardar() }),
                modifier = Modifier.fillMaxWidth().focusRequester(foco),
            )

            // Fecha
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { pidiendoFecha = true }) {
                    Text(editor.fecha?.let { formatearFecha(it) } ?: stringResource(R.string.tarea_anadir_fecha))
                }
                if (editor.fecha != null) {
                    TextButton(onClick = { acciones.onFecha(null) }) { Text(stringResource(R.string.quitar)) }
                }
            }

            // Hora: solo si hay fecha
            if (editor.fecha != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { pidiendoHora = true }) {
                        Text(editor.hora?.let { formatearHora(it) } ?: stringResource(R.string.tarea_anadir_hora))
                    }
                    if (editor.hora != null) {
                        TextButton(onClick = { acciones.onHora(null) }) { Text(stringResource(R.string.quitar)) }
                    }
                }
            }

            // Recordatorio: solo si hay hora
            if (editor.hora != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.tarea_recordatorio), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.tarea_recordatorio_ayuda),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = editor.recordatorio, onCheckedChange = acciones.onRecordatorio)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                val id = editor.id
                if (id != null) {
                    TextButton(
                        onClick = { acciones.onBorrar(id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.borrar)) }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = acciones.onGuardar, enabled = editor.puedeGuardar) {
                    Text(stringResource(R.string.guardar))
                }
            }
        }
    }

    // Al crear una tarea, el teclado sale directamente.
    LaunchedEffect(editor.id) { if (editor.esNueva) foco.requestFocus() }

    if (pidiendoFecha) {
        SelectorFecha(
            inicial = editor.fecha,
            onElegir = { acciones.onFecha(it); pidiendoFecha = false },
            onCancelar = { pidiendoFecha = false },
        )
    }
    if (pidiendoHora) {
        SelectorHora(
            inicial = editor.hora,
            onElegir = { acciones.onHora(it); pidiendoHora = false },
            onCancelar = { pidiendoHora = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFecha(inicial: LocalDate?, onElegir: (LocalDate) -> Unit, onCancelar: () -> Unit) {
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = (inicial ?: LocalDate.now()).aMillisSelector(),
    )
    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(onClick = { estado.selectedDateMillis?.let { onElegir(millisSelectorAFecha(it)) } }) {
                Text(stringResource(R.string.aceptar))
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.cancelar)) } },
    ) {
        DatePicker(state = estado)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorHora(inicial: LocalTime?, onElegir: (LocalTime) -> Unit, onCancelar: () -> Unit) {
    val hora = inicial ?: LocalTime.of(9, 0)
    val estado = rememberTimePickerState(initialHour = hora.hour, initialMinute = hora.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(onClick = { onElegir(LocalTime.of(estado.hour, estado.minute)) }) {
                Text(stringResource(R.string.aceptar))
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.cancelar)) } },
        text = { TimePicker(state = estado) },
    )
}
