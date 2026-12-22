package app.thermida.ui.theme

import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** An accent's two shades (bright for the dark theme, deeper for the light one) and the tints made from them. */
data class AccentShades(
    val dark: Color,
    val light: Color,
    /** Fill behind selected pills and the active tab: a quiet tint of the accent. */
    val darkContainer: Color = lerp(Color.Black, dark, 0.2f),
    val lightContainer: Color = lerp(Color.White, light, 0.16f),
    val onLightContainer: Color = lerp(light, Color.Black, 0.45f),
)

/**
 * The accent colors offered in Settings: five of the app's own, and one that follows the phone's
 * wallpaper. A saved color that is no longer offered falls back to Blue. Each has a bright shade for
 * the dark theme and a deeper one for the light theme, so text and icons stay readable on either.
 */
enum class AccentColor(val title: String, internal val fixed: AccentShades?) {
    BLUE("Blue", AccentShades(Color(0xFF6C8CFF), Color(0xFF2F54D6))),
    LIME("Lime", AccentShades(Color(0xFFC5F25A), Color(0xFF4C7A00), Color(0xFF2A3313), Color(0xFFE3F7B8), Color(0xFF2E4A00))),
    PURPLE("Purple", AccentShades(Color(0xFFA78BFA), Color(0xFF6D4AD8))),
    PINK("Pink", AccentShades(Color(0xFFF472B6), Color(0xFFBE185D))),
    RED("Red", AccentShades(Color(0xFFFF5A6E), Color(0xFFC81E3A))),

    /** Android's own colors, picked by the phone from its wallpaper; see [shades]. */
    WALLPAPER("Wallpaper", null),
    ;

    companion object {
        val Default = BLUE

        fun fromName(name: String?) = entries.firstOrNull { it.name == name } ?: Default
    }
}

/** This accent's shades; the wallpaper one is read from the phone, which restarts the screen when it changes. */
@Composable
fun AccentColor.shades(): AccentShades {
    fixed?.let { return it }
    val context = LocalContext.current
    return remember(context) { AccentShades(dynamicDarkColorScheme(context).primary, dynamicLightColorScheme(context).primary) }
}
