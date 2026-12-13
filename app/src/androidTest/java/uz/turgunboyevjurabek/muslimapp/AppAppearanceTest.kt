package uz.turgunboyevjurabek.muslimapp

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFont
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppPalette
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppThemeMode
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomePanorama
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeScheduleStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.HomeStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.PrayerAlignment
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AppAppearanceScreen
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.AppearanceSample

class AppAppearanceTest {
    @get:Rule val compose = createComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun panoramaCountdownExpandsAndCollapsesInTheLivePreview() {
        compose.setContent { AppAppearanceScreen(AppAppearance(), "Qo‘qon", {}, {}) }
        choose(R.string.appearance_card).assertIsSelected()
        choose(R.string.appearance_panorama).performClick().assertIsSelected()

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
        choose(R.string.appearance_night).performClick().assertIsSelected()
        choose(R.string.appearance_right).performClick().assertIsSelected()
        choose(R.string.appearance_soft_card).performClick().assertIsSelected()
        choose(R.string.appearance_emerald).performClick().assertIsSelected()
        choose(R.string.appearance_font_family).performClick()
        compose.onNodeWithText(app.getString(R.string.appearance_font_rubik)).performClick()
        choose(R.string.appearance_font_weight).performClick()
        compose.onNodeWithText(app.getString(R.string.appearance_bold_weight)).performClick()
        assertEquals(null, applied)
        compose.onNodeWithTag("appearance-apply").performClick()
        assertEquals(
            AppAppearance(AppThemeMode.Light, AppPalette.Emerald, HomeStyle.Panorama, HomePanorama.Night,
                PrayerAlignment.End, HomeScheduleStyle.SoftCard, AppFont.Rubik, AppFontWeight.Bold),
            applied,
        )
    }

    @Test fun existingLightDarkPreferenceMigratesAndNewChoicesPersist() {
        val scope = "app-appearance-instrumentation"
        val isolated = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String, mode: Int) = app.getSharedPreferences(scope, mode)
        }
        val prefs = isolated.getSharedPreferences(scope, Context.MODE_PRIVATE)
        prefs.edit().clear().putString("theme", "dark").commit()
        try {
            val previous = AppAppearance.load(isolated)
            assertEquals(AppAppearance(mode = AppThemeMode.Dark), previous)
            assertEquals(HomeScheduleStyle.Open, previous.scheduleStyle(tablet = false))
            assertEquals(HomeScheduleStyle.SoftCard, previous.scheduleStyle(tablet = true))

            val chosen = previous.copy(
                palette = AppPalette.Sunset, home = HomeStyle.Panorama, panorama = HomePanorama.Courtyard,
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

    @Test fun draftPreviewCanSwitchBetweenScreensWithoutApplying() {
        var applied: AppAppearance? = null
        compose.setContent { AppAppearanceScreen(AppAppearance(), "Qo‘qon", { applied = it }, {}) }
        for (screen in AppearanceSample.entries.filterNot { it == AppearanceSample.Home }) {
            choose(R.string.appearance_preview).performClick()
            compose.onNodeWithTag("appearance-option-${screen.label}").performScrollTo().performClick()
            compose.onNodeWithTag("appearance-other-preview").assertIsDisplayed()
        }
        choose(R.string.appearance_preview).performClick()
        compose.onNodeWithTag("appearance-option-${AppearanceSample.Home.label}").performClick()
        compose.onNodeWithTag("appearance-other-preview").assertDoesNotExist()
        assertEquals(null, applied)
    }

    private fun choose(label: Int) = compose.onNodeWithText(app.getString(label)).performScrollTo()
}
