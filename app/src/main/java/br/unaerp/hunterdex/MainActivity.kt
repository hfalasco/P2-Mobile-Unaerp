package br.unaerp.hunterdex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.unaerp.hunterdex.ui.navigation.AppNavigation
import br.unaerp.hunterdex.ui.theme.HunterDexTheme

/** Única Activity do app. Todas as telas são composables navegados pelo Navigation 3. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HunterDexTheme {
                AppNavigation()
            }
        }
    }
}
