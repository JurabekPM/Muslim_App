package uz.turgunboyevjurabek.muslimapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.AppRoute
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.BottomNavigationItem
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AnimatedDockIcon
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MyBottomNavigationBar

class BottomNavigationTest {
    private val motion = object : MotionDurationScale {
        override var scaleFactor = 1f
    }

    @get:Rule
    val compose = createComposeRule(ComposeUiTestConfig(effectContext = motion))

    @Test
    fun menuLinesCollapseInOrderAndSettleWhenSelectionReverses() {
        val selected = mutableStateOf(false)
        val menu = BottomNavigationItem(R.string.menu, R.drawable.ic_nav_menu, R.drawable.ic_nav_menu_filled, AppRoute.MENU)
        compose.setContent {
            AnimatedDockIcon(
                item = menu,
                selected = selected.value,
                showSelection = true,
                modifier = Modifier.size(72.dp).background(Color.White).testTag("Menu artwork"),
                tint = { Color.Black },
            )
        }
        val artwork = compose.onNodeWithTag("Menu artwork")
        val resting = artwork.captureToImage()
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { selected.value = true }
        compose.mainClock.advanceTimeBy(96)

        val selecting = artwork.captureToImage()
        assertEquals(resting.width, selecting.width)
        assertEquals(resting.height, selecting.height)
        assertTrue(selecting.lineWidth(6) < selecting.lineWidth(18) / 2)
        assertTrue(selecting.lineWidth(18) >= resting.lineWidth(18) * 0.96f)

        compose.runOnIdle { selected.value = false }
        compose.mainClock.advanceTimeBy(320)
        val settled = artwork.captureToImage()
        for (line in listOf(6, 12, 18)) assertEquals(resting.lineWidth(line), settled.lineWidth(line))
    }

    @Test
    fun reducedMotionShowsTheSelectedArtworkOnTheFirstFrame() {
        motion.scaleFactor = 0f
        val selected = mutableStateOf(false)
        val home = BottomNavigationItem(R.string.home, R.drawable.ic_nav_home, R.drawable.ic_nav_home_filled, AppRoute.HOME)
        compose.setContent {
            Column {
                for ((tag, active) in listOf("Changing home" to selected.value, "Restored home" to true)) {
                    AnimatedDockIcon(
                        item = home,
                        selected = active,
                        showSelection = true,
                        modifier = Modifier.size(72.dp).background(Color.White).testTag(tag),
                        tint = { Color.Black },
                    )
                }
            }
        }
        val changing = compose.onNodeWithTag("Changing home")
        val restored = compose.onNodeWithTag("Restored home").captureToImage()
        assertTrue(changing.captureToImage().lineWidth(13) < restored.lineWidth(13))
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { selected.value = true }
        compose.mainClock.advanceTimeByFrame()
        assertEquals(restored.lineWidth(13), changing.captureToImage().lineWidth(13))
    }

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

        val month = compose.onNode(hasText(resources.getString(R.string.monthly)) and hasClickAction())
        month.performClick()
        compose.mainClock.advanceTimeBy(250)
        compose.runOnIdle {
            assertEquals(AppRoute.MONTHLY, controller.currentDestination?.route)
            assertEquals(AppRoute.HOME, controller.previousBackStackEntry?.destination?.route)
        }
        month.assertIsSelected()
    }

    private fun ImageBitmap.lineWidth(viewportY: Int): Int {
        val pixels = toPixelMap()
        val y = height * viewportY / 24
        return (0 until width).count { x -> pixels[x, y].red < 0.5f }
    }
}
