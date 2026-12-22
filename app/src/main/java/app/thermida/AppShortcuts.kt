package app.thermida

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import androidx.annotation.DrawableRes

/**
 * The shortcuts shown when the app's icon is held. They are set from code rather than a manifest
 * file, so "Ask coach" can come and go with the coach, and so opening one returns to the running
 * app instead of restarting it (Android always restarts the app for manifest shortcuts, which would
 * drop photos waiting to be scanned).
 */
enum class AppShortcut(private val id: String, private val label: String, @param:DrawableRes private val icon: Int) {
    SCAN("scan", "Scan meal", R.drawable.shortcut_scan),
    WEIGHT("log_weight", "Log weight", R.drawable.shortcut_weight),
    COACH("coach", "Ask coach", R.drawable.shortcut_coach),
    ;

    private val action get() = "app.thermida.shortcut.$id"

    private fun info(context: Context): ShortcutInfo = ShortcutInfo.Builder(context, id)
        .setShortLabel(label)
        .setIcon(Icon.createWithResource(context, icon))
        .setRank(ordinal)
        .setIntent(
            Intent(context, MainActivity::class.java)
                .setAction(action)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        .build()

    companion object {
        fun from(intent: Intent?): AppShortcut? = entries.firstOrNull { it.action == intent?.action }

        fun publish(context: Context, coachOn: Boolean) {
            val manager = context.getSystemService(ShortcutManager::class.java) ?: return
            // Some launchers refuse shortcuts; the app works the same without them.
            runCatching { manager.dynamicShortcuts = entries.filter { it != COACH || coachOn }.map { it.info(context) } }
        }
    }
}
