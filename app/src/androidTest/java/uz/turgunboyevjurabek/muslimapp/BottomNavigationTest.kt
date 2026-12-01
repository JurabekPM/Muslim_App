package uz.turgunboyevjurabek.muslimapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.AppRoute
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MyBottomNavigationBar

class BottomNavigationTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun newerScheduleTapReplacesThePendingTabSwitch() {
        lateinit var controller: NavHostController
        compose.setContent {
            MuslimAppTheme(darkTheme = false) {
                CompositionLocalProvider(LocalLightweightRendering provides true) {
                    val nav = rememberNavController()
                    controller = nav
                    Column(Modifier.fillMaxSize()) {
                        NavHost(nav, AppRoute.HOME, Modifier.weight(1f)) {
                            composable(AppRoute.HOME) { Text("Home") }
                            composable(AppRoute.WEEKLY) { Text("Week") }
                            composable(AppRoute.MONTHLY) { Text("Month") }
                        }
                        MyBottomNavigationBar(nav, rememberHazeState())
                    }
                }
            }
        }
        val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources
        compose.mainClock.autoAdvance = false
        compose.onNode(hasText(resources.getString(R.string.weekly)) and hasClickAction()).performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { assertEquals(AppRoute.HOME, controller.currentDestination?.route) }

        compose.onNode(hasText(resources.getString(R.string.monthly)) and hasClickAction()).performClick()
        compose.mainClock.advanceTimeBy(250)
        compose.runOnIdle {
            assertEquals(AppRoute.MONTHLY, controller.currentDestination?.route)
            assertEquals(AppRoute.HOME, controller.previousBackStackEntry?.destination?.route)
        }
    }
}
