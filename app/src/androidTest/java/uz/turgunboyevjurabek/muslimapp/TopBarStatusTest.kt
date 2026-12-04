package uz.turgunboyevjurabek.muslimapp

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import dev.chrisbanes.haze.rememberHazeState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import uz.turgunboyevjurabek.muslimapp.feature.data.network.InternetConnection
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.AppRoute
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.MuslimAppTheme
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.MyTopBar

class TopBarStatusTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun phoneRefreshStatusIsCenteredWithoutMovingTheHeader() {
        val refreshing = mutableStateOf(false)
        compose.setContent {
            val window = LocalWindowInfo.current
            val density = LocalDensity.current
            val phoneWindow = remember(window, density) {
                object : WindowInfo by window {
                    override val containerSize = with(density) {
                        IntSize(400.dp.roundToPx(), 800.dp.roundToPx())
                    }
                }
            }
            MuslimAppTheme(darkTheme = false) {
                CompositionLocalProvider(
                    LocalWindowInfo provides phoneWindow,
                    LocalLightweightRendering provides true,
                ) {
                    MyTopBar(
                        modifier = Modifier.testTag("schedule-top-bar"),
                        route = AppRoute.HOME,
                        region = null,
                        backdrop = rememberHazeState(),
                        connection = InternetConnection.Online,
                        refreshing = refreshing.value,
                        onRegionClick = {},
                        onBackClick = {},
                    )
                }
            }
        }

        val appBar = compose.onNodeWithTag("schedule-top-bar")
        val initialBounds = appBar.getUnclippedBoundsInRoot()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val status = compose.onNodeWithText(context.getString(R.string.refreshing))
        status.assertDoesNotExist()

        compose.runOnIdle { refreshing.value = true }
        val label = status.assertIsDisplayed().getUnclippedBoundsInRoot()
        val spinner = compose.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo.Indeterminate),
        ).getUnclippedBoundsInRoot()
        val statusCenter = (spinner.left + label.right) / 2
        val headerCenter = (initialBounds.left + initialBounds.right) / 2
        assertEquals(headerCenter.value, statusCenter.value, 2f)
        assertEquals(initialBounds, appBar.getUnclippedBoundsInRoot())

        compose.runOnIdle { refreshing.value = false }
        status.assertDoesNotExist()
        assertEquals(initialBounds, appBar.getUnclippedBoundsInRoot())
    }
}
