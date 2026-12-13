package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

internal val ExpandedWindowWidth = 840.dp
internal val CompactWindowHeight = 480.dp
internal val MaxPageWidth = 1120.dp
internal val MaxListWidth = 760.dp
internal val MaxMenuWidth = 640.dp
internal val TabletPortraitWidth = 720.dp
private val TabletMinSide = 600.dp

@Composable
private fun windowSize(): DpSize {
    val pixels = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { DpSize(pixels.width.toDp(), pixels.height.toDp()) }
}

@Composable
internal fun isTabletWindow(): Boolean {
    val window = windowSize()
    return window.width >= TabletMinSide && window.height >= TabletMinSide
}

@Composable
internal fun isWideTabletWindow(): Boolean {
    val window = windowSize()
    return window.width >= ExpandedWindowWidth && window.height >= TabletMinSide && window.width > window.height
}

@Composable
internal fun isCompactLandscapeWindow(): Boolean {
    val window = windowSize()
    return window.width >= 720.dp && window.height < CompactWindowHeight
}

@Composable
internal fun schedulePageWidth(): Dp = when {
    isWideTabletWindow() -> MaxPageWidth
    isTabletWindow() -> TabletPortraitWidth
    else -> MaxListWidth
}

@Composable
internal fun menuPageWidth(): Dp = if (isWideTabletWindow()) 920.dp else MaxMenuWidth

@Composable
internal fun CenteredContent(maxWidth: Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxSize()) { content() }
    }
}

@Composable
internal fun AdaptiveSchedulePage(
    padding: PaddingValues,
    spacing: Dp,
    underlay: @Composable (androidx.compose.foundation.ScrollState) -> Unit = {},
    content: @Composable ColumnScope.(sideBySide: Boolean) -> Unit,
) {
    val scrollState = rememberScrollState()
    val sideBySide = isWideTabletWindow()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        underlay(scrollState)
        Column(
            modifier = Modifier.widthIn(max = schedulePageWidth())
                .fillMaxSize().verticalScroll(scrollState).padding(padding),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            content(sideBySide)
        }
    }
}

@Composable
internal fun AdaptivePanes(
    sideBySide: Boolean,
    stackedSpacing: Dp,
    modifier: Modifier = Modifier,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    firstWeight: Float = 1f,
    secondWeight: Float = 1f,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    if (sideBySide) {
        Row(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = verticalAlignment,
        ) {
            Box(Modifier.weight(firstWeight)) { first() }
            Box(Modifier.weight(secondWeight)) { second() }
        }
    } else {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(stackedSpacing)) {
            first()
            second()
        }
    }
}
