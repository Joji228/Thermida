package app.thermida.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadableTest {
    @Test
    fun brightColorsBecomeReadableOnTheirOwnTintOverWhite() {
        listOf(Nutrient.Water, Nutrient.Protein, Nutrient.Carbs, Nutrient.Fat).forEach { color ->
            val behind = color.copy(alpha = 0.18f).compositeOver(Color.White)
            assertTrue(contrast(color, behind) < 4.5f)
            assertTrue(contrast(readableOnTint(color, Color.White), behind) >= 4.5f)
        }
    }

    @Test
    fun colorsThatAlreadyReadStayAsTheyAre() {
        val blue = Color(0xFF2F54D6)
        assertEquals(blue, readableOnTint(blue, Color.White))
    }
}
