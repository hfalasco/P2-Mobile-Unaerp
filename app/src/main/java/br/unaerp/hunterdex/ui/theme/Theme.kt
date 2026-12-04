package br.unaerp.hunterdex.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import br.unaerp.hunterdex.data.model.NenType

// Paleta inspirada no verde da roupa do Gon.
private val HunterGreen = Color(0xFF2E7D32)
private val HunterGreenLight = Color(0xFF81C784)
private val LeafAccent = Color(0xFFF9A825)

/** Amarelo da estrela de favorito. */
val FavoriteYellow = Color(0xFFF2B705)

private val LightColors = lightColorScheme(
    primary = HunterGreen,
    secondary = Color(0xFF4E6352),
    tertiary = LeafAccent,
)

private val DarkColors = darkColorScheme(
    primary = HunterGreenLight,
    secondary = Color(0xFFB5CCB8),
    tertiary = LeafAccent,
)

@Composable
fun HunterDexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}

/** Cor associada a cada tipo de Nen. Personagens sem tipo conhecido ficam em cinza. */
val NenType?.color: Color
    get() = when (this) {
        NenType.INTENSIFICACAO -> Color(0xFFD84343)
        NenType.TRANSFORMACAO -> Color(0xFF8E5BD9)
        NenType.EMISSAO -> Color(0xFFE08A00)
        NenType.MATERIALIZACAO -> Color(0xFF2F80ED)
        NenType.MANIPULACAO -> Color(0xFF2E9E6B)
        NenType.ESPECIALIZACAO -> Color(0xFFC2408D)
        null -> Color(0xFF7A7A7A)
    }
