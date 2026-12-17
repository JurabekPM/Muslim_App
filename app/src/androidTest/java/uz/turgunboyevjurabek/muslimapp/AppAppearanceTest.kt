package uz.turgunboyevjurabek.muslimapp

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalTime
import java.time.LocalDate
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFont
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppPalette
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppThemeMode
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeScheduleStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.PrayerAlignment
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.homePrayerDisplay
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.PrayerTimes
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.Regions
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import uz.turgunboyevjurabek.muslimapp.feature.domain.repository.ScheduleDay
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerMotionEnabled
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AppearanceReveal
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberAppearanceReveal
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ConfirmRegionSchedule
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaArtwork
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaPrayer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AppAppearanceScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.rememberHomePrayerPrism

class AppAppearanceTest {
    @get:Rule val compose = createComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun panoramaCountdownExpandsAndCollapsesInTheLivePreview() {
        compose.setContent { AppAppearanceScreen(AppAppearance(), "Qo‘qon", {}, {}) }
        choose(R.string.appearance_card).assertIsSelected()
        compose.onNodeWithTag("prayer-artwork-Noon", useUnmergedTree = true).assertIsDisplayed()
        choose(R.string.appearance_panorama).performClick().assertIsSelected()
        compose.onNodeWithTag("prayer-artwork-Noon", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

        val timer = compose.onNodeWithTag("liquid-countdown").performScrollTo().assertIsDisplayed()
        val collapsedWidth = timer.fetchSemanticsNode().boundsInRoot.width
        assertFalse(timer.fetchSemanticsNode().config.contains(SemanticsProperties.StateDescription))

        timer.performClick().assertIsDisplayed()
        assertTrue(timer.fetchSemanticsNode().boundsInRoot.width > collapsedWidth)
        assertTrue(timer.fetchSemanticsNode().config.contains(SemanticsProperties.StateDescription))

        timer.performClick().assertIsDisplayed()
        assertEquals(collapsedWidth, timer.fetchSemanticsNode().boundsInRoot.width)
        assertFalse(timer.fetchSemanticsNode().config.contains(SemanticsProperties.StateDescription))
    }

    @Test fun draftKeepsAllChoicesAndApplyReturnsTheSelectedAppearance() {
        val initial = AppAppearance(mode = AppThemeMode.Light)
        var applied: AppAppearance? = null
        compose.setContent { AppAppearanceScreen(initial, "Qo‘qon", { applied = it }, {}) }

        choose(R.string.appearance_panorama).performClick().assertIsSelected()
        choose(R.string.appearance_right).performClick().assertIsSelected()
        choose(R.string.appearance_soft_card).performClick().assertIsSelected()
        choose(R.string.appearance_section_colors).performClick()
        choose(R.string.appearance_emerald).performClick().assertIsSelected()
        choose(R.string.appearance_section_text).performClick()
        choose(R.string.appearance_font_family).performClick()
        compose.onNodeWithText(app.getString(R.string.appearance_font_rubik)).performClick()
        choose(R.string.appearance_font_weight).performClick()
        compose.onNodeWithText(app.getString(R.string.appearance_bold_weight)).performClick()
        assertEquals(null, applied)
        compose.onNodeWithTag("appearance-apply").performClick()
        assertEquals(
            AppAppearance(
                mode = AppThemeMode.Light, palette = AppPalette.Emerald, home = HomeStyle.Panorama,
                alignment = PrayerAlignment.End, schedule = HomeScheduleStyle.SoftCard,
                font = AppFont.Rubik, weight = AppFontWeight.Bold,
            ),
            applied,
        )
    }

    @Test fun existingLightDarkPreferenceMigratesAndNewChoicesPersist() {
        val scope = "app-appearance-instrumentation"
        val isolated = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String, mode: Int) = app.getSharedPreferences(scope, mode)
        }
        val prefs = isolated.getSharedPreferences(scope, Context.MODE_PRIVATE)
        prefs.edit().clear().putString("theme", "dark").putString("panorama", "Courtyard").commit()
        try {
            val previous = AppAppearance.load(isolated)
            assertEquals(AppAppearance(mode = AppThemeMode.Dark), previous)
            assertEquals(HomeScheduleStyle.Open, previous.scheduleStyle(tablet = false))
            assertEquals(HomeScheduleStyle.SoftCard, previous.scheduleStyle(tablet = true))

            val chosen = previous.copy(
                palette = AppPalette.Sunset, home = HomeStyle.Panorama,
                alignment = PrayerAlignment.Center, schedule = HomeScheduleStyle.Open,
                font = AppFont.Signal, weight = AppFontWeight.Black,
            )
            chosen.save(isolated)
            assertEquals(chosen, AppAppearance.load(isolated))
            prefs.edit().putString("home", "Sokin").putString("font", "RemovedFont").commit()
            assertEquals(chosen.copy(home = HomeStyle.Card, font = AppFont.Original), AppAppearance.load(isolated))
        } finally {
            prefs.edit().clear().commit()
        }
    }

    @Test fun displayModeIsAboveThePreviewAndSettingsAreGroupedWithoutApplying() {
        var applied: AppAppearance? = null
        compose.setContent { AppAppearanceScreen(AppAppearance(mode = AppThemeMode.Light), "Qo‘qon", { applied = it }, {}) }
        val mode = compose.onNodeWithText(app.getString(R.string.appearance_mode))
        val preview = compose.onNodeWithTag("appearance-home-preview")
        assertTrue(mode.fetchSemanticsNode().boundsInRoot.bottom < preview.fetchSemanticsNode().boundsInRoot.top)
        choose(R.string.theme_dark).performClick().assertIsSelected()
        compose.onNodeWithText(app.getString(R.string.appearance_preview)).assertDoesNotExist()
        compose.onNodeWithText(app.getString(R.string.appearance_font_family)).assertDoesNotExist()
        choose(R.string.appearance_section_colors).performClick().assertIsSelected()
        choose(R.string.appearance_emerald).assertIsDisplayed()
        compose.onNodeWithText(app.getString(R.string.appearance_card)).assertDoesNotExist()
        choose(R.string.appearance_section_text).performClick().assertIsSelected()
        choose(R.string.appearance_font_family).assertIsDisplayed()
        compose.onNodeWithText(app.getString(R.string.appearance_emerald)).assertDoesNotExist()
        preview.assertIsDisplayed()
        assertEquals(null, applied)
    }

    @Test fun appearanceRevealExposesTheNewColorAtTheCenterBeforeTheEdges() {
        assumeTrue(app.prayerMotionEnabled())
        val dark = mutableStateOf(false)
        lateinit var reveal: AppearanceReveal
        compose.setContent {
            reveal = rememberAppearanceReveal()
            Box(
                Modifier.size(220.dp).testTag("appearance-reveal-test").then(reveal.modifier())
                    .background(if (dark.value) Color.Black else Color.White),
            )
        }
        val canvas = compose.onNodeWithTag("appearance-reveal-test")
        assertTrue(canvas.captureToImage().toPixelMap()[5, 5].red > .9f)

        compose.mainClock.autoAdvance = false
        compose.runOnIdle { reveal.change(anchor = null, colorsChanged = true) { dark.value = true } }
        compose.mainClock.advanceTimeByFrame()
        compose.waitUntil(timeoutMillis = 2_000) { dark.value }
        compose.mainClock.advanceTimeBy(144)
        val during = canvas.captureToImage().toPixelMap()
        assertTrue("Inside the reveal", during[during.width / 2, during.height / 2].red < .1f)
        assertTrue("Outside the reveal", during[5, 5].red > .9f)
        compose.mainClock.advanceTimeBy(480)
        assertTrue(canvas.captureToImage().toPixelMap()[5, 5].red < .1f)
    }

    @Test fun compactHomePreviewKeepsLayoutChoicesVisibleAndDisclosesTheSchedule() {
        compose.setContent { AppAppearanceScreen(AppAppearance(), "Qo‘qon", {}, {}) }
        compose.onNodeWithText(app.getString(R.string.appearance_card)).assertIsDisplayed()
        val preview = compose.onNodeWithTag("appearance-schedule-preview")
        val toggle = compose.onNodeWithTag("appearance-schedule-preview-toggle")
        preview.assertDoesNotExist()
        toggle.performClick()
        preview.performScrollTo().assertIsDisplayed()
        toggle.performScrollTo().performClick()
        preview.assertDoesNotExist()
    }

    @Test fun largeCountdownFitsOnANarrowPhoneInEveryAlignmentAndTheme() {
        val appearance = mutableStateOf(AppAppearance(
            mode = AppThemeMode.Light,
            home = HomeStyle.Panorama,
            font = AppFont.NotoSerif,
            weight = AppFontWeight.Black,
        ))
        compose.setContent {
            val draft = appearance.value
            val density = Density(LocalDensity.current.density, 1.8f)
            CompositionLocalProvider(LocalDensity provides density) {
                MuslimAppTheme(darkTheme = draft.mode == AppThemeMode.Dark, appearance = draft) {
                    Box(Modifier.width(280.dp)) {
                        PanoramaPrayer("Peshin", "12:10", "Qo‘qon shahri", PrayerInterval(.43f, 719), "Asr")
                    }
                }
            }
        }
        val timer = compose.onNodeWithTag("liquid-countdown")
        timer.performClick()
        for (mode in listOf(AppThemeMode.Light, AppThemeMode.Dark)) {
            for (alignment in PrayerAlignment.entries) {
                compose.runOnIdle { appearance.value = appearance.value.copy(mode = mode, alignment = alignment) }
                timer.assertIsDisplayed()
                val layouts = mutableListOf<TextLayoutResult>()
                compose.onNodeWithTag("liquid-countdown-value", useUnmergedTree = true)
                    .assertIsDisplayed()
                    .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                assertFalse("$mode / $alignment clipped the countdown", layouts.single().hasVisualOverflow)
            }
        }
        timer.performClick()
    }

    @Test fun wideSettingsScrollWithoutMovingThePreview() {
        compose.setContent {
            val window = LocalWindowInfo.current
            val wideWindow = remember(window) {
                object : WindowInfo by window {
                    override val containerSize = IntSize(900, 620)
                }
            }
            CompositionLocalProvider(LocalWindowInfo provides wideWindow, LocalDensity provides Density(1f)) {
                Box(Modifier.size(900.dp, 620.dp)) {
                    AppAppearanceScreen(AppAppearance(home = HomeStyle.Panorama), "Qo‘qon", {}, {})
                }
            }
        }
        val sample = compose.onNodeWithTag("appearance-home-preview").assertIsDisplayed()
        val position = sample.fetchSemanticsNode().boundsInRoot
        choose(R.string.appearance_section_text).performClick()
        choose(R.string.appearance_font_weight).assertIsDisplayed()
        assertEquals(position, sample.assertIsDisplayed().fetchSemanticsNode().boundsInRoot)
    }

    @Test fun changingTabletOrientationKeepsTheSelectedSectionAndExpandedSchedule() {
        val size = mutableStateOf(IntSize(900, 620))
        compose.setContent {
            val window = LocalWindowInfo.current
            val windowSize = size.value
            val tabletWindow = remember(window, windowSize) {
                object : WindowInfo by window {
                    override val containerSize = windowSize
                }
            }
            CompositionLocalProvider(LocalWindowInfo provides tabletWindow, LocalDensity provides Density(1f)) {
                Box(Modifier.size(windowSize.width.dp, windowSize.height.dp)) {
                    AppAppearanceScreen(AppAppearance(), "Qo‘qon", {}, {})
                }
            }
        }

        compose.onNodeWithTag("appearance-schedule-preview-toggle").performScrollTo().performClick()
        choose(R.string.appearance_section_colors).performClick().assertIsSelected()

        compose.runOnIdle { size.value = IntSize(620, 900) }
        choose(R.string.appearance_section_colors).assertIsSelected()
        compose.onNodeWithTag("appearance-schedule-preview").performScrollTo().assertIsDisplayed()
    }

    @Test fun bothHomeViewsSwitchToTheSameArtworkAtThePrayerBoundary() {
        val day = Bugungi(times = PrayerTimes("06:00", "07:15", "12:10", "15:09", "16:54", "18:14"))
        val now = mutableStateOf(LocalTime.of(15, 8))
        compose.setContent {
            val display = day.homePrayerDisplay(now.value, currentDay = true)
            MuslimAppTheme {
                Column {
                    FeaturedPrayerCard(display.featured, display.interval, display.nextName)
                    PanoramaArtwork(display.featured.featuredPrayer, Modifier.fillMaxWidth().height(180.dp))
                }
            }
        }
        compose.onAllNodesWithTag("prayer-artwork-Noon", useUnmergedTree = true).assertCountEquals(2)
        compose.runOnIdle { now.value = LocalTime.of(15, 9) }
        compose.onAllNodesWithTag("prayer-artwork-Afternoon", useUnmergedTree = true).assertCountEquals(2)
        compose.onAllNodesWithTag("prayer-artwork-Noon", useUnmergedTree = true).assertCountEquals(0)
    }

    @Test fun homePrismLightsTheArtworkWithoutDrawingABoxAtItsEdges() {
        val day = Bugungi(times = PrayerTimes("06:00", "07:15", "12:10", "15:09", "16:54", "18:14"))
        val prayer = day.homePrayerDisplay(LocalTime.of(15, 10), currentDay = true).featured
        val panorama = mutableStateOf(false)
        val phase = mutableFloatStateOf(0f)
        compose.setContent {
            MuslimAppTheme(darkTheme = true) {
                Box(Modifier.width(310.dp).testTag("home-prism-artwork")) {
                    if (panorama.value) {
                        PanoramaArtwork(
                            prayer.featuredPrayer,
                            Modifier.fillMaxWidth().height(176.dp),
                            artworkPrism = phase,
                        )
                    } else {
                        FeaturedPrayerCard(prayer, null, null, artworkPrism = phase)
                    }
                }
            }
        }

        val artwork = compose.onNodeWithTag("home-prism-artwork")
        for (wide in listOf(false, true)) {
            compose.runOnIdle {
                panorama.value = wide
                phase.floatValue = 0f
            }
            val idle = artwork.captureToImage().toPixelMap()
            val samplePhases = listOf(.40f, .62f, .82f)
            var brightest = 0f
            for (samplePhase in samplePhases) {
                compose.runOnIdle { phase.floatValue = samplePhase }
                val current = artwork.captureToImage().toPixelMap()
                for (row in 1..19) {
                    for (column in 1..19) {
                        val x = (current.width - 1) * column / 20
                        val y = (current.height - 1) * row / 20
                        brightest = maxOf(brightest, abs(current[x, y].red - idle[x, y].red))
                    }
                }
                for (sample in 1..19) {
                    val x = (current.width - 1) * sample / 20
                    val y = (current.height - 1) * sample / 20
                    assertEquals(idle[x, 1].red, current[x, 1].red, .02f)
                    assertEquals(idle[x, current.height - 2].red, current[x, current.height - 2].red, .02f)
                    assertEquals(idle[1, y].red, current[1, y].red, .02f)
                    assertEquals(idle[current.width - 2, y].red, current[current.width - 2, y].red, .02f)
                }
            }
            assertTrue("The glow should be visible inside the artwork (panorama=$wide): $brightest", brightest > .04f)
        }
    }

    @Test fun homePrismWaitsForANewPrayerAndStopsAfterOnePass() {
        val day = Bugungi(times = PrayerTimes("06:00", "07:15", "12:10", "15:09", "16:54", "18:14"))
        val date = LocalDate.of(2026, 12, 16)
        val schedule = ScheduleDay(Regions.resolve(null), date)
        val now = mutableStateOf(LocalTime.of(7, 14))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val display = day.homePrayerDisplay(now.value, currentDay = true)
            MuslimAppTheme {
                val prism = rememberHomePrayerPrism(schedule, display)
                FeaturedPrayerCard(display.featured, display.interval, display.nextName, progressPrism = prism)
            }
        }
        val glow = compose.onNodeWithTag("prayer_prism_prayer_progress", useUnmergedTree = true)
        glow.assertDoesNotExist()
        compose.runOnIdle { now.value = LocalTime.of(7, 15) }
        compose.mainClock.advanceTimeBy(60)
        glow.assertDoesNotExist()

        compose.runOnIdle { now.value = LocalTime.of(12, 10) }
        compose.mainClock.advanceTimeBy(180)
        if (app.prayerMotionEnabled()) glow.assertExists()
        compose.mainClock.advanceTimeBy(800)
        glow.assertDoesNotExist()
        compose.runOnIdle { now.value = LocalTime.of(12, 11) }
        compose.mainClock.advanceTimeBy(60)
        glow.assertDoesNotExist()
    }

    @Test fun regionConfirmationWaitsForTheRequestedRegionsSchedule() {
        val region = mutableStateOf("old")
        val period = mutableStateOf<String?>(null)
        val calls = mutableListOf<String>()
        compose.setContent {
            ConfirmRegionSchedule("new", region.value, period.value, "2026-12-16", calls::add)
        }
        compose.runOnIdle { period.value = "2026-12-16" }
        compose.runOnIdle { assertTrue(calls.isEmpty()) }
        compose.runOnIdle {
            region.value = "new"
            period.value = "2026-12-15"
        }
        compose.runOnIdle { assertTrue(calls.isEmpty()) }
        compose.runOnIdle { period.value = "2026-12-16" }
        compose.runOnIdle { assertEquals(listOf("new"), calls) }
    }

    private fun choose(label: Int) = compose.onNodeWithText(app.getString(label)).performScrollTo()
}
