package uz.turgunboyevjurabek.muslimapp

import org.junit.Assert.assertEquals
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.AlarmSurface
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.alarmSurface
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.onTransition

class AlarmSurfaceTest {
    @Test fun homeDoesNotStealFocusButTurningOffRestoresOnlyAMissingLockWindow() {
        val hidden = alarmSurface("a", "a", 18_000, interactive = true, locked = true)
        assertEquals(AlarmSurface.None, hidden.onTransition(screenChanged = false, lockVisible = false))
        val off = alarmSurface("a", "a", 16_000, interactive = false, locked = true)
        assertEquals(AlarmSurface.Lock, off.onTransition(screenChanged = true, lockVisible = false))
        assertEquals(AlarmSurface.None, off.onTransition(screenChanged = true, lockVisible = true))
    }

    @Test fun unlockOrStopWhileWaitingForSystemCancelsTheFullScreenRetry() {
        val unlocked = alarmSurface("a", "a", 1_000, interactive = true, locked = false)
        assertEquals(AlarmSurface.Card, unlocked.onTransition(screenChanged = true, lockVisible = true))
        assertEquals(AlarmSurface.Card, unlocked.onTransition(screenChanged = false, lockVisible = false))
        val stopped = alarmSurface(null, "a", 500, interactive = false, locked = true)
        assertEquals(AlarmSurface.None, stopped.onTransition(screenChanged = true, lockVisible = false))
    }

    @Test fun homeThenScreenOffRestoresLockBeforeKeyguardCatchesUp() {
        assertEquals(AlarmSurface.Card, alarmSurface("a", "a", 45_000, interactive = true, locked = false))
        assertEquals(AlarmSurface.Lock, alarmSurface("a", "a", 40_000, interactive = false, locked = false))
        assertEquals(AlarmSurface.Lock, alarmSurface("a", "a", 39_000, interactive = false, locked = true))
        assertEquals(AlarmSurface.Lock, alarmSurface("a", "a", 38_000, interactive = true, locked = true))
        assertEquals(AlarmSurface.Card, alarmSurface("a", "a", 37_000, interactive = true, locked = false))
    }

    @Test fun pendingCallbacksCannotReviveStoppedExpiredOrReplacedAlarms() {
        for (interactive in listOf(true, false)) for (locked in listOf(true, false)) {
            assertEquals(AlarmSurface.None, alarmSurface("a", "a", 0, interactive, locked))
            assertEquals(AlarmSurface.None, alarmSurface("a", "a", -1, interactive, locked))
            assertEquals(AlarmSurface.None, alarmSurface(null, "a", 100, interactive, locked))
            assertEquals(AlarmSurface.None, alarmSurface("b", "a", 100, interactive, locked))
            assertEquals(AlarmSurface.None, alarmSurface(null, null, 100, interactive, locked))
        }
    }
}
