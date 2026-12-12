package uz.turgunboyevjurabek.muslimapp

import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toPixelMap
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
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.time.LocalDateTime
import kotlin.math.abs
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
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AlarmFace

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

    @Test fun lightClassicSharesUnsavedColorWithWaveAcrossRecreation() {
        val tester = show(wave = false)
        control("alarm-style-classic").assertIsSelected()
        control("alarm-color-sunset").assertIsSelected()
        photo("classic")
        control("alarm-color-jade").performClick().assertIsSelected()
        control("alarm-style-wave").performClick()
        control("alarm-color-jade").assertIsSelected()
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

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun lockAndFloatingCardRenderMatchingGlassForEveryColor() {
        val selection = mutableStateOf(WaveColor.Sunset)
        val deadline = SystemClock.elapsedRealtime() + 60_000
        compose.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                    AlarmFace("Shom", "16:53", "Samarqand", deadline, selection.value, finish = {}, stop = {})
                    AlarmCard("Shom", "16:53", "Samarqand", deadline, selection.value, stop = {})
                }
            }
        }
        fun sample(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage().let {
            it.toPixelMap()[it.width / 12, it.height / 2]
        }
        for (choice in WaveColor.entries) {
            compose.runOnIdle { selection.value = choice }
            val lock = sample("classic-stop-glass")
            val overlay = sample("alarm-card-stop")
            val delta = abs(lock.red - overlay.red) + abs(lock.green - overlay.green) + abs(lock.blue - overlay.blue)
            assertTrue("$choice lock $lock differs from floating card $overlay", delta < .09f)
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 26)
    fun classicPreviewRecolorsTheStopButtonBeforeSaving() {
        show(wave = false)
        val samples = WaveColor.entries.associateWith { color ->
            control("alarm-color-${color.key}").performClick().assertIsSelected()
            val glass = compose.onNodeWithTag("classic-stop-glass", useUnmergedTree = true).captureToImage()
            // Sample the glass between the left rim and the stop label, away from the moving highlights.
            glass.toPixelMap()[glass.width / 7, glass.height / 2]
        }
        for ((first, a) in samples) for ((second, b) in samples) {
            if (first.ordinal < second.ordinal) {
                val difference = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)
                assertTrue("$first and $second look identical in Classic: $a vs $b", difference > .15f)
            }
        }
        assertTrue(saves.isEmpty())
    }
}
