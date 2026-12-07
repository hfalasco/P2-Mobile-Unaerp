package br.unaerp.hunterdex.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.theme.HunterDexTheme
import br.unaerp.hunterdex.ui.theme.color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Hexágono do Nen desenhado com [Canvas].
 *
 * Os seis tipos ficam nos vértices (na ordem de [NenType.hexagonOrder]) e o polígono
 * colorido mostra a afinidade do personagem com cada um, calculada por [NenType.affinityWith].
 * O polígono cresce a partir do centro quando a tela abre.
 */
@Composable
fun NenHexagon(nenType: NenType, modifier: Modifier = Modifier) {
    val types = NenType.hexagonOrder
    val affinities = types.map { nenType.affinityWith(it) }

    // No Preview do Android Studio a animação não roda, então já começa desenhado.
    val inPreview = LocalInspectionMode.current
    val progress = remember(nenType) { Animatable(if (inPreview) 1f else 0f) }
    LaunchedEffect(nenType) {
        progress.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }

    val textMeasurer = rememberTextMeasurer()
    val baseStyle = MaterialTheme.typography.labelMedium.copy(textAlign = TextAlign.Center)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val ownColor = nenType.color

    val description = "Hexágono do Nen. " +
        types.zip(affinities).joinToString(", ") { (type, pct) -> "${type.label} $pct%" }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .semantics { contentDescription = description },
    ) {
        // Mede os rótulos antes de desenhar para saber quanto espaço sobra para o hexágono.
        val labels = types.mapIndexed { i, type ->
            val isOwn = type == nenType
            textMeasurer.measure(
                text = "${type.label}\n${affinities[i]}%",
                style = baseStyle.copy(
                    color = if (isOwn) type.color else labelColor,
                    fontWeight = if (isOwn) FontWeight.Bold else FontWeight.Normal,
                ),
            )
        }
        val gap = 8.dp.toPx()
        val maxLabelWidth = labels.maxOf { it.size.width }
        val maxLabelHeight = labels.maxOf { it.size.height }
        val cos30 = cos(PI / 6).toFloat()
        val radius = min(
            (size.width / 2 - gap - maxLabelWidth) / cos30,
            size.height / 2 - gap - maxLabelHeight,
        )
        val center = Offset(size.width / 2, size.height / 2)

        // Vértice i fica a -90° + 60°·i (o primeiro aponta para cima).
        fun vertex(i: Int, scale: Float = 1f): Offset {
            val angle = (-PI / 2 + i * PI / 3).toFloat()
            return center + Offset(cos(angle), sin(angle)) * (radius * scale)
        }

        fun hexagonPath(scales: List<Float>) = Path().apply {
            scales.forEachIndexed { i, scale ->
                val point = vertex(i, scale)
                if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
            close()
        }

        // Grade: um anel para cada nível de afinidade (40%, 60%, 80% e 100%) e os raios.
        listOf(0.4f, 0.6f, 0.8f, 1f).forEach { level ->
            drawPath(hexagonPath(List(types.size) { level }), gridColor, style = Stroke(1.dp.toPx()))
        }
        types.indices.forEach { i ->
            drawLine(gridColor, center, vertex(i), strokeWidth = 1.dp.toPx())
        }

        // Polígono de afinidade, animado pelo progress.
        val scales = affinities.map { it / 100f * progress.value }
        val shape = hexagonPath(scales)
        drawPath(shape, ownColor.copy(alpha = 0.25f))
        drawPath(shape, ownColor, style = Stroke(width = 2.5.dp.toPx()))
        scales.forEachIndexed { i, scale ->
            drawCircle(ownColor, radius = 3.dp.toPx(), center = vertex(i, scale))
        }

        // Bolinha com a cor de cada tipo no vértice e o rótulo do lado de fora.
        types.forEachIndexed { i, type ->
            val point = vertex(i)
            drawCircle(type.color, radius = 5.dp.toPx(), center = point)

            val label = labels[i]
            val w = label.size.width.toFloat()
            val h = label.size.height.toFloat()
            val topLeft = when (i) {
                0 -> Offset(point.x - w / 2, point.y - gap - h)        // topo
                3 -> Offset(point.x - w / 2, point.y + gap)            // base
                1, 2 -> Offset(point.x + gap, point.y - h / 2)         // lado direito
                else -> Offset(point.x - gap - w, point.y - h / 2)     // lado esquerdo
            }
            drawText(label, topLeft = topLeft)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NenHexagonPreview() {
    HunterDexTheme {
        NenHexagon(NenType.TRANSFORMACAO)
    }
}
