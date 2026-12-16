package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustFeedback
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.OnDustChange
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.drawDust
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberDustFeedback

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceFontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isWideTabletWindow
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.CounterViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AnimatedCounter
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.CounterTapCadence
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.PrismSource
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerGlassRebound
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PressIconButton
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberTasbexFeedback
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberTasbexPressLight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.TasbexPressIcon
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.ShimmerPlaceholder
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.tasbexOutlineProgress
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.tasbexCountGestures
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.tasbexTouchRimLight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.shape.MorphPolygonShape

private enum class TasbexDialog { History, Reset, Goal, Feedback }

@Composable
internal fun TasbexScreen(
    viewModel: CounterViewModel,
    completionProgress: State<Float>? = null,
    onGoalReached: (PrismSource) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val counter = state
    if (counter == null) {
        Box(Modifier.fillMaxSize().padding(top = 50.dp), contentAlignment = Alignment.TopCenter) {
            ShimmerPlaceholder(
                Modifier.size(width = 88.dp, height = 56.dp),
                description = stringResource(R.string.loading_tasbih),
            )
        }
        return
    }

    var dialog by rememberSaveable { mutableStateOf<TasbexDialog?>(null) }
    var completedTarget by remember { mutableStateOf<Int?>(null) }
    var buttonBounds by remember { mutableStateOf<Rect?>(null) }
    var countBounds by remember { mutableStateOf<Rect?>(null) }
    val resetId = counter.history.firstOrNull()?.finishedAtMillis
    val historyDust = rememberDustFeedback()
    val buttonDust = rememberDustFeedback()
    val completionDust = rememberDustFeedback()
    OnDustChange(resetId) { _, current -> if (current != null) historyDust?.play(DustMotion.Spark) }
    OnDustChange(counter.target) { _, target -> if (target != null) buttonDust?.play(DustMotion.RimGather) }
    val feedbackPlayer = rememberTasbexFeedback(counter.feedback)
    val feedback by rememberUpdatedState(counter.feedback)
    LaunchedEffect(completedTarget) {
        if (completedTarget != null) {
            delay(2_300)
            completedTarget = null
        }
    }
    val tapCadence = remember { CounterTapCadence() }
    var rollDurationMillis by remember { mutableIntStateOf(CounterTapCadence.SlowDurationMillis) }
    fun recordTap() {
        rollDurationMillis = tapCadence.recordTap(SystemClock.uptimeMillis())
    }
    val tablet = isTabletWindow()
    val wideTablet = isWideTabletWindow()
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val compact = maxHeight < 620.dp
        val sideBySide = wideTablet || (!tablet && maxWidth >= 600.dp && maxWidth > maxHeight && compact)
        val stackedTablet = tablet && !sideBySide
        val shortLandscape = sideBySide && maxHeight < 240.dp
        val scrollState = rememberScrollState()
        val counterStyle = when {
            shortLandscape -> MaterialTheme.typography.displaySmall
            sideBySide && maxHeight < 320.dp -> MaterialTheme.typography.displayMedium
            else -> MaterialTheme.typography.displayLarge
        }
        val counterActions: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                TasbexAction(
                    icon = R.drawable.ic_tasbex_history,
                    label = stringResource(R.string.tasbih_history_short),
                    modifier = Modifier.weight(1f),
                    compact = shortLandscape,
                    dust = historyDust,
                    onClick = { dialog = TasbexDialog.History },
                )
                TasbexAction(
                    icon = R.drawable.ic_tasbex_minus,
                    label = "−1",
                    description = stringResource(R.string.tasbih_decrement),
                    modifier = Modifier.weight(1f),
                    compact = shortLandscape,
                    enabled = counter.count > 0,
                    onClick = {
                        recordTap()
                        viewModel.decrementCounter()
                    },
                )
                TasbexAction(
                    icon = R.drawable.ic_tasbex_reset,
                    label = stringResource(R.string.tasbih_reset_short),
                    modifier = Modifier.weight(1f),
                    compact = shortLandscape,
                    enabled = counter.count > 0,
                    onClick = { dialog = TasbexDialog.Reset },
                )
            }
        }
        val controls: @Composable () -> Unit = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.widthIn(max = if (tablet) 310.dp else Dp.Infinity).fillMaxWidth().padding(horizontal = 12.dp)) {
                    Box(Modifier.align(Alignment.Center).padding(horizontal = 48.dp)) {
                        TasbexGoalPicker(counter.target) { dialog = TasbexDialog.Goal }
                    }
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        PressIconButton(onClick = { dialog = TasbexDialog.Feedback }) {
                            Icon(
                                painterResource(R.drawable.ic_tasbex_feedback),
                                contentDescription = stringResource(R.string.tasbih_feedback_settings),
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
                AnimatedCounter(
                    count = counter.count,
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        val bounds = coordinates.boundsInRoot()
                        val halfWidth = minOf(bounds.width / 2f, bounds.height * .31f * counter.count.toString().length)
                        countBounds = Rect(
                            bounds.center.x - halfWidth, bounds.top + bounds.height * .24f,
                            bounds.center.x + halfWidth, bounds.bottom - bounds.height * .24f,
                        )
                    }.prayerGlassRebound(completionProgress, .28f, .87f),
                    resetId = resetId,
                    rollDurationMillis = rollDurationMillis,
                    rollPadding = when {
                        shortLandscape -> 16.dp
                        tablet -> 36.dp
                        else -> 64.dp
                    },
                    style = counterStyle.copy(
                        fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
                        fontFeatureSettings = "tnum",
                    ),
                )
                CounterMessage(
                    hasCount = counter.count > 0, resetId = resetId,
                    completedTarget = completedTarget, dust = completionDust,
                )

                if (!stackedTablet) {
                    Spacer(Modifier.height(if (shortLandscape) 0.dp else if (compact) 10.dp else 14.dp))
                    counterActions()
                }
            }
        }
        val countButton: @Composable (Modifier) -> Unit = { modifier ->
            BoxWithConstraints(
                modifier = modifier.fillMaxWidth(),
                contentAlignment = if (sideBySide) Alignment.Center else Alignment.BottomCenter,
            ) {
                val topPadding = minOf(if (compact) 12.dp else 20.dp, maxHeight / 4)
                val bottomPadding = minOf(if (compact) 10.dp else 20.dp, maxHeight / 4)
                val shapeSize = minOf(if (tablet) 300.dp else 350.dp, maxWidth - 24.dp, maxHeight - topPadding - bottomPadding)
                    .coerceAtLeast(0.dp)
                ShapeCount(
                    shapeSize = shapeSize,
                    touchCenter = DpOffset(maxWidth / 2, topPadding + shapeSize / 2),
                    topPadding = topPadding,
                    bottomPadding = bottomPadding,
                    fraction = counter.target?.let { counter.count.coerceAtMost(it).toFloat() / it },
                    dust = buttonDust,
                    modifier = Modifier.onGloballyPositioned { coordinates ->
                        buttonBounds = coordinates.boundsInRoot()
                    }.prayerGlassRebound(completionProgress, .06f, 1.05f),
                    onClick = {
                        recordTap()
                        viewModel.incrementCounter { reachedTarget ->
                            if (reachedTarget != null) {
                                completedTarget = reachedTarget
                                completionDust?.play(DustMotion.Gather)
                                onGoalReached(PrismSource(buttonBounds, countBounds))
                            }
                            feedbackPlayer.play(feedback, completed = reachedTarget != null)
                        }
                    },
                )
            }
        }

        val page = Modifier.widthIn(max = if (sideBySide) 820.dp else 480.dp).fillMaxWidth()
        if (sideBySide) {
            Row(
                modifier = page.fillMaxSize().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f).verticalScroll(scrollState)) { controls() }
                countButton(Modifier.weight(1f).fillMaxSize())
            }
        } else if (stackedTablet) {
            Column(
                modifier = page.verticalScroll(scrollState).heightIn(min = maxHeight).padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                controls()
                countButton(Modifier.height(340.dp))
                counterActions()
            }
        } else {
            val content = if (maxHeight < 440.dp) {
                page.verticalScroll(scrollState).height(440.dp)
            } else {
                page.fillMaxSize()
            }
            Column(
                modifier = content.padding(top = if (compact) 0.dp else 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                controls()
                countButton(Modifier.weight(1f))
            }
        }
    }

    when (dialog) {
        TasbexDialog.History -> TasbexHistorySheet(counter.history) { dialog = null }
        TasbexDialog.Goal -> TasbexGoalSheet(counter.target, onDismiss = { dialog = null }) {
            completedTarget = null
            viewModel.setTarget(it)
        }
        TasbexDialog.Feedback -> TasbexFeedbackSheet(counter.feedback, viewModel::setFeedback) { dialog = null }
        TasbexDialog.Reset -> TasbexResetDialog(
            count = counter.count,
            onDismiss = { dialog = null },
            onConfirm = {
                tapCadence.reset()
                completedTarget = null
                viewModel.clearCounter()
                dialog = null
            },
        )
        null -> Unit
    }
}

@Composable
private fun TasbexAction(
    icon: Int,
    label: String,
    modifier: Modifier,
    compact: Boolean,
    description: String = label,
    enabled: Boolean = true,
    dust: DustFeedback? = null,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val alpha = if (enabled) 1f else 0.38f
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = description,
                onClick = onClick,
            )
            .pressScale(rememberPressScale(interactionSource))
            .padding(vertical = if (compact) 3.dp else 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 4.dp),
    ) {
        Box(
            modifier = Modifier.size(if (compact) 30.dp else 42.dp)
                .background(colors.surfaceColorAtElevation(8.dp), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp).drawDust(dust),
                tint = colors.primary.copy(alpha = alpha),
            )
        }
        Text(
            text = label,
            modifier = Modifier.semantics { if (description != label) contentDescription = description },
            color = colors.onSurfaceVariant.copy(alpha = alpha),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CounterMessage(hasCount: Boolean, resetId: Long?, completedTarget: Int?, dust: DustFeedback?) {
    var visible by remember(resetId) { mutableStateOf(true) }
    LaunchedEffect(resetId) {
        delay(5_000)
        visible = false
    }
    val message = when {
        completedTarget != null ->
            pluralStringResource(R.plurals.tasbih_goal_completed, completedTarget, completedTarget) to true
        visible -> stringResource(if (hasCount) R.string.continue_dhikr else R.string.new_dhikr) to false
        else -> " " to false
    }
    AnimatedContent(
        targetState = message,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(240)) },
        label = "Tasbix message",
    ) { (text, complete) ->
        val colors = MaterialTheme.colorScheme
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (complete) {
                Icon(
                    painterResource(R.drawable.ic_qibla_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).drawDust(dust),
                    tint = colors.tertiary,
                )
            }
            Text(
                text = text,
                modifier = if (complete) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = appearanceFontWeight(if (complete) FontWeight.SemiBold else FontWeight.Medium, if (complete) 100 else 0),
                color = if (complete) colors.tertiary else colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
internal fun ShapeCount(
    shapeSize: Dp,
    touchCenter: DpOffset,
    topPadding: Dp,
    bottomPadding: Dp,
    fraction: Float?,
    dust: DustFeedback?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val morph = remember {
        Morph(RoundedPolygon(12, rounding = CornerRounding(0.2f)), RoundedPolygon.circle(15))
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressLight = rememberTasbexPressLight(interactionSource)
    val onTap = rememberUpdatedState<() -> Unit> {
        onClick()
        dust?.play(DustMotion.Tap, angle = pressLight.angle)
    }
    val progress = remember { Animatable(0f) }
    val lightweight = LocalLightweightRendering.current
    if (!lightweight) {
        LaunchedEffect(interactionSource) {
            interactionSource.interactions.filterIsInstance<PressInteraction>().collectLatest { press ->
                when (press) {
                    is PressInteraction.Press -> progress.animateTo(1f, tween(95))
                    is PressInteraction.Release -> {
                        // Even a tap that ends before the first frame reaches the circle.
                        if (progress.value < 1f) progress.animateTo(1f, tween(65))
                        progress.animateTo(0f, tween(180))
                    }
                    is PressInteraction.Cancel -> progress.animateTo(0f, tween(160))
                }
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.3f
    val morphProgress = progress.value
    val shape = remember(morph, morphProgress) { MorphPolygonShape(morph, morphProgress) }
    val pressScale = rememberPressScale(interactionSource)
    val pressure by remember(pressScale) {
        derivedStateOf { ((1f - pressScale.value) / 0.06f).coerceIn(0f, 1f) }
    }
    val shadowColor = if (dark) Color.Black else colors.onSurface
    val ambientOpacity = if (dark) 0.46f else 0.15f
    val contactOpacity = if (dark) 0.44f else 0.15f
    val gold = if (dark) colors.tertiary else Color(0xFFB98525)
    val label = stringResource(R.string.dhikr)
    val hasOutline = fraction != null
    val progressOutline = if (fraction == null) {
        Modifier
    } else {
        Modifier.tasbexOutlineProgress(shape, fraction, dark, gold, pressLight)
    }
    val shadow = if (lightweight) {
        Modifier.shadow(8.dp, shape, clip = false)
    } else {
        Modifier.dropShadow(shape) {
            color = shadowColor
            radius = (if (hasOutline) 18.dp - 6.dp * pressure else 18.dp).toPx()
            offset = Offset(0f, (9.dp - 6.dp * pressure).toPx())
            alpha = ambientOpacity * (1f - 0.38f * pressure)
        }.dropShadow(shape) {
            color = shadowColor
            radius = (if (hasOutline) 6.dp - 2.dp * pressure else 6.dp).toPx()
            offset = Offset(0f, (4.dp - 3.dp * pressure).toPx())
            alpha = contactOpacity
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = label
                if (fraction != null) progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
            }
            .tasbexCountGestures(touchCenter, interactionSource, pressLight, onTap)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    onClick()
                    dust?.play(DustMotion.Tap)
                },
            )
            .padding(top = topPadding, bottom = bottomPadding),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = modifier
                .size(shapeSize)
                .drawDust(dust)
                .pressScale(pressScale)
                .then(shadow)
                .tasbexTouchRimLight(shape, dark, pressLight, lightweight)
                .clip(shape)
                .background(colors.surfaceColorAtElevation(10.dp))
                .then(progressOutline),
            contentAlignment = Alignment.Center,
        ) {
            TasbexPressIcon(interactionSource, tint = colors.primary, glow = gold)
        }
    }
}
