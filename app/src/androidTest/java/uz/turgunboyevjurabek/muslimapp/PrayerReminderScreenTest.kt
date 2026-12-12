package uz.turgunboyevjurabek.muslimapp

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.core.content.edit
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.MyApplication
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.PrayerAlarmService
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmStyleScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.PrayerReminderScreen

class PrayerReminderScreenTest {
    @get:Rule val compose = createComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as MyApplication
    private val classic get() = compose.onNodeWithTag("alarm-style-classic")
    private val wave get() = compose.onNodeWithTag("alarm-style-wave")
    private val preview get() = compose.onNodeWithTag("alarm-style-preview")
    private fun color(value: WaveColor) = compose.onNodeWithTag("alarm-color-${value.key}")

    private fun showSettings(dark: Boolean) {
        compose.setContent {
            MuslimAppTheme(darkTheme = dark) {
                var editing by remember { mutableStateOf(false) }
                if (editing) AlarmStyleScreen(app.reminders) { editing = false }
                else PrayerReminderScreen(app.reminders, onOpenStyle = { editing = true }) { }
            }
        }
    }

    private fun openStyle() {
        compose.onNodeWithTag("alarm-style-row").performScrollTo().assertIsDisplayed().performClick()
        preview.assertIsDisplayed()
    }

    private fun checkStyles(dark: Boolean, verify: (ReminderSettings, SharedPreferences) -> Unit) {
        val prefs = app.getSharedPreferences("prayer_reminders", Context.MODE_PRIVATE)
        val initial = app.reminders.settings.value
        val hadStyle = prefs.contains("use_shom")
        val originalColor = prefs.getString("wave_color", null)
        val deadline = PrayerAlarmService.deadline.value
        try {
            showSettings(dark)
            openStyle()
            val original = if (initial.useShom) wave else classic
            original.assertIsSelected()
            verify(initial, prefs)
            assertEquals(deadline, PrayerAlarmService.deadline.value)
        } finally {
            compose.runOnIdle { app.reminders.update(initial) }
            prefs.edit {
                if (!hadStyle) remove("use_shom")
                putString("wave_color", originalColor)
            }
        }
    }

    @Test fun previewIsSilentAndBackDiscardsEditsInDarkTheme() = checkStyles(dark = true) { initial, prefs ->
        val stored = prefs.getString("wave_color", null)
        classic.performClick().assertIsSelected()
        color(initial.waveColor).assertIsSelected()
        wave.performClick().assertIsSelected()
        classic.assertIsNotSelected()
        color(initial.waveColor).assertIsSelected()
        WaveColor.entries.forEach { color(it).performClick().assertIsSelected() }
        if (initial.waveColor == WaveColor.Lilac) color(WaveColor.Jade).performClick()
        preview.performTouchInput { click(Offset(center.x, height * .89f)) }
        compose.waitUntil(3_000) {
            compose.onAllNodesWithTag("alarm-style-replay").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("alarm-style-replay").assertIsDisplayed().performClick().assertDoesNotExist()
        wave.assertIsSelected()
        compose.onNodeWithTag("alarm-style-back").performClick()
        preview.assertDoesNotExist()
        assertEquals(initial, app.reminders.settings.value)
        assertEquals(stored, prefs.getString("wave_color", null))
        openStyle()
        (if (initial.useShom) wave else classic).assertIsSelected()
        wave.performClick()
        color(initial.waveColor).assertIsSelected()
    }

    @Test fun savingClassicUpdatesSharedColorWithoutReschedulingAlarm() = checkStyles(dark = false) { initial, prefs ->
        val originalColor = prefs.getString("wave_color", null)
        val chosen = if (initial.waveColor == WaveColor.Jade) WaveColor.Lilac else WaveColor.Jade
        val save = compose.onNodeWithTag("alarm-style-save")
        val scheduledAlarm = prefs.getString("alarm_uri", null)
        wave.performClick()
        color(chosen).performClick().assertIsSelected()
        assertEquals(initial, app.reminders.settings.value)
        assertEquals(originalColor, prefs.getString("wave_color", null))
        save.performClick()
        preview.assertDoesNotExist()
        assertEquals(initial.copy(useShom = true, waveColor = chosen), app.reminders.settings.value)
        assertEquals(true, prefs.getBoolean("use_shom", false))
        assertEquals(chosen.key, prefs.getString("wave_color", null))
        assertEquals(scheduledAlarm, prefs.getString("alarm_uri", null))

        openStyle()
        wave.assertIsSelected()
        color(chosen).assertIsSelected()
        classic.performClick().assertIsSelected()
        color(chosen).assertIsSelected()
        color(WaveColor.Amber).performClick().assertIsSelected()
        save.performClick()
        preview.assertDoesNotExist()
        val summary = app.getString(R.string.alarm_style_summary, app.getString(R.string.alarm_style_classic),
            app.getString(R.string.alarm_color_amber))
        compose.onNodeWithTag("alarm-style-row").assertTextContains(summary)
        assertEquals(initial.copy(useShom = false, waveColor = WaveColor.Amber), app.reminders.settings.value)
        assertEquals(false, prefs.getBoolean("use_shom", true))
        assertEquals(WaveColor.Amber.key, prefs.getString("wave_color", null))
        assertEquals(scheduledAlarm, prefs.getString("alarm_uri", null))
        openStyle()
        classic.assertIsSelected()
        color(WaveColor.Amber).assertIsSelected()
        wave.performClick()
        color(WaveColor.Amber).assertIsSelected()
    }

    @Test fun fivePrayersAndIndependentSoundSwitchInDarkTheme() {
        val initial = app.reminders.settings.value
        showSettings(dark = true)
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
