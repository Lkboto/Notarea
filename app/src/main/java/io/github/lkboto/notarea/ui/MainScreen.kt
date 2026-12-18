package io.github.lkboto.notarea.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.lkboto.notarea.R
import io.github.lkboto.notarea.ui.theme.NotareaTheme

/**
 * Pantalla principal con dos pestañas: Tareas y Notas.
 * En esta fase solo muestra un texto vacío en cada una.
 */
@Composable
fun MainScreen() {
    // rememberSaveable: la pestaña elegida sobrevive a girar el móvil.
    var pestana by rememberSaveable { mutableIntStateOf(PESTANA_TAREAS) }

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
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val vacio = if (pestana == PESTANA_TAREAS) R.string.tareas_vacio else R.string.notas_vacio
            Text(
                text = stringResource(vacio),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private const val PESTANA_TAREAS = 0
private const val PESTANA_NOTAS = 1

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    NotareaTheme { MainScreen() }
}
