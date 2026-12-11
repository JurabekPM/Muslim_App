package uz.turgunboyevjurabek.muslimapp

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerReminderScreen

class PrayerReminderScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fivePrayersAndIndependentSoundSwitchInDarkTheme() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as MyApplication
        val initial = app.reminders.settings.value
        compose.setContent { MuslimAppTheme(darkTheme = true) { PrayerReminderScreen(app.reminders) { } } }
        try {
            compose.onAllNodes(isToggleable()).assertCountEquals(8)
            compose.onNodeWithText(app.getString(R.string.sunrise)).assertDoesNotExist()
            val sound = compose.onNode(isToggleable() and hasText(app.getString(R.string.reminder_sound)))
            sound.performScrollTo().performClick()
            compose.runOnIdle {
                assertEquals(initial.copy(sound = !initial.sound), app.reminders.settings.value)
            }
        } finally {
            compose.runOnIdle { app.reminders.update(initial) }
        }
    }
}
