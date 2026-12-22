package app.thermida.ui

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.thermida.SettingsRoute
import app.thermida.TodayRoute
import app.thermida.toDiary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The app shortcuts go to the diary first: the page that's there must stay, or what they open on it is lost. */
@RunWith(AndroidJUnit4::class)
class ToDiaryTest {
    @get:Rule
    val rule = createComposeRule()

    private lateinit var nav: NavHostController

    private fun start() {
        rule.setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = TodayRoute) {
                composable<TodayRoute> { Text("Diary") }
                composable<SettingsRoute> { Text("Settings") }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun theDiaryAlreadyOpenIsKept() {
        start()
        val before = nav.currentBackStackEntry?.id
        rule.runOnUiThread { nav.toDiary() }
        rule.waitForIdle()
        assertEquals(before, nav.currentBackStackEntry?.id)
    }

    @Test
    fun aPageOverTheDiaryIsClosed() {
        start()
        val before = nav.currentBackStackEntry?.id
        rule.runOnUiThread { nav.navigate(SettingsRoute) }
        rule.waitForIdle()
        rule.runOnUiThread { nav.toDiary() }
        rule.waitForIdle()
        assertTrue(nav.currentDestination?.hasRoute<TodayRoute>() == true)
        assertEquals(before, nav.currentBackStackEntry?.id)
    }
}
