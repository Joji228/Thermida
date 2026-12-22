package app.thermida.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Swipe [content] left to delete it: a red panel with a bin shows behind it, and past the point
 * where letting go deletes there is a tick. Only leftward swipes are taken, so swiping right on a
 * row still turns the page to the day before.
 */
@Composable
fun SwipeToDelete(onDelete: () -> Unit, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val delete by rememberUpdatedState(onDelete)
    val red = MaterialTheme.colorScheme.error
    Box(
        modifier.pointerInput(Unit) {
            val far = { size.width * DELETE_AT }
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over -> if (over < 0f) change.consume() }
                    ?: return@awaitEachGesture
                val velocity = VelocityTracker()
                var armed = false
                var at = offset.value
                val finished = horizontalDrag(start.id) { change ->
                    velocity.addPosition(change.uptimeMillis, change.position)
                    at = (at + change.positionChange().x).coerceAtMost(0f)
                    change.consume()
                    scope.launch { offset.snapTo(at) }
                    val past = at < -far()
                    if (past != armed) {
                        armed = past
                        haptics.tick()
                    }
                }
                val speed = velocity.calculateVelocity().x
                // Flung left, or let go past the line (unless the finger is already heading back).
                val goes = finished && (speed < -DELETE_FLING || (at < -far() && speed < DELETE_FLING / 2))
                scope.launch {
                    if (goes) {
                        haptics.click()
                        offset.animateTo(-size.width.toFloat(), tween(160, easing = FastOutLinearInEasing))
                        delete()
                        // Still here a moment later? Then it couldn't be deleted: bring the row back.
                        delay(1_500)
                    }
                    offset.animateTo(0f, spring(dampingRatio = 0.75f, stiffness = 500f))
                }
            }
        },
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { alpha = if (offset.value < -1f) 1f else 0f }
                .clip(CardShape)
                .background(red.copy(alpha = 0.18f)),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Icon(
                Icons.Rounded.DeleteOutline,
                null,
                tint = red,
                modifier = Modifier
                    .padding(end = 24.dp)
                    .size(24.dp)
                    .graphicsLayer {
                        // Grows as the swipe nears the point where letting go deletes.
                        val near = (-offset.value / (size.width * 5f)).coerceIn(0f, 1f)
                        scaleX = 0.7f + 0.5f * near
                        scaleY = 0.7f + 0.5f * near
                    },
            )
        }
        Box(Modifier.graphicsLayer { translationX = offset.value }) { content() }
    }
}

/** How far across the row a slow swipe has to go before letting go deletes. */
private const val DELETE_AT = 0.4f
private const val DELETE_FLING = 1_800f
