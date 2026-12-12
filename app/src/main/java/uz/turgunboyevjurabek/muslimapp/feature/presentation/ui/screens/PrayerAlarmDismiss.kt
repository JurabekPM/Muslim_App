package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.core.animate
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale
import kotlin.math.abs
import kotlin.math.exp

private const val SwipeFraction = .225f

@Composable
internal fun AlarmDismissControls(
    deadline: Long,
    phase: State<Float>,
    stop: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val onStop = rememberUpdatedState(stop)
    val lift = remember(deadline) { mutableFloatStateOf(0f) }
    val armed by remember(lift) { derivedStateOf { lift.floatValue >= 1f } }
    Column(
        modifier.fillMaxWidth().alarmSwipe(lift, onStop).padding(bottom = if (compact) 4.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.fillMaxWidth().graphicsLayer { translationY = -size.width * SwipeFraction * lift.floatValue },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.background(Color(0xB3151021), CircleShape)
                    .border(1.dp, Color(0x33FFE1D3), CircleShape)
                    .padding(horizontal = 14.dp, vertical = if (compact) 4.dp else 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                AlarmWave(phase, color = SunsetGold)
                AlarmCountdown(deadline, color = Color.White, textStyle = MaterialTheme.typography.titleMedium)
            }
            SwipeArrows(phase, lift, compact)
            GlassStopButton(phase, lift, compact, stop)
        }
        Text(
            stringResource(if (armed) R.string.alarm_release else R.string.alarm_swipe_hint),
            modifier = Modifier.padding(top = if (compact) 6.dp else 10.dp, start = 8.dp, end = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFEFF6FF),
            textAlign = TextAlign.Center,
            fontWeight = if (armed) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

// Keep the hit area stationary. Once any drag starts, cancel the button click even
// if the user reverses course and releases directly over the button.
private fun Modifier.alarmSwipe(lift: MutableFloatState, stop: State<() -> Unit>) = pointerInput(lift) {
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
                    // Beyond the threshold apply resistance rather than a hard stop.
                    lift.floatValue = if (distance <= 1f) distance else
                        1f + .28f * (1f - exp(-(distance - 1f) / .28f))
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
                    animate(lift.floatValue, 0f, animationSpec = spring(dampingRatio = .85f, stiffness = 320f)) { value, _ ->
                        lift.floatValue = value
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
private fun GlassStopButton(phase: State<Float>, lift: State<Float>, compact: Boolean, stop: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth(if (compact) .79f else .72f)
            .heightIn(min = if (compact) 52.dp else 62.dp)
            .pressScale(rememberPressScale(interaction))
            .graphicsLayer {
                val pull = lift.value.coerceIn(0f, 1f)
                scaleX = 1f - .125f * pull
                scaleY = 1f + .025f * pull
            }
            .drawWithCache {
                val radius = (size.width * .68f).coerceAtLeast(1f)
                val glow = Brush.radialGradient(
                    listOf(Color(0xD45DDFFF), Color(0x931187FF), Color.Transparent),
                    Offset.Zero, radius,
                )
                onDrawBehind {
                    val pull = lift.value.coerceAtLeast(0f)
                    val length = size.height + size.width * .32f * pull
                    translate(center.x, center.y) {
                        scale(1f, length / radius, Offset.Zero) {
                            drawCircle(glow, radius, Offset.Zero, .34f + pull * .49f)
                        }
                    }
                }
            }
            .dropShadow(CircleShape) {
                color = Color(0xFF147AFF)
                radius = 31.dp.toPx()
                spread = 6.dp.toPx()
                alpha = .54f + .21f * lift.value
            }
            .dropShadow(CircleShape) {
                color = Color(0xFF56CBFF)
                radius = 8.dp.toPx()
                alpha = .86f
            }
            .clip(CircleShape)
            .stopGlass(phase, lift)
            .border(1.25.dp, Color(0xBADDF6FF), CircleShape)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = stop)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(11.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).background(Color.White, RoundedCornerShape(3.dp)))
        Text(stringResource(R.string.alarm_stop), color = Color.White, fontSize = 19.sp,
            lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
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
        if (lift.value > 0f) drawRect(Color.White, alpha = .12f * lift.value)
    }
}
