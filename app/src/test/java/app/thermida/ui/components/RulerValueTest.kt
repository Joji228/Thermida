package app.thermida.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class RulerValueTest {
    @Test
    fun marksGiveCleanNumbers() {
        assertEquals(84.6, rulerValue(846, 0.1), 0.0)
        assertEquals(84.7, rulerValue(847, 0.1), 0.0)
        assertEquals(72.5, rulerValue(145, 0.5), 0.0)
        assertEquals(30.0, rulerValue(300, 0.1), 0.0)
    }
}
