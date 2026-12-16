package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import kotlin.math.roundToInt
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.core.utils.AppLanguage

private val LanguagePickerEasing = CubicBezierEasing(.20f, .78f, .25f, 1f)

internal fun LayoutCoordinates.languagePickerScreenBounds(): Rect? {
    val origin = localToScreen(Offset.Zero)
    return if (origin == Offset.Unspecified || size.width == 0 || size.height == 0) null
    else Rect(origin, size.toSize())
}

@Composable
internal fun LanguagePickerDialog(
    language: AppLanguage,
    anchor: Rect?,
    grouped: Boolean,
    onDismissRequest: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    collapsedContent: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val title = stringResource(R.string.language)
    val dismiss by rememberUpdatedState(onDismissRequest)
    val select by rememberUpdatedState(onLanguageSelected)
    val progress = remember { Animatable(0f) }
    var closing by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<AppLanguage?>(null) }
    var rootPosition by remember { mutableStateOf<Offset?>(null) }
    var panelOnScreen by remember { mutableStateOf<Rect?>(null) }
    val root = rootPosition
    val expanded = panelOnScreen?.let { if (root == null) null else it.translate(-root) }
    val collapsed = if (root == null) null else anchor?.translate(-root)
    val interactive by remember { derivedStateOf { progress.value >= .84f } }

    LaunchedEffect(expanded != null, closing) {
        if (closing) {
            progress.animateTo(0f, tween(218, easing = LanguagePickerEasing))
            val applied = selected
            selected = null
            closing = false
            dismiss()
            applied?.let(select)
        } else if (expanded != null) {
            progress.animateTo(1f, tween(340, easing = LanguagePickerEasing))
        }
    }

    Dialog(
        onDismissRequest = { closing = true },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        val view = LocalView.current
        SideEffect {
            (view.parent as? DialogWindowProvider)?.window?.apply {
                setDimAmount(0f)
                setWindowAnimations(0)
            }
        }
        Box(
            Modifier.fillMaxSize()
                .onGloballyPositioned { rootPosition = it.languagePickerScreenBounds()?.topLeft }
                .pointerInput(collapsed, expanded) {
                    detectTapGestures { tap ->
                        if (expanded != null && tap !in lerp(collapsed ?: expanded, expanded, progress.value)) {
                            closing = true
                        }
                    }
                }
                .drawWithCache {
                    val mask = Path()
                    val startRadius = if (grouped) 0f else 18.dp.toPx()
                    val endRadius = 24.dp.toPx()
                    onDrawWithContent {
                        if (expanded != null) {
                            val fraction = progress.value
                            val bounds = lerp(collapsed ?: expanded, expanded, fraction)
                            val radius = CornerRadius(startRadius + (endRadius - startRadius) * fraction)
                            drawRect(colors.scrim, alpha = .38f * fraction)
                            drawRoundRect(
                                lerpColor(colors.surfaceContainerLow, colors.surfaceContainer, fraction),
                                bounds.topLeft, bounds.size, radius,
                            )
                            if (fraction > 0f) {
                                drawRoundRect(
                                    colors.outlineVariant, bounds.topLeft, bounds.size, radius,
                                    alpha = .58f * fraction, style = Stroke(1.dp.toPx()),
                                )
                            }
                            mask.rewind()
                            mask.addRoundRect(RoundRect(bounds, radius))
                            clipPath(mask) { this@onDrawWithContent.drawContent() }
                        }
                    }
                },
        ) {
            if (collapsed != null && expanded != null) {
                Box(
                    Modifier.offset {
                        val origin = lerp(collapsed, expanded, progress.value).topLeft
                        IntOffset(origin.x.roundToInt(), origin.y.roundToInt())
                    }
                        .width(with(density) { collapsed.width.toDp() })
                        .graphicsLayer { alpha = 1f - (progress.value * 2.9f).coerceIn(0f, 1f) }
                        .clearAndSetSemantics { hideFromAccessibility() },
                ) {
                    collapsedContent()
                }
            }
            Column(
                Modifier.align(BiasAlignment(horizontalBias = 0f, verticalBias = -.20f))
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .widthIn(max = 456.dp).fillMaxWidth()
                    .onGloballyPositioned { panelOnScreen = it.languagePickerScreenBounds() }
                    .graphicsLayer {
                        val reveal = ((progress.value - .21f) / .60f).coerceIn(0f, 1f)
                        alpha = reveal * reveal * (3f - 2f * reveal)
                    }
                    .semantics { paneTitle = title }
                    .testTag("language-picker-panel")
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_menu_language), null, Modifier.size(22.dp), tint = colors.tertiary)
                    Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { closing = true }, enabled = !closing) {
                        Icon(Icons.Default.Close, stringResource(R.string.close), tint = colors.onSurfaceVariant)
                    }
                }
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = .65f))
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).selectableGroup()
                        .padding(top = 5.dp, bottom = 3.dp),
                ) {
                    AppLanguage.entries.forEach { option ->
                        LanguagePickerRow(option, option == (selected ?: language), interactive && !closing) {
                            selected = option
                            closing = true
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguagePickerRow(option: AppLanguage, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.secondaryContainer else Color.Transparent)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .testTag("language-option-${option.tag}")
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            option.label,
            Modifier.weight(1f),
            color = if (selected) colors.onSecondaryContainer else colors.onSurface,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (selected) {
            Icon(
                painterResource(R.drawable.ic_menu_check), null, Modifier.size(18.dp),
                tint = colors.onSecondaryContainer,
            )
        }
    }
}
