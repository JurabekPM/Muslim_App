package uz.turgunboyevjurabek.muslimapp

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.edit
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerReminderScreen

class PrayerReminderScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun switchingLockStylePersistsOnlyTheChosenStyle() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as MyApplication
        val prefs = app.getSharedPreferences("prayer_reminders", Context.MODE_PRIVATE)
        val initial = app.reminders.settings.value
        val hadStyle = prefs.contains("use_shom")
        compose.setContent { MuslimAppTheme(darkTheme = false) { PrayerReminderScreen(app.reminders) { } } }
        // In Uzbek, both the prayer and the new style have the label Shom.
        val classic = compose.onNode(isSelectable() and hasText(app.getString(R.string.alarm_style_classic)))
        val shom = compose.onNode(isSelectable() and hasText(app.getString(R.string.alarm_style_shom)))
        try {
            val original = if (initial.useShom) shom else classic
            val other = if (initial.useShom) classic else shom
            original.performScrollTo().assertIsSelected()
            val scheduledAlarm = prefs.getString("alarm_uri", null)
            other.assertIsNotSelected().performClick().assertIsSelected()
            original.assertIsNotSelected()
            assertEquals(initial.copy(useShom = !initial.useShom), app.reminders.settings.value)
            assertEquals(!initial.useShom, prefs.getBoolean("use_shom", initial.useShom))
            assertEquals(scheduledAlarm, prefs.getString("alarm_uri", null))
            original.performClick().assertIsSelected()
            assertEquals(initial, app.reminders.settings.value)
            assertEquals(initial.useShom, prefs.getBoolean("use_shom", !initial.useShom))
            assertEquals(scheduledAlarm, prefs.getString("alarm_uri", null))
        } finally {
            compose.runOnIdle { app.reminders.setShomLockScreen(initial.useShom) }
            if (!hadStyle) prefs.edit { remove("use_shom") }
        }
    }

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
