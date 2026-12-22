package app.thermida.data

import app.thermida.domain.Macros
import app.thermida.domain.Targets
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * The three questions offered on an empty coach chat, picked on the phone from the user's own
 * day (no AI request): what's most useful right now comes first, the usual questions fill the rest.
 */
object CoachStarters {
    /** The pill that is always under the chat, and the full question it sends. */
    const val CHECK_IN_LABEL = "How am I doing?"
    const val CHECK_IN = "How am I doing overall? Give me a quick check-in: my weight and its trend since the last weigh-in, " +
        "my body composition, my calories and protein today and this week against my targets, and the one thing to focus on next."

    val DEFAULTS = listOf(
        "What should I have for dinner?",
        "Am I eating enough protein?",
        "Explain my last weigh-in",
    )

    fun pick(now: LocalDateTime, targets: Targets?, eatenToday: Macros, lastWeighIn: LocalDate?): List<String> {
        val hour = now.hour
        val today = now.toLocalDate()
        val timely = buildList {
            if (eatenToday.kcal <= 0.0) {
                add(if (hour < 11) "What's a good breakfast for my goal?" else "What should I eat today?")
            } else if (targets != null) {
                when {
                    eatenToday.kcal > targets.kcal -> add("I went over today. What now?")
                    hour >= 15 && eatenToday.protein < targets.protein * 0.5 -> add("How can I hit my protein today?")
                    hour >= 17 -> add("What should I have for dinner?")
                }
            }
            if (lastWeighIn == null) {
                add("When should I weigh myself?")
            } else if (lastWeighIn.isBefore(today.minusDays(7))) {
                add("How's my weight trending?")
            }
        }
        // Dinner isn't asked about when a question above already covers what to eat, or you're over for the day.
        val skipDinner = eatenToday.kcal <= 0.0 || (targets != null && eatenToday.kcal > targets.kcal)
        val defaults = DEFAULTS
            .filterNot { lastWeighIn == null && "weigh-in" in it }
            .filterNot { skipDinner && "dinner" in it }
        return (timely + defaults).distinct().take(3)
    }
}
