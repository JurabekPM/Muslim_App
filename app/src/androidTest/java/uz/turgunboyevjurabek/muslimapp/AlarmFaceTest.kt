package uz.turgunboyevjurabek.muslimapp

import android.os.SystemClock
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
import androidx.compose.ui.test.onNodeWithText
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
    private var stops = 0

    private fun showAlarm(name: String = context.getString(R.string.maghrib)) {
        val deadline = SystemClock.elapsedRealtime() + 60_000L
        compose.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.width(320.dp).fillMaxHeight()) {
                    AlarmFace(name, "16:53", "Qo‘qon", deadline) { stops++ }
                }
            }
        }
    }

    @Test fun narrowScreenKeepsPrayerAboveTimeAndAllowsOneTap() {
        val name = context.getString(R.string.fajr)
        showAlarm(name)
        val title = compose.onNodeWithText(name).assertIsDisplayed().getUnclippedBoundsInRoot()
        val time = compose.onNodeWithText("16:53").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(title.bottom <= time.top)
        assertEquals((title.left + title.right).value / 2, (time.left + time.right).value / 2, 2f)
        stop.assertIsDisplayed().assertHasClickAction().performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, stops) }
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

    @Test fun cancellingAnUpwardDragPastThresholdDoesNotStop() {
        showAlarm()
        stop.performTouchInput {
            down(center)
            moveTo(center - Offset(0f, 25.dp.toPx()))
            moveTo(center - Offset(0f, 135.dp.toPx()))
            cancel()
        }
        compose.runOnIdle { assertEquals(0, stops) }
        stop.assertIsDisplayed().performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, stops) }
    }
}
