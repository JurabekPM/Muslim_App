package uz.turgunboyevjurabek.muslimapp

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderStatus
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.Regions
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderEvent
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderPrayer
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.scheduleZone
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmStyleEditor

class AlarmStyleLayoutTest {
    @get:Rule val compose = createComposeRule()
    private val saves = mutableListOf<Pair<Boolean, WaveColor>>()
    private val sample = ReminderStatus(
        region = Regions("Samarqand shahri", "samarqand-shahri"),
        times = null,
        next = ReminderEvent(ReminderPrayer.Maghrib,
            LocalDateTime.of(2026, 12, 12, 16, 53).atZone(scheduleZone).toInstant()),
        allowed = true,
        exact = true,
    )

    private fun show(wave: Boolean): StateRestorationTester {
        val tester = StateRestorationTester(compose)
        tester.setContent {
            MuslimAppTheme(darkTheme = wave) {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    Surface(Modifier.fillMaxSize().testTag("editor"), color = MaterialTheme.colorScheme.background) {
                        AlarmStyleEditor(ReminderSettings(useShom = wave), sample, onBack = {},
                            onSave = { selected, color -> saves.add(selected to color) })
                    }
                }
            }
        }
        compose.onNodeWithTag("alarm-style-preview").assertIsDisplayed()
        compose.onNodeWithTag("alarm-style-back").assertIsDisplayed().assertHasClickAction()
        return tester
    }

    private fun control(tag: String) = compose.onNodeWithTag(tag).also {
        it.performScrollTo().assertIsDisplayed().assertHasClickAction()
        val node = it.fetchSemanticsNode()
        val bounds = node.boundsInRoot
        assertTrue("$tag clipped: $bounds vs ${node.size}",
            bounds.width >= node.size.width - 1 && bounds.height >= node.size.height - 1)
    }

    private fun photo(name: String) {
        if (InstrumentationRegistry.getArguments().getString("stylePhotos") != "true") return
        if (Build.VERSION.SDK_INT < 26) return
        val bitmap = compose.onNodeWithTag("editor").captureToImage().asAndroidBitmap()
        assertTrue("Use portrait orientation for stylePhotos", bitmap.height > bitmap.width)
        val cache = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        File(cache, "style-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun lightClassicKeepsUnsavedWaveDraftAcrossRecreation() {
        val tester = show(wave = false)
        control("alarm-style-classic").assertIsSelected()
        compose.onNodeWithTag("alarm-color-sunset").assertDoesNotExist()
        photo("classic")
        control("alarm-style-wave").performClick()
        control("alarm-color-jade").performClick()
        tester.emulateSavedInstanceStateRestore()
        control("alarm-style-wave").assertIsSelected()
        control("alarm-color-jade").assertIsSelected()
        assertTrue(saves.isEmpty())
        control("alarm-style-save").performClick()
        assertEquals(listOf(true to WaveColor.Jade), saves)
    }

    @Test fun darkWaveShowsDefaultColorAndAllControlsFit() {
        show(wave = true)
        control("alarm-style-wave").assertIsSelected()
        control("alarm-color-sunset").assertIsSelected()
        photo("wave")
        control("alarm-style-classic")
        WaveColor.entries.forEach { control("alarm-color-${it.key}") }
        control("alarm-style-save")
        assertTrue(saves.isEmpty())
    }
}
