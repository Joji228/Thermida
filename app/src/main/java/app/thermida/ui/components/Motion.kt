package app.thermida.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The springy press every button shares: it gives a little under the finger and bounces back. */
@Composable
fun Modifier.pressSpring(interaction: InteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    return pressSpring(pressed, pressedScale)
}

@Composable
fun Modifier.pressSpring(pressed: Boolean, pressedScale: Float = 0.94f): Modifier {
    val scale by animateFloatAsState(
        if (pressed) pressedScale else 1f,
        spring(dampingRatio = 0.45f, stiffness = 600f),
        label = "press",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * A wavy ring that turns while the AI is working. Drawn here because Material's own wavy loader is
 * only in its alpha releases.
 */
@Composable
fun WavyLoader(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Dp = 2.dp,
    waves: Int = 7,
) {
    val motion = rememberInfiniteTransition(label = "wavy loader")
    val turn by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "turn")
    val path = remember { Path() }
    Canvas(modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val wave = this.size.minDimension * 0.055f
        val radius = this.size.minDimension / 2f - wave - stroke / 2f
        path.rewind()
        // Most of a circle, with a gap so the turning shows.
        for (i in 0..ARC_POINTS) {
            val angle = (ARC * i / ARC_POINTS + turn) * 2 * PI
            // The waves run along the ring a little slower than it turns.
            val r = radius + wave * sin((ARC * i / ARC_POINTS * waves - turn * 2) * 2 * PI).toFloat()
            val x = center.x + r * cos(angle).toFloat()
            val y = center.y + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private const val ARC_POINTS = 140
private const val ARC = 0.78f
