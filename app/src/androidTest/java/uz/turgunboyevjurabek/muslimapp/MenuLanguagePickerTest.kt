package uz.turgunboyevjurabek.muslimapp

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens.MenuScreen

class MenuLanguagePickerTest {
    @get:Rule val compose = createComposeRule()

    @Test fun languageAppliesWithOneTapAndIsSelectedWhenReopened() {
        val applied = mutableListOf<AppLanguage>()
        showMenu(dark = true, applied = applied)

        openPicker()
        AppLanguage.entries.forEach { option(it).assertExists() }
        option(AppLanguage.Uzbek).assertIsSelected()
        option(AppLanguage.English).performClick()

        compose.onNodeWithText(AppLanguage.English.label).assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(AppLanguage.English), applied) }
        openPicker()
        option(AppLanguage.English).assertIsSelected()
    }

    @Test fun closingDoesNotChangeLanguageAndPickerCanReopen() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val applied = mutableListOf<AppLanguage>()
        showMenu(dark = false, applied = applied)

        openPicker()
        compose.onNodeWithContentDescription(app.getString(R.string.close)).performClick()
        compose.onNodeWithTag("language-picker-panel").assertDoesNotExist()
        compose.runOnIdle { assertEquals(emptyList<AppLanguage>(), applied) }

        openPicker()
        option(AppLanguage.Uzbek).assertIsSelected()
    }

    private fun showMenu(dark: Boolean, applied: MutableList<AppLanguage>) {
        val language = mutableStateOf(AppLanguage.Uzbek)
        compose.setContent {
            MuslimAppTheme(darkTheme = dark) {
                MenuScreen(
                    appearanceName = "Klassik",
                    onAppearance = {},
                    language = language.value,
                    onLanguageChange = {
                        applied.add(it)
                        language.value = it
                    },
                    topPadding = 64.dp,
                    bottomPadding = 70.dp,
                )
            }
        }
    }

    private fun openPicker() {
        compose.onNodeWithTag("menu-language-row").performClick()
        compose.onNodeWithTag("language-picker-panel").assertIsDisplayed()
    }

    private fun option(language: AppLanguage) = compose.onNodeWithTag("language-option-${language.tag}")
}
