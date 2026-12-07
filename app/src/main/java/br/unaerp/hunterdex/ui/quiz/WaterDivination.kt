package br.unaerp.hunterdex.ui.quiz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.theme.HunterDexTheme
import br.unaerp.hunterdex.ui.theme.color
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.abs
import kotlin.math.cos

/** O que acontece com o copo na Adivinhação da Água, para cada tipo de Nen. */
val NenType.waterReaction: String
    get() = when (this) {
        NenType.INTENSIFICACAO -> "A água transbordou do copo!"
        NenType.TRANSFORMACAO -> "O gosto da água mudou!"
        NenType.EMISSAO -> "A cor da água mudou!"
        NenType.MATERIALIZACAO -> "Apareceram impurezas na água!"
        NenType.MANIPULACAO -> "A folha se mexeu sozinha!"
        NenType.ESPECIALIZACAO -> "Aconteceu algo diferente de tudo!"
    }

private val WaterBlue = Color(0xFF64B5F6)
private val LeafGreen = Color(0xFF43A047)

/**
 * Adivinhação da Água: um copo com uma folha boiando, desenhado com [Canvas].
 *
 * Depois de um instante, a água reage de acordo com o [nenType] (transborda, muda de cor,
 * a folha gira...) e [onFinished] é chamado. Com [animate] = false o copo já aparece no estado final.
 */
@Composable
fun WaterDivination(
    nenType: NenType,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    onFinished: () -> Unit = {},
) {
    val startAtEnd = !animate || LocalInspectionMode.current
    val effect = remember(nenType) { Animatable(if (startAtEnd) 1f else 0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(nenType) {
        if (effect.value < 1f) {
            delay(500)
            effect.animateTo(1f, tween(durationMillis = 2200, easing = FastOutSlowInEasing))
        }
        currentOnFinished()
    }

    // Movimento contínuo para a aura pulsar e as bolhas subirem.
    val loop = rememberInfiniteTransition(label = "agua")
    val time by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "tempo",
    )

    val glassColor = MaterialTheme.colorScheme.onSurfaceVariant
    val description = if (effect.value >= 1f) {
        "Copo d'água com uma folha. ${nenType.waterReaction}"
    } else {
        "Copo d'água com uma folha boiando."
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .semantics { contentDescription = description },
    ) {
        val glass = Glass(
            centerX = size.width / 2,
            top = 30.dp.toPx(),
            bottom = size.height - 24.dp.toPx(),
            topHalf = 72.dp.toPx(),
            bottomHalf = 52.dp.toPx(),
        )
        val e = effect.value

        drawAura(glass, nenType.color, pulse = sin(time * 2 * PI).toFloat(), strength = e)

        // Nível da água: começa a 1/4 da borda. Na Intensificação sobe até a borda e transborda.
        val baseLevel = mix(glass.top, glass.bottom, 0.25f)
        val waterTop = if (nenType == NenType.INTENSIFICACAO) {
            mix(baseLevel, glass.top, (e * 2).coerceAtMost(1f))
        } else {
            baseLevel
        }

        val waterColor = when (nenType) {
            NenType.EMISSAO -> lerp(WaterBlue.copy(alpha = 0.5f), nenType.color.copy(alpha = 0.8f), e)
            else -> WaterBlue.copy(alpha = 0.5f)
        }
        val water = glass.waterPath(waterTop, inset = 3.dp.toPx())
        drawPath(water, waterColor)

        when (nenType) {
            NenType.INTENSIFICACAO -> drawOverflow(glass, waterColor, progress = ((e - 0.5f) * 2).coerceIn(0f, 1f))
            NenType.TRANSFORMACAO -> drawBubbles(glass, waterTop, time, alpha = e)
            NenType.MATERIALIZACAO -> drawCrystals(glass, waterTop, nenType.color, progress = e)
            NenType.ESPECIALIZACAO -> drawPath(
                water,
                Brush.verticalGradient(
                    colors = NenType.hexagonOrder.map { it.color.copy(alpha = 0.7f) },
                    startY = waterTop,
                    endY = glass.bottom,
                ),
                alpha = e,
            )
            else -> Unit
        }

        // Folha boiando. Na Manipulação ela passeia pela superfície girando em torno de si.
        val manipulated = nenType == NenType.MANIPULACAO
        val leafX = if (manipulated) {
            glass.centerX + sin(e * 3 * PI).toFloat() * glass.halfWidthAt(waterTop) * 0.6f
        } else {
            glass.centerX
        }
        val spin = if (manipulated) e * 3 * PI.toFloat() else 0f
        drawLeaf(Offset(leafX, waterTop - 2.dp.toPx()), spin)

        drawGlass(glass, glassColor)
    }
}

/** Copo em forma de trapézio: mais largo em cima do que embaixo. */
private class Glass(
    val centerX: Float,
    val top: Float,
    val bottom: Float,
    val topHalf: Float,
    val bottomHalf: Float,
) {
    fun halfWidthAt(y: Float): Float = mix(topHalf, bottomHalf, (y - top) / (bottom - top))

    fun waterPath(waterTop: Float, inset: Float) = Path().apply {
        val topHalfWidth = halfWidthAt(waterTop) - inset
        moveTo(centerX - topHalfWidth, waterTop)
        lineTo(centerX + topHalfWidth, waterTop)
        lineTo(centerX + bottomHalf - inset, bottom - inset)
        lineTo(centerX - bottomHalf + inset, bottom - inset)
        close()
    }
}

private fun DrawScope.drawGlass(glass: Glass, color: Color) {
    val outline = Path().apply {
        moveTo(glass.centerX - glass.topHalf, glass.top)
        lineTo(glass.centerX - glass.bottomHalf, glass.bottom)
        lineTo(glass.centerX + glass.bottomHalf, glass.bottom)
        lineTo(glass.centerX + glass.topHalf, glass.top)
    }
    drawPath(outline, color.copy(alpha = 0.7f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
    // Reflexo no vidro.
    drawLine(
        color = Color.White.copy(alpha = 0.5f),
        start = Offset(glass.centerX - glass.topHalf + 14.dp.toPx(), glass.top + 16.dp.toPx()),
        end = Offset(glass.centerX - glass.bottomHalf + 12.dp.toPx(), glass.bottom - 20.dp.toPx()),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

/** Brilho da aura em volta do copo, na cor do tipo de Nen. */
private fun DrawScope.drawAura(glass: Glass, color: Color, pulse: Float, strength: Float) {
    val center = Offset(glass.centerX, (glass.top + glass.bottom) / 2)
    val radius = (glass.bottom - glass.top) * (0.75f + 0.05f * pulse)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.12f + 0.2f * strength), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

/**
 * Folha vista de lado, deitada na água. Quando ela gira ([spin], em radianos),
 * o comprimento aparente encolhe e volta, como uma folha rodando na superfície.
 */
private fun DrawScope.drawLeaf(center: Offset, spin: Float) {
    val length = 48.dp.toPx() * (0.3f + 0.7f * abs(cos(spin)))
    val width = 12.dp.toPx()
    val leaf = Path().apply {
        moveTo(center.x - length / 2, center.y)
        quadraticTo(center.x, center.y - width, center.x + length / 2, center.y)
        quadraticTo(center.x, center.y + width, center.x - length / 2, center.y)
        close()
    }
    rotate(-6f, pivot = center) {
        drawPath(leaf, LeafGreen)
        drawLine(
            color = Color.White.copy(alpha = 0.6f),
            start = Offset(center.x - length / 2 + 4.dp.toPx(), center.y),
            end = Offset(center.x + length / 2 - 4.dp.toPx(), center.y),
            strokeWidth = 1.5.dp.toPx(),
        )
    }
}

/** Intensificação: a água escorre pelos lados do copo e forma uma poça. */
private fun DrawScope.drawOverflow(glass: Glass, color: Color, progress: Float) {
    if (progress <= 0f) return
    // Os filetes escorrem colados na parede de fora do copo, com uma gota na ponta.
    val endY = glass.top + (glass.bottom - glass.top) * progress
    val gap = 4.dp.toPx()
    listOf(-1f, 1f).forEach { side ->
        val start = Offset(glass.centerX + side * (glass.topHalf + gap), glass.top)
        val end = Offset(glass.centerX + side * (glass.halfWidthAt(endY) + gap), endY)
        drawLine(color = color, start = start, end = end, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        if (progress < 1f) drawCircle(color, radius = 4.dp.toPx(), center = end)
    }
    // Uma "tampa" de água acima da borda.
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(glass.centerX - glass.topHalf - 3.dp.toPx(), glass.top - 8.dp.toPx() * progress),
        size = Size((glass.topHalf + 3.dp.toPx()) * 2, 16.dp.toPx() * progress),
    )
    val puddle = ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f)
    if (puddle > 0f) {
        val puddleWidth = (glass.topHalf * 2 + 40.dp.toPx()) * puddle
        drawOval(
            color = color,
            topLeft = Offset(glass.centerX - puddleWidth / 2, glass.bottom - 4.dp.toPx()),
            size = Size(puddleWidth, 12.dp.toPx()),
        )
    }
}

/** Transformação: o gosto muda. Como não dá para desenhar gosto, a água fica cheia de bolhas. */
private fun DrawScope.drawBubbles(glass: Glass, waterTop: Float, time: Float, alpha: Float) {
    if (alpha <= 0f) return
    val bubbles = listOf(
        0.15f to 0.0f, 0.35f to 0.55f, 0.5f to 0.25f, 0.65f to 0.8f,
        0.8f to 0.4f, 0.28f to 0.9f, 0.72f to 0.1f,
    )
    bubbles.forEachIndexed { i, (xFraction, phase) ->
        val t = (time + phase) % 1f
        val y = mix(glass.bottom - 8.dp.toPx(), waterTop + 6.dp.toPx(), t)
        val half = glass.halfWidthAt(y) - 10.dp.toPx()
        val x = glass.centerX - half + 2 * half * xFraction + sin((t * 4 + i) * PI).toFloat() * 3.dp.toPx()
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * alpha),
            radius = (3 + i % 3).dp.toPx(),
            center = Offset(x, y),
            style = Stroke(width = 1.5.dp.toPx()),
        )
    }
}

/** Materialização: cristais surgem na superfície e afundam até o fundo do copo. */
private fun DrawScope.drawCrystals(glass: Glass, waterTop: Float, color: Color, progress: Float) {
    if (progress <= 0f) return
    val crystals = listOf(
        0.2f to 0.85f, 0.4f to 0.7f, 0.55f to 0.92f, 0.7f to 0.6f,
        0.85f to 0.88f, 0.3f to 0.5f, 0.62f to 0.78f, 0.12f to 0.66f,
    )
    crystals.forEachIndexed { i, (xFraction, depth) ->
        val y = mix(waterTop + 8.dp.toPx(), mix(waterTop, glass.bottom - 8.dp.toPx(), depth), progress)
        val half = glass.halfWidthAt(y) - 12.dp.toPx()
        val x = glass.centerX - half + 2 * half * xFraction
        val r = (4 + i % 3 * 2).dp.toPx() * progress
        val diamond = Path().apply {
            moveTo(x, y - r)
            lineTo(x + r * 0.7f, y)
            lineTo(x, y + r)
            lineTo(x - r * 0.7f, y)
            close()
        }
        drawPath(diamond, color.copy(alpha = progress))
        drawPath(diamond, Color.White.copy(alpha = 0.7f * progress), style = Stroke(width = 1.dp.toPx()))
    }
}

private fun mix(start: Float, stop: Float, fraction: Float) = start + (stop - start) * fraction

@Preview(showBackground = true)
@Composable
private fun WaterDivinationPreview() {
    HunterDexTheme {
        WaterDivination(NenType.INTENSIFICACAO, animate = false)
    }
}
