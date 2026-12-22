package app.thermida.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiSettingsTest {
    private val keys = mapOf(Provider.DEEPSEEK to "ds-key", Provider.GEMINI to "gm-key", Provider.OPENAI to "oa-key")

    @Test
    fun backupIsOffByDefault() {
        val ai = AiSettings(keys = keys)
        assertFalse(ai.fallback)
        assertNull(ai.fallbackTarget)
    }

    @Test
    fun backupPicksAnotherReadyEngine() {
        val ai = AiSettings(primary = Provider.DEEPSEEK, keys = keys, fallback = true)
        // Order of the enum: Gemini comes before OpenAI.
        assertEquals(Provider.GEMINI, ai.fallbackTarget)
        // An explicit choice wins when it is ready.
        assertEquals(Provider.OPENAI, ai.copy(fallbackProvider = Provider.OPENAI).fallbackTarget)
    }

    @Test
    fun backupNeverRepeatsThePrimaryOrUsesAnEngineWithoutKey() {
        val ai = AiSettings(primary = Provider.DEEPSEEK, keys = mapOf(Provider.DEEPSEEK to "ds-key"), fallback = true)
        assertNull(ai.fallbackTarget)
        val pointsAtPrimary = AiSettings(primary = Provider.GEMINI, keys = keys, fallback = true, fallbackProvider = Provider.GEMINI)
        assertEquals(Provider.DEEPSEEK, pointsAtPrimary.fallbackTarget)
        val noKey = AiSettings(primary = Provider.DEEPSEEK, keys = keys, fallback = true, fallbackProvider = Provider.ANTHROPIC)
        assertEquals(Provider.GEMINI, noKey.fallbackTarget)
    }

    @Test
    fun customNeedsAnAddressAsWellAsAKey() {
        val noUrl = AiSettings(keys = mapOf(Provider.CUSTOM to "k"))
        assertFalse(noUrl.isReady(Provider.CUSTOM))
        val ready = noUrl.copy(customBaseUrl = " https://openrouter.ai/api/v1/ ")
        assertTrue(ready.isReady(Provider.CUSTOM))
        assertEquals("https://openrouter.ai/api/v1", ready.baseUrlFor(Provider.CUSTOM))
        assertEquals("https://api.openai.com/v1", ready.baseUrlFor(Provider.OPENAI))
    }

    @Test
    fun olderSavedKeysKeepTheirStorageNames() {
        // DeepSeek and Gemini keys saved by earlier versions live under these names.
        assertEquals("deepseek", Provider.DEEPSEEK.prefix)
        assertEquals("gemini", Provider.GEMINI.prefix)
    }

    @Test
    fun beforeTheListIsEditedEnginesWithKeysAreShown() {
        // A phone updated from an older version: only DeepSeek has a key.
        val ai = AiSettings(primary = Provider.DEEPSEEK, keys = mapOf(Provider.DEEPSEEK to "ds-key"))
        assertEquals(listOf(Provider.DEEPSEEK), ai.activeEngines)
        // A fresh install with no keys still shows the engine used for scans.
        assertEquals(listOf(Provider.DEEPSEEK), AiSettings().activeEngines)
    }

    @Test
    fun theEngineUsedForScansIsAlwaysListedAndTheListStopsAtFour() {
        val ai = AiSettings(primary = Provider.ANTHROPIC, engines = listOf(Provider.DEEPSEEK, Provider.GEMINI))
        assertEquals(listOf(Provider.ANTHROPIC, Provider.DEEPSEEK, Provider.GEMINI), ai.activeEngines)
        val full = AiSettings(engines = listOf(Provider.DEEPSEEK, Provider.GEMINI, Provider.OPENAI, Provider.ANTHROPIC))
        assertEquals(AiSettings.MAX_ENGINES, full.activeEngines.size)
        assertTrue(full.addableEngines.isEmpty())
        assertEquals(listOf(Provider.CUSTOM), full.copy(engines = full.engines.take(3)).addableEngines.takeLast(1))
    }

    @Test
    fun theFirstEngineConnectedIsTheOneUsed() {
        // A fresh install starts on DeepSeek, without a key.
        val gemini = AiSettings(keys = mapOf(Provider.GEMINI to "gm-key"))
        assertEquals(Provider.GEMINI, gemini.primaryAfterSaving(Provider.GEMINI))
        // An engine that already works is never swapped out by adding another.
        val both = AiSettings(primary = Provider.DEEPSEEK, keys = keys)
        assertEquals(Provider.DEEPSEEK, both.primaryAfterSaving(Provider.GEMINI))
        // A custom service without its address can't take over yet.
        val custom = AiSettings(keys = mapOf(Provider.CUSTOM to "k"))
        assertEquals(Provider.DEEPSEEK, custom.primaryAfterSaving(Provider.CUSTOM))
        assertEquals(Provider.CUSTOM, custom.copy(customBaseUrl = "https://example.com/v1").primaryAfterSaving(Provider.CUSTOM))
    }

    @Test
    fun backupOnlyComesFromAddedEngines() {
        val ai = AiSettings(primary = Provider.DEEPSEEK, keys = keys, fallback = true, engines = listOf(Provider.DEEPSEEK, Provider.OPENAI))
        // Gemini has a key but isn't on the list, so OpenAI is the backup.
        assertEquals(Provider.OPENAI, ai.fallbackTarget)
        assertEquals(Provider.OPENAI, ai.copy(fallbackProvider = Provider.GEMINI).fallbackTarget)
    }
}
