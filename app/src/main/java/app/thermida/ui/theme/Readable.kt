package app.thermida.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** WCAG contrast between two solid colors: 1 (the same) to 21 (black on white). 4.5 is the usual minimum for text. */
internal fun contrast(a: Color, b: Color): Float {
    val x = a.luminance()
    val y = b.luminance()
    return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
}

/** [color] darkened only as far as it takes to read as text on a faint tint of itself over [background]. */
internal fun readableOnTint(color: Color, background: Color, tint: Float = 0.18f): Color {
    val behind = color.copy(alpha = tint).compositeOver(background)
    var shade = color
    var amount = 0f
    while (contrast(shade, behind) < 4.5f && amount < 1f) {
        amount += 0.05f
        shade = lerp(color, Color.Black, amount.coerceAtMost(1f))
    }
    return shade
}

/**
 * The nutrient and tone colors are bright, made for the dark theme. As text in the light theme they
 * are too pale, so this gives a deeper shade there; in the dark theme they stay as they are.
 */
@Composable
fun readable(color: Color): Color {
    val card = MaterialTheme.colorScheme.surfaceContainer
    return if (card.luminance() < 0.5f) color else remember(color, card) { readableOnTint(color, card) }
}
