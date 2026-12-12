package uz.turgunboyevjurabek.muslimapp

import android.os.SystemClock
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ShomAlarmFace
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ShomPalette
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ShomSession

class ShomAlarmFaceTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val face get() = compose.onNodeWithTag("shom-face")
    private val button get() = compose.onNodeWithContentDescription(context.getString(R.string.shom_stop))
    private val active = mutableStateOf(true)
    private val stops = AtomicInteger()
    private val finishes = AtomicInteger()

    private fun show(reduced: Boolean = false) {
        val deadline = SystemClock.elapsedRealtime() + 60_000L
        compose.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // Integer scaling makes 69 and 70 reference units distinct on the physical device.
                    val height = with(LocalDensity.current) { 1572f.toDp() }
                    Box(Modifier.width(320.dp).height(height).testTag("shom-face")) {
                        ShomAlarmFace(
                            title = context.getString(R.string.maghrib),
                            time = "16:53",
                            region = "Qo‘qon",
                            deadline = deadline,
                            active = active.value,
                            stop = { stops.incrementAndGet() },
                            finish = { finishes.incrementAndGet() },
                            reduced = reduced,
                        )
                    }
                }
            }
        }
        button.assertIsDisplayed().assertHasClickAction()
    }

    private fun TouchInjectionScope.at(y: Int) = Offset(center.x, height * y / 786f)

    private fun assertHolding(armed: Boolean) {
        val hint = if (armed) R.string.alarm_release else R.string.alarm_swipe_hint
        button.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, context.getString(hint)))
        assertEquals(0, stops.get())
        assertEquals(0, finishes.get())
    }

    private fun assertDismissed(stopCount: Int = 1) {
        compose.waitUntil(3_000) { finishes.get() > 0 }
        assertEquals(stopCount, stops.get())
        assertEquals(1, finishes.get())
    }

    @Test fun onlyTheLowerPanelRespondsAndRapidTapsDismissOnce() {
        show()
        face.performTouchInput {
            click(at(500))
            down(at(500))
            moveTo(at(705))
            up()
        }
        assertHolding(false)
        face.performTouchInput {
            click(at(705))
            click(at(705))
        }
        assertEquals(1, stops.get())
        assertDismissed()
    }

    @Test fun sixtyNineReturnsAndSeventyWaitsForRelease() {
        show()
        face.performTouchInput {
            down(at(705))
            moveTo(at(636))
            up()
            down(at(705))
            moveTo(at(635))
        }
        assertHolding(true)
        face.performTouchInput { up() }
        assertDismissed()
    }

    @Test fun holdingNearTheTopThenReversingCanAlwaysCancel() {
        show()
        for (end in listOf(680, 705)) {
            face.performTouchInput {
                down(at(705))
                moveTo(at(500))
                moveTo(at(250))
                moveTo(at(20))
            }
            if (end == 680) SystemClock.sleep(2_000)
            assertHolding(true)
            face.performTouchInput { moveTo(at(end)) }
            assertHolding(false)
            face.performTouchInput { up() }
            assertHolding(false)
        }
    }

    @Test fun quickDownwardFlickAboveThresholdDisarmsAndLeavesTapAvailable() {
        show()
        face.performTouchInput {
            down(at(705))
            moveTo(at(380))
        }
        assertHolding(true)
        face.performTouchInput {
            advanceEventTime(150)
            for (y in listOf(380, 430, 490, 550)) moveTo(at(y), 16)
            up()
        }
        assertHolding(false)
        face.performTouchInput { click(at(705)) }
        assertDismissed()
    }

    @Test fun downwardPullCompressesTheWaveThenReboundsAndSettles() {
        // AndroidView uses uptime. Step its session directly to control the frames.
        val session = ShomSession(0L) { stops.incrementAndGet() }
        session.size = IntSize(387, 786)
        val start = SystemClock.uptimeMillis() - 48L
        fun send(action: Int, time: Long, y: Float) {
            val event = MotionEvent.obtain(start, start + time, action, 193f, y, 0)
            try {
                assertTrue(session.touch(event, 1f, 0) { session.confirm() })
            } finally {
                event.recycle()
            }
        }
        send(MotionEvent.ACTION_DOWN, 0, 665f)
        send(MotionEvent.ACTION_MOVE, 16, 700f)
        send(MotionEvent.ACTION_MOVE, 32, 740f)
        assertTrue(session.drag < -1f)
        send(MotionEvent.ACTION_UP, 48, 740f)
        val released = SystemClock.uptimeMillis()
        var peak = 0f
        for (frame in 1..125) {
            session.tick(released + frame * 16L, reduced = false)
            peak = maxOf(peak, session.drag)
        }
        assertTrue("Wave must cross its resting position", peak > 1f)
        assertEquals(0f, session.drag, .1f)
        assertTrue(!session.armed && !session.closing)
        assertEquals(0, stops.get())
    }

    @Test fun horizontalMotionAdditionalPointerAndSystemCancellationDoNotDismiss() {
        show()
        face.performTouchInput {
            down(at(705))
            moveTo(at(705) + Offset(30.dp.toPx(), 0f))
            up()
            down(0, at(705))
            moveTo(0, at(680))
            down(1, at(705) + Offset(40f, 0f))
            moveTo(1, at(20))
            up(1)
            up(0)
            down(0, at(705))
            moveTo(0, at(560))
            down(1, at(705) + Offset(40f, 0f))
            up(0)
            up(1)
        }
        assertHolding(false)
        face.performTouchInput {
            down(at(705))
            moveTo(at(20))
            cancel()
        }
        assertHolding(false)
        face.performTouchInput { click(at(705)) }
        assertDismissed()
    }

    @Test fun expiryWhileDraggingWaitsForTheFingerWithoutStoppingAgain() {
        show()
        face.performTouchInput {
            down(at(705))
            moveTo(at(500))
        }
        assertHolding(true)
        compose.runOnIdle { active.value = false }
        compose.waitForIdle()
        SystemClock.sleep(900)
        assertEquals(0, finishes.get())
        face.performTouchInput {
            moveTo(at(20))
            up()
        }
        assertDismissed(stopCount = 0)
    }

    @Test fun reducedMotionSupportsTheScreenReaderAction() {
        show(reduced = true)
        button.performSemanticsAction(SemanticsActions.OnClick)
        assertDismissed()
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun allPalettesPaintBothBottomCornersOnSmallAndTallScreensWithLargeText() {
        val sample = mutableStateOf(ShomPalette.Sunset to true)
        val deadline = SystemClock.elapsedRealtime() + 60_000L
        compose.setContent {
            val (palette, compact) = sample.value
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.6f)) {
                MuslimAppTheme(darkTheme = true) {
                    val size = if (compact) Modifier.width(320.dp).height(520.dp) else Modifier.fillMaxSize()
                    key(palette, compact) {
                        Box(size.testTag("shom-face")) {
                            ShomAlarmFace(
                                title = context.getString(R.string.fajr),
                                time = "05:57",
                                region = "Qoraqalpog‘iston Respublikasi",
                                deadline = deadline,
                                active = true,
                                stop = {},
                                finish = {},
                                palette = palette,
                                reduced = true,
                            )
                        }
                    }
                }
            }
        }
        for (compact in listOf(true, false)) {
            val colors = mutableSetOf<Color>()
            for (palette in ShomPalette.entries) {
                compose.runOnIdle { sample.value = palette to compact }
                button.assertIsDisplayed().assertHasClickAction()
                val image = face.captureToImage()
                val pixels = image.toPixelMap()
                colors.add(pixels[image.width / 20, image.height * 94 / 100])
                for (x in listOf(2, image.width - 3)) {
                    val pixel = pixels[x, image.height - 3]
                    assertTrue("Unpainted edge at $x for $palette", pixel.alpha > .95f && pixel.green < .6f)
                }
            }
            assertEquals(ShomPalette.entries.size, colors.size)
        }
    }
}
