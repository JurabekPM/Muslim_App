package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmDragMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ShomGesture
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ShomMotion

class ShomGestureTest {
    private val gesture = ShomGesture()

    private fun down(x: Float = 192f, y: Float = 705f) {
        assertTrue(gesture.begin(x, y, 387f, 786f, 1f))
    }

    @Test
    fun onlyATouchStartingInsideTheBottomPanelCanDismiss() {
        val top = 786f * .785f
        assertFalse(gesture.begin(192f, top - .1f, 387f, 786f, 1f))
        gesture.move(192f, 705f)
        assertFalse(gesture.release(192f, 705f))
        for (x in listOf(0f, 192f, 386f)) {
            down(x, top)
            assertTrue(gesture.release(x, top))
            assertFalse(gesture.release(x, top))
        }
    }

    @Test
    fun releaseUsesTheLastCoordinatesAndTheThresholdIsInclusive() {
        down()
        gesture.move(192f, 635f)
        assertTrue(gesture.armed)
        assertTrue(gesture.active)
        assertFalse(gesture.release(192f, 636f))
        assertEquals(69f, gesture.drag, 0f)

        down()
        gesture.move(192f, 636f)
        assertFalse(gesture.armed)
        assertTrue(gesture.release(192f, 635f))
        assertEquals(70f, gesture.drag, 0f)
        assertFalse(gesture.release(192f, 635f))
    }

    @Test
    fun panelTracksBeyondTheThresholdAndWaitsUntilRelease() {
        down()
        for (y in listOf(500f, 250f, 20f, 0f, -120f, 20f)) {
            gesture.move(192f, y)
            assertEquals(705f - y, gesture.drag, 0f)
            assertTrue(gesture.armed)
        }
        assertTrue(gesture.release(192f, 20f))
        assertEquals(685f, gesture.drag, 0f)
    }

    @Test
    fun draggingBackToOrPastTheOriginCannotBecomeATap() {
        for (y in listOf(680f, 705f, 755f)) {
            down()
            gesture.move(192f, 20f)
            gesture.move(192f, y)
            assertFalse(gesture.armed)
            assertEquals((705f - y).coerceAtLeast(0f), gesture.drag, 0f)
            assertFalse(gesture.release(192f, y))
        }
    }

    @Test
    fun hardDownwardReversalDisarmsEvenAboveTheThresholdAndUpwardMotionRearms() {
        for (resume in listOf(false, true)) {
            down()
            gesture.move(192f, 80f, 180L)
            assertTrue(gesture.armed)
            gesture.move(192f, 280f, 208L)
            gesture.move(192f, 550f, 235L)
            assertTrue(gesture.drag > 70f)
            assertFalse(gesture.armed)
            if (resume) {
                gesture.move(192f, 420f, 252L)
                assertTrue(gesture.armed)
                assertTrue(gesture.release(192f, 420f, 258L))
            } else {
                assertFalse(gesture.release(192f, 550f, 246L))
            }
        }
    }

    @Test
    fun holdingAfterFlickAndReleasingCannotSilentlyRearm() {
        down()
        gesture.move(192f, 120f, 240L)
        gesture.move(192f, 374f, 272L)
        assertFalse(gesture.armed)
        gesture.move(192f, 372f, 1100L)
        assertFalse(gesture.armed)
        assertFalse(gesture.release(192f, 372f, 1120L))
        assertEquals(0f, gesture.velocity, 0f)
    }

    @Test
    fun returningExactlyToTheOriginStillTransfersMomentumToTheSpring() {
        for (scale in listOf(.5f, 1f, 3f)) {
            assertTrue(gesture.begin(192f, 705f * scale, 387f, 786f * scale, scale))
            gesture.move(192f, 100f * scale, 350L)
            gesture.move(192f, 500f * scale, 390L)
            assertFalse(gesture.release(192f, 705f * scale, 410L))
            assertEquals(0f, gesture.displacement, 0f)
            assertTrue(gesture.velocity < -800f)
            fun sample(t: Float) = AlarmDragMotion.returnDrag(gesture.displacement, gesture.velocity, t)
            assertTrue(sample(.07f) < -25f)
            assertTrue(sample(.25f) > 10f)
            assertTrue(sample(.43f) < -3f)
            assertEquals(0f, sample(1.5f), 0f)
        }
    }

    @Test
    fun grabbingAReturningWaveKeepsItsPositionButRequiresANewSwipe() {
        for (origin in listOf(-26f, 35f, 145f)) {
            assertTrue(gesture.begin(192f, 705f, 387f, 786f, 1f, currentDrag = origin))
            assertEquals(origin, gesture.displacement, .001f)
            assertFalse(gesture.armed)
            gesture.move(192f, 688f)
            assertTrue(gesture.displacement > origin)
            assertFalse(gesture.release(192f, 688f))
            assertTrue(gesture.begin(192f, 705f, 387f, 786f, 1f, currentDrag = origin))
            assertTrue(gesture.release(192f, 635f))
        }
    }

    @Test
    fun downwardPullHasResistanceAndReleasesWithoutDismissing() {
        down()
        gesture.move(192f, 725f, 100L)
        val first = gesture.displacement
        assertTrue(first in -19f..-1f)
        gesture.move(192f, 780f, 200L)
        assertTrue(gesture.displacement in -32f..first)
        assertFalse(gesture.release(192f, 780f, 420L))
        assertEquals(0f, gesture.velocity, 0f)
        assertTrue(AlarmDragMotion.returnDrag(gesture.displacement, 0f, .19f) > 5f)
    }

    @Test
    fun sidewaysMovementAndInterruptedPointersNeverConfirm() {
        down()
        assertFalse(gesture.release(222f, 705f))
        down()
        gesture.move(240f, 20f)
        assertFalse(gesture.begin(100f, 720f, 387f, 786f, 1f))
        assertEquals(685f, gesture.drag, 0f)
        assertTrue(gesture.armed)
        gesture.cancel()
        assertFalse(gesture.armed)
        assertFalse(gesture.release(240f, 20f))
        assertEquals(685f, gesture.drag, 0f)
        down()
        assertEquals(0f, gesture.drag, 0f)
        assertFalse(gesture.release(Float.NaN, 705f))
        assertFalse(gesture.active)
    }

    @Test
    fun tapSlopUsesDensityOnceAndCountsDiagonalMotion() {
        fun start() = assertTrue(gesture.begin(540f, 2100f, 1080f, 2340f, 2.8125f))
        start()
        assertTrue(gesture.release(562.5f, 2100f))
        start()
        assertFalse(gesture.release(562.6f, 2100f))
        start()
        gesture.move(557f, 2117f)
        assertFalse(gesture.release(540f, 2100f))
    }

    @Test
    fun dragAndFocusScaleWithScreenDimensionsIndependentlyOfDensity() {
        assertTrue(gesture.begin(540f, 2115f, 1080f, 2358f, 2.8125f))
        assertEquals(193.5f, gesture.focus, 0f)
        gesture.move(-10f, 1908f)
        assertEquals(0f, gesture.focus, 0f)
        assertEquals(69f, gesture.drag, 0f)
        assertFalse(gesture.armed)
        gesture.move(1150f, 1905f)
        assertEquals(387f, gesture.focus, 0f)
        assertTrue(gesture.armed)
        assertTrue(gesture.release(1150f, 1905f))
    }

    @Test
    fun timerAndHeaderFadeAtTheirOwnDistances() {
        assertEquals(1f, ShomMotion.timerAlpha(0f, 0f), 0f)
        assertEquals(.5f, ShomMotion.timerAlpha(31f, 0f), 0f)
        assertEquals(0f, ShomMotion.timerAlpha(62f, 0f), 0f)
        assertEquals(1f, ShomMotion.headerAlpha(272f, 0f), 0f)
        assertEquals(.5f, ShomMotion.headerAlpha(324.5f, 0f), 0f)
        assertEquals(0f, ShomMotion.headerAlpha(377f, 0f), 0f)
        assertEquals(0f, ShomMotion.headerAlpha(0f, 1f), 0f)
        assertEquals(0f, ShomMotion.timerAlpha(0f, 1f), 0f)
    }

    @Test
    fun decayIsIndependentOfFrameRateAndRipplesSettle() {
        for (hz in listOf(30, 60, 120)) {
            var pressure = 1f
            repeat(hz / 10) {
                pressure = ShomMotion.pressure(pressure, false, 1f / hz)
            }
            assertEquals(ShomMotion.pressure(1f, false, .1f), pressure, .0001f)
        }
        assertTrue(ShomMotion.pressure(0f, true, .1f) > .8f)
        assertEquals(685f, AlarmDragMotion.returnDrag(685f, 0f, 0f), 0f)
        assertEquals(0f, AlarmDragMotion.returnDrag(685f, 0f, 1.5f), 0f)
        assertTrue(ShomMotion.swell(24f, .1f) > 0f)
        assertTrue(ShomMotion.swell(24f, .25f) < 0f)
        assertEquals(0f, ShomMotion.swell(24f, 1.5f), 0f)
    }

    @Test
    fun dismissalSlidesOutIn750msOrFadesIn150msWithReducedMotion() {
        for (reduced in listOf(false, true)) {
            val duration = if (reduced) 150L else 750L
            val middle = ShomMotion.exitProgress(duration / 2, reduced)
            assertEquals(.5f, middle, 0f)
            assertEquals(if (reduced) 0f else 515.5f, ShomMotion.exitShift(middle, reduced), 0f)
            assertEquals(if (reduced) .5f else 1f, ShomMotion.panelAlpha(middle, reduced), 0f)
            assertTrue(ShomMotion.exitProgress(duration - 1, reduced) < 1f)
            assertEquals(1f, ShomMotion.exitProgress(duration, reduced), 0f)
            assertEquals(1f, ShomMotion.exitProgress(duration + 50, reduced), 0f)
            assertEquals(0f, ShomMotion.panelAlpha(1f, reduced), 0f)
        }
        assertEquals(.15625f, ShomMotion.smooth(.25f), 0f)
    }
}
