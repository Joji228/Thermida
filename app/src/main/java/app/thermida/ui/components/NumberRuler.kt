package app.thermida.ui.components

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import app.thermida.ui.theme.Numeric
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** The value at mark [mark] of a ruler with this [step], without floating-point crumbs (84.6, not 84.60000000000001). */
internal fun rulerValue(mark: Int, step: Double): Double = (mark * step * 1000).roundToLong() / 1000.0

/**
 * A ruler that slides under a fixed marker: drag it (or flick it) sideways and it stops on the
 * nearest mark, with a light tick for each one passed. A long mark and a number stand at every
 * [majorEvery] marks.
 */
@Composable
fun NumberRuler(
    value: Double,
    onValueChange: (Double) -> Unit,
    range: ClosedFloatingPointRange<Double>,
    step: Double,
    description: String,
    modifier: Modifier = Modifier,
    majorEvery: Int = 10,
) {
    val first = ceil(range.start / step - 1e-6).toInt()
    val last = floor(range.endInclusive / step + 1e-6).toInt()
    fun markOf(v: Double) = (v / step).roundToInt().coerceIn(first, last)

    val position = remember { Animatable(markOf(value).toFloat()) }
    // The mark last handed out or taken in, to tell the ruler's own changes from outside ones.
    var current by remember { mutableIntStateOf(markOf(value)) }
    var tickedAt by remember { mutableLongStateOf(0L) }
    val changed by rememberUpdatedState(onValueChange)
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val spacing = with(LocalDensity.current) { 9.dp.toPx() }
    // Where the finger has it, kept apart from [position] so no movement is lost between frames.
    var dragged by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(first, last) { position.updateBounds(first.toFloat(), last.toFloat()) }
    // The −/+ buttons or a typed number: slide there without reporting the marks on the way.
    LaunchedEffect(value) {
        val mark = markOf(value)
        if (mark != current) {
            current = mark
            position.animateTo(mark.toFloat(), spring(dampingRatio = 0.9f, stiffness = 700f))
        }
    }

    fun passed(at: Float) {
        val mark = at.roundToInt().coerceIn(first, last)
        if (mark == current) return
        current = mark
        // A flick passes marks faster than a motor can tick: keep them apart.
        val now = System.currentTimeMillis()
        if (now - tickedAt >= 35) {
            tickedAt = now
            haptics.tick()
        }
        changed(rulerValue(mark, step))
    }

    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.labelMedium.merge(Numeric)
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    Canvas(
        modifier
            .fillMaxWidth()
            .height(74.dp)
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), range.start.toFloat()..range.endInclusive.toFloat())
                setProgress { target ->
                    changed(rulerValue(markOf(target.toDouble()), step))
                    true
                }
            }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    dragged = (dragged - delta / spacing).coerceIn(first.toFloat(), last.toFloat())
                    val next = dragged
                    scope.launch { position.snapTo(next) }
                    passed(next)
                },
                onDragStarted = { dragged = position.value },
                onDragStopped = { velocity ->
                    scope.launch {
                        position.animateDecay(-velocity / spacing, exponentialDecay(frictionMultiplier = 1.8f)) { passed(this.value) }
                        position.animateTo(position.value.roundToInt().toFloat(), spring(dampingRatio = 0.8f, stiffness = 500f)) { passed(this.value) }
                    }
                },
            ),
    ) {
        val at = position.value
        val middle = size.width / 2f
        val reach = (middle / spacing).toInt() + 1
        val top = 8.dp.toPx()
        for (mark in (at.toInt() - reach).coerceAtLeast(first)..(at.toInt() + reach + 1).coerceAtMost(last)) {
            val x = middle + (mark - at) * spacing
            // Fades out towards both ends, like the edge of a dial.
            val fade = (1f - abs(x - middle) / middle).coerceIn(0f, 1f)
            val major = mark % majorEvery == 0
            val length = when {
                major -> 30.dp
                majorEvery % 2 == 0 && mark % (majorEvery / 2) == 0 -> 22.dp
                else -> 14.dp
            }.toPx()
            drawLine(
                ink.copy(alpha = fade * (if (major) 0.9f else 0.5f)),
                Offset(x, top),
                Offset(x, top + length),
                strokeWidth = (if (major) 2.dp else 1.5.dp).toPx(),
                cap = StrokeCap.Round,
            )
            if (major) {
                val text = measurer.measure(rulerValue(mark, step).format(), label)
                drawText(text, ink.copy(alpha = fade), Offset(x - text.size.width / 2f, top + 36.dp.toPx()))
            }
        }
        drawLine(accent, Offset(middle, 2.dp.toPx()), Offset(middle, top + 34.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
    }
}
