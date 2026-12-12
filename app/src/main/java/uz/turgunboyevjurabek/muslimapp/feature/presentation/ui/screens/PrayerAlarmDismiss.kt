package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val SwipeFraction = .225f

@Composable
internal fun AlarmDismissControls(
    deadline: Long,
    phase: State<Float>,
    stop: () -> Unit,
    finish: () -> Unit,
    screenHeight: Dp,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val lift = remember(deadline) { mutableFloatStateOf(0f) }
    val flight = remember(deadline) { mutableFloatStateOf(0f) }
    var committed by remember(deadline) { mutableStateOf(false) }
    val armed by remember(lift) { derivedStateOf { lift.floatValue >= 1f } }
    val onFinish by rememberUpdatedState(finish)
    val scope = rememberCoroutineScope()
    fun dismiss(swipe: Boolean) {
        if (committed) return
        committed = true
        stop() // Silence the alarm immediately. Only the window waits for the glass to leave.
        if (!swipe) return onFinish()
        scope.launch {
            animate(0f, 1f, animationSpec = tween(480, easing = CubicBezierEasing(.33f, .04f, .41f, 1f))) { p, _ ->
                flight.floatValue = p
            }
            onFinish()
        }
    }
    val release = rememberUpdatedState { dismiss(swipe = true) }
    Column(
        modifier.fillMaxWidth().alarmSwipe(lift, release, committed).padding(bottom = if (compact) 4.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier.graphicsLayer {
                val pull = lift.floatValue.coerceIn(0f, 1f)
                alpha = 1f - smooth(pull * 1.25f)
                translationY = -size.height * .6f * pull
            }.background(Color(0xB3151021), CircleShape)
                .border(1.dp, Color(0x33FFE1D3), CircleShape)
                .padding(horizontal = 14.dp, vertical = if (compact) 4.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            AlarmWave(phase, color = SunsetGold)
            AlarmCountdown(deadline, color = Color.White, textStyle = MaterialTheme.typography.titleMedium)
        }
        SwipeArrows(phase, lift, compact)
        GlassStopButton(phase, lift, flight, screenHeight, compact) {
            dismiss(swipe = false)
        }
        Text(
            stringResource(if (armed) R.string.alarm_release else R.string.alarm_swipe_hint),
            modifier = Modifier.graphicsLayer { alpha = 1f - smooth(flight.floatValue * 3f) }
                .padding(top = if (compact) 6.dp else 10.dp, start = 8.dp, end = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFEFF6FF),
            textAlign = TextAlign.Center,
            fontWeight = if (armed) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

private fun smooth(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

// Keep the hit area stationary. Once any drag starts, cancel the button click even
// if the user reverses course and releases directly over the button.
private fun Modifier.alarmSwipe(
    lift: MutableFloatState, stop: State<() -> Unit>, committed: Boolean,
) = pointerInput(lift, committed) {
    if (committed) return@pointerInput
    coroutineScope {
        var retract: Job? = null
        awaitEachGesture {
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
            val threshold = (size.width * SwipeFraction).coerceAtLeast(1f)
            var dragged = false
            var dismiss = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.singleOrNull()
                if (change == null || change.id != down.id || change.isConsumed) {
                    event.changes.forEach { it.consume() }
                    break
                }
                val delta = change.position - down.position
                if (!dragged && delta.getDistance() > viewConfiguration.touchSlop) {
                    dragged = true
                    retract?.cancel()
                }
                if (dragged) {
                    change.consume()
                    val distance = if (-delta.y > abs(delta.x)) -delta.y / threshold else 0f
                    // Add resistance gradually after the confirmation threshold.
                    lift.floatValue = if (distance <= 1f) distance else
                        1f + (distance - 1f) / (1f + .15f * (distance - 1f))
                }
                if (!change.pressed) {
                    dismiss = dragged && lift.floatValue >= 1f
                    break
                }
            }
            if (dismiss) {
                stop.value()
            } else if (dragged && lift.floatValue > 0f) {
                retract = launch {
                    animate(lift.floatValue, 0f, animationSpec = spring(dampingRatio = .94f, stiffness = 320f)) { value, _ ->
                        lift.floatValue = value.coerceAtLeast(0f)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeArrows(phase: State<Float>, lift: State<Float>, compact: Boolean) {
    Canvas(Modifier.size(32.dp, if (compact) 26.dp else 39.dp).graphicsLayer {
        val pulse = drift(phase.value * 4f)
        alpha = (.74f + .26f * pulse) * (1f - lift.value).coerceIn(0f, 1f)
        translationY = -2.dp.toPx() * pulse
    }) {
        val half = 5.5.dp.toPx()
        for (i in 0..1) {
            val tip = Offset(center.x, center.y + (i * 8 - 7).dp.toPx())
            for (side in -1..1 step 2) {
                val end = tip + Offset(side * half, half)
                drawLine(Color(0x6636ADFF), tip, end, 5.dp.toPx(), StrokeCap.Round)
                drawLine(Color.White, tip, end, 2.5.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun GlassStopButton(
    phase: State<Float>, lift: State<Float>, flight: State<Float>,
    screenHeight: Dp, compact: Boolean, stop: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val widthFraction = if (compact) .79f else .72f
    Box(Modifier.fillMaxWidth(widthFraction).heightIn(min = if (compact) 52.dp else 62.dp)
        .pressScale(rememberPressScale(interaction))
        .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = stop),
        contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().heightIn(min = if (compact) 52.dp else 62.dp).graphicsLayer {
            val drag = size.width / widthFraction * SwipeFraction * lift.value
            val progress = flight.value
            translationY = -drag - (screenHeight.toPx() + size.height - drag) * progress
            val pulse = progress * (1f - progress)
            scaleX = 1f - .18f * pulse
            scaleY = 1f + .35f * pulse
            alpha = 1f - smooth((progress - .72f) / .28f)
        }, contentAlignment = Alignment.Center) {
            Spacer(Modifier.matchParentSize()
                .layout { measurable, constraints ->
                    // Resize the glass itself rather than stretching its border, text and reflections.
                    val height = constraints.maxHeight
                    val width = constraints.maxWidth
                    val glassWidth = width - ((width - minOf(width, height)) * smooth(lift.value)).roundToInt()
                    val glass = measurable.measure(Constraints.fixed(glassWidth, height))
                    layout(width, height) { glass.place((width - glassWidth) / 2, 0) }
                }
                .testTag("classic-stop-glass")
                .glassGlow(lift)
                .clip(CircleShape)
                .stopGlass(phase, lift)
                .border(1.25.dp, Color(0xBADDF6FF), CircleShape))
            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp).graphicsLayer {
                val fade = smooth(lift.value * 2f)
                alpha = 1f - fade
                scaleX = 1f - .22f * fade
                scaleY = scaleX
            }, horizontalArrangement = Arrangement.spacedBy(11.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(14.dp).background(Color.White, RoundedCornerShape(3.dp)))
                Text(stringResource(R.string.alarm_stop), color = Color.White, fontSize = 19.sp,
                    lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            Icon(painterResource(R.drawable.ic_menu_check), null, Modifier.size(34.dp).graphicsLayer {
                val appear = smooth((lift.value - .44f) / .56f)
                alpha = appear
                scaleX = .55f + .45f * appear
                scaleY = scaleX
            }, tint = Color.White)
        }
    }
}

private fun Modifier.glassGlow(lift: State<Float>) = drawWithCache {
    val radius = (size.width * .68f).coerceAtLeast(1f)
    val glow = Brush.radialGradient(
        listOf(Color(0xD45DDFFF), Color(0x931187FF), Color.Transparent), Offset.Zero, radius,
    )
    onDrawBehind {
        val pull = lift.value.coerceIn(0f, 1f)
        val length = size.height + size.width * .32f * pull
        translate(center.x, center.y) {
            scale(1f + .6f * pull, length / radius, Offset.Zero) {
                drawCircle(glow, radius, Offset.Zero, .34f + pull * .49f)
            }
        }
    }
}.dropShadow(CircleShape) {
    color = Color(0xFF147AFF)
    radius = 31.dp.toPx()
    spread = 6.dp.toPx()
    alpha = .54f + .21f * lift.value.coerceIn(0f, 1f)
}.dropShadow(CircleShape) {
    color = Color(0xFF56CBFF)
    radius = 8.dp.toPx()
    alpha = .86f
}

private fun Modifier.stopGlass(phase: State<Float>, lift: State<Float>) = drawWithCache {
    val body = Brush.verticalGradient(
        0f to Color(0xFF78CFFF), .34f to Color(0xFF087CE2),
        .74f to Color(0xFF0066D5), 1f to Color(0xFF187BEA),
    )
    val radius = size.width.coerceAtLeast(1f)
    val light = Brush.radialGradient(listOf(Color(0xD4D8FAFF), Color.Transparent), Offset.Zero, radius)
    onDrawBehind {
        drawRect(body)
        val shift = drift(phase.value) * .1f
        translate(size.width * (.3f + shift), 0f) {
            scale(.66f, size.height * .38f / radius, Offset.Zero) { drawCircle(light, radius, Offset.Zero) }
        }
        translate(size.width * (.76f - shift), size.height) {
            scale(.44f, size.height * .22f / radius, Offset.Zero) { drawCircle(light, radius, Offset.Zero, .75f) }
        }
        if (lift.value > 0f) drawRect(Color.White, alpha = .12f * lift.value.coerceAtMost(1f))
    }
}
