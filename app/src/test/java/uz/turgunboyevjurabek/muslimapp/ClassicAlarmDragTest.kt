package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmDragMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.ClassicAlarmDrag

class ClassicAlarmDragTest {
    @Test fun slowReturnStaysContinuousAcrossReleaseAndDiagonalOnPhonesAndTablets() {
        for (width in listOf(280, 320, 387, 480, 500)) {
            for (density in listOf(1f, 2f, 2.8125f, 3.5f)) {
                val pixels = (width * density).toInt()
                val threshold = pixels * .225f
                for (drift in listOf(-.91f, -.5f, 0f, .12f, .75f)) {
                    val drag = ClassicAlarmDrag(pixels, 8f * density, 0f)
                    drag.move(0f, -2f * threshold, false)
                    assertTrue(drag.armed)
                    for (frame in 799 downTo 0) {
                        val height = frame / 400f
                        val before = drag.lift
                        drag.move(threshold * drift, -threshold * height, false)
                        assertTrue(before - drag.lift in 0f..0.00251f)
                        if (frame <= 400) assertEquals(height, drag.lift, .00001f)
                        assertEquals(frame >= 400, drag.armed)
                    }
                }
            }
        }
    }

    @Test fun slippingSidewaysDoesNotDropTheGlassOrAllowAnAccidentalRelease() {
        val drag = ClassicAlarmDrag(320, 8f, 0f)
        drag.move(2f, -72f, false)
        assertTrue(drag.armed)
        drag.move(100f, -72f, false)
        assertFalse(drag.armed)
        assertEquals(1f, drag.lift, 0f)
        drag.move(2f, -72f, true)
        assertFalse(drag.armed)
        drag.move(2f, -99f, false)
        assertTrue(drag.armed)
    }

    @Test fun sidewaysStartCannotBecomeATapOrAnUpwardDismissal() {
        val drag = ClassicAlarmDrag(320, 8f, 0f)
        drag.move(4f, -6f, false)
        assertFalse(drag.dragging)
        drag.move(10f, -6f, false)
        drag.move(0f, -150f, false)
        assertTrue(drag.dragging)
        assertFalse(drag.vertical)
        assertFalse(drag.armed)
        assertEquals(0f, drag.lift, 0f)
    }

    @Test fun catchingASpringNeverInheritsConfirmationOrReversesItsTravel() {
        for (position in listOf(-30f, 0f, 60f, 180f, 400f)) {
            for (frame in 0..90) {
                val origin = AlarmDragMotion.returnDrag(position, -860f, frame / 60f) / 70f
                val drag = ClassicAlarmDrag(320, 8f, origin)
                assertEquals(origin, drag.lift, 0f)
                drag.move(0f, -10f, false)
                assertTrue(drag.lift >= origin)
                assertFalse(drag.armed)
                for (y in 11..180) {
                    val previous = drag.lift
                    drag.move(0f, -y.toFloat(), false)
                    assertTrue(drag.lift >= previous)
                    assertEquals(y >= 72, drag.armed)
                }
                for (y in -179..180) {
                    val previous = drag.lift
                    drag.move(0f, y.toFloat(), false)
                    assertTrue(drag.lift <= previous)
                    if (y == 0) assertEquals(origin, drag.lift, .00001f)
                }
                assertFalse(drag.armed)
            }
        }
    }
}
