package uz.turgunboyevjurabek.muslimapp.feature.data.reminder

internal enum class AlarmSurface { None, Card, Lock }

// Do not force the alarm back over Home or the unlock prompt on an activity pause alone.
// A real screen transition can restore it, but only until the original window resumes.
internal fun AlarmSurface.onTransition(screenChanged: Boolean, lockVisible: Boolean): AlarmSurface =
    if (this == AlarmSurface.Lock && (!screenChanged || lockVisible)) AlarmSurface.None else this

/** Re-read the device state after a transition. A late unlock must win over a queued lock request. */
internal fun alarmSurface(
    currentToken: String?,
    requestToken: String?,
    remainingMs: Long,
    interactive: Boolean,
    locked: Boolean,
): AlarmSurface = when {
    requestToken == null || requestToken != currentToken || remainingMs <= 0 -> AlarmSurface.None
    !interactive || locked -> AlarmSurface.Lock
    else -> AlarmSurface.Card
}
