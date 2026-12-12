package uz.turgunboyevjurabek.muslimapp

import android.os.SystemClock
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmFace

class AlarmFaceTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val stop get() = compose.onNodeWithText(context.getString(R.string.alarm_stop))
    private val glassBounds get() = compose.onNodeWithTag("classic-stop-glass", useUnmergedTree = true)
        .fetchSemanticsNode().boundsInRoot
    private var stops = 0
    private var finishes = 0

    private fun showAlarm(name: String = context.getString(R.string.maghrib)) {
        val deadline = SystemClock.elapsedRealtime() + 60_000L
        compose.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.width(320.dp).fillMaxHeight()) {
                    AlarmFace(name, "16:53", "Qo‘qon", deadline, finish = { finishes++ }) { stops++ }
                }
            }
        }
    }

    @Test fun narrowScreenKeepsPrayerAboveTimeAndIgnoresRepeatedTaps() {
        val name = context.getString(R.string.fajr)
        showAlarm(name)
        val title = compose.onNodeWithText(name).assertIsDisplayed().getUnclippedBoundsInRoot()
        val time = compose.onNodeWithText("16:53").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(title.bottom <= time.top)
        assertEquals((title.left + title.right).value / 2, (time.left + time.right).value / 2, 2f)
        stop.assertIsDisplayed().assertHasClickAction().performTouchInput { click(); click() }
        compose.mainClock.advanceTimeBy(960)
        compose.runOnIdle {
            assertEquals(1, stops)
            assertEquals(1, finishes)
        }
    }

    @Test fun swipeMorphsToCircleThenStopsOnReleaseBeforeExitFinishes() {
        showAlarm()
        val original = glassBounds
        assertTrue(original.width > original.height * 2f)
        compose.mainClock.autoAdvance = false
        // Keep the pointer in root coordinates as the glass moves away from its hit area.
        compose.onRoot().performTouchInput {
            down(original.center)
            moveTo(original.center - Offset(0f, 135.dp.toPx()))
        }
        compose.mainClock.advanceTimeBy(240)
        val held = glassBounds
        assertTrue(held.center.y < original.center.y)
        assertEquals(original.center.x, held.center.x, 2f)
        assertTrue(held.width < original.width * .6f)
        assertEquals(held.height, held.width, held.height * .12f)
        compose.runOnIdle {
            assertEquals(0, stops)
            assertEquals(0, finishes)
        }
        compose.onRoot().performTouchInput { up() }
        compose.runOnIdle {
            assertEquals(1, stops)
            assertEquals(0, finishes)
        }
        compose.mainClock.advanceTimeBy(960)
        compose.runOnIdle {
            assertEquals(1, stops)
            assertEquals(1, finishes)
        }
    }

    @Test fun shortAndSidewaysDragsReturnToRestBeforeSwipeUpStopsOnce() {
        showAlarm()
        val original = stop.assertIsDisplayed().getUnclippedBoundsInRoot()
        stop.performTouchInput { swipe(center, center - Offset(0f, 32.dp.toPx())) }
        assertEquals(original, stop.getUnclippedBoundsInRoot())
        stop.performTouchInput { swipe(center, center + Offset(76.dp.toPx(), 0f)) }
        compose.runOnIdle { assertEquals(0, stops) }
        stop.performTouchInput { swipe(center, center - Offset(0f, 135.dp.toPx())) }
        compose.runOnIdle { assertEquals(1, stops) }
    }

    @Test fun pullingDownReboundsPastRestAndSettlesWithoutStopping() {
        showAlarm()
        val original = glassBounds
        val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput {
            down(original.center)
            moveTo(original.center + Offset(0f, 36.dp.toPx()))
        }
        compose.mainClock.advanceTimeBy(64)
        assertTrue(glassBounds.center.y > original.center.y + 1f)
        compose.onRoot().performTouchInput { up() }
        if (scale > 0f) {
            // Sample the crossing over several frames to allow for different motion scales.
            val interval = (32 * scale).toLong().coerceAtLeast(16L)
            val bounced = (1..16).any {
                compose.mainClock.advanceTimeBy(interval)
                glassBounds.center.y < original.center.y - 1f
            }
            assertTrue("Glass must spring above its starting position", bounced)
        }
        compose.mainClock.autoAdvance = true
        assertEquals(original, glassBounds)
        compose.runOnIdle {
            assertEquals(0, stops)
            assertEquals(0, finishes)
        }
    }

    @Test fun flickingDownToTheExactOriginKeepsMomentum() {
        val scale = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        showAlarm()
        val original = glassBounds
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput {
            down(original.center)
            moveTo(original.center - Offset(0f, 140.dp.toPx()), 200)
            moveTo(original.center - Offset(0f, 70.dp.toPx()), 24)
            moveTo(original.center, 24)
            up()
        }
        if (scale > 0f) {
            compose.mainClock.advanceTimeBy(80)
            assertTrue(glassBounds.center.y > original.center.y + 1f)
        }
        compose.mainClock.autoAdvance = true
        assertEquals(original, glassBounds)
        compose.runOnIdle { assertEquals(0, stops) }
    }

    @Test fun fastDownwardReversalCancelsEvenAboveThresholdAndNextTapWorks() {
        showAlarm()
        val original = glassBounds
        compose.onRoot().performTouchInput {
            down(original.center)
            moveTo(original.center - Offset(0f, 225.dp.toPx()))
        }
        assertTrue(glassBounds.width < original.width)
        compose.onRoot().performTouchInput {
            advanceEventTime(150)
            for (distance in listOf(225, 185, 145, 105)) {
                moveTo(original.center - Offset(0f, distance.dp.toPx()), 16)
            }
            up()
        }
        assertEquals(original, glassBounds)
        compose.runOnIdle {
            assertEquals(0, stops)
            assertEquals(0, finishes)
        }
        stop.performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, stops) }
    }

    @Test fun cancellingOrReversingAnArmedDragRestoresTheGlassWithoutStopping() {
        showAlarm()
        val original = glassBounds
        for (cancelGesture in listOf(true, false)) {
            compose.onRoot().performTouchInput {
                down(original.center)
                moveTo(original.center - Offset(0f, 135.dp.toPx()))
            }
            assertTrue(glassBounds.width < original.width)
            compose.onRoot().performTouchInput {
                if (cancelGesture) cancel() else {
                    moveTo(original.center - Offset(0f, 15.dp.toPx()))
                    up()
                }
            }
            assertEquals(original, glassBounds)
            compose.runOnIdle {
                assertEquals(0, stops)
                assertEquals(0, finishes)
            }
        }
        stop.assertIsDisplayed().performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, stops) }
    }
}
