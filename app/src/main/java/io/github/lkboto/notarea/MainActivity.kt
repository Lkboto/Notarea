package io.github.lkboto.notarea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.lkboto.notarea.ui.MainScreen
import io.github.lkboto.notarea.ui.theme.NotareaTheme

/** Única Activity de la app: todas las pantallas son Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotareaTheme {
                MainScreen()
            }
        }
    }
}
