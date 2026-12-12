package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import kotlin.math.PI
import kotlin.math.sin

internal val SunsetIvory = Color(0xFFFFF6EA)
internal val SunsetGold = Color(0xFFFFD9A9)
internal val SunsetPlum = Color(0xFF312638)
internal val SunsetInk = Color(0xFF412E2B)
internal val sunsetButton = Brush.linearGradient(listOf(Color(0xFFFFEDCC), Color(0xFFFFDCB2), Color(0xFFE9B396)))
private val glassRim = Brush.linearGradient(listOf(Color(0xFFFBE5CB), Color(0x55776279), Color(0x33C58C85), Color(0xFFEDB793)))

@Composable
internal fun ReminderGlass(
    phase: State<Float>,
    modifier: Modifier = Modifier,
    radius: Dp = 22.dp,
    veil: Color = SunsetPlum.copy(alpha = .72f),
    textureAlignment: Alignment = Alignment.Center,
    refractLandscape: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.clip(shape).background(SunsetPlum).border(1.dp, glassRim, shape)) {
        if (refractLandscape) {
            Image(painterResource(R.drawable.reminder_shom), null, Modifier.matchParentSize().graphicsLayer {
                scaleX = 1.08f
                scaleY = 1.08f
                translationY = size.height * .025f * drift(phase.value)
            }, contentScale = ContentScale.Crop, alignment = BiasAlignment(0f, .92f))
        }
        Image(painterResource(R.drawable.reminder_shisha), null,
            Modifier.matchParentSize().graphicsLayer {
                scaleX = 1.10f
                scaleY = 1.10f
                translationX = size.width * .04f * drift(phase.value)
                translationY = size.height * .028f * drift(phase.value + .24f)
            }, alignment = textureAlignment, contentScale = ContentScale.Crop,
            alpha = if (refractLandscape) .38f else 1f)
        Box(Modifier.matchParentSize().background(veil).drawWithCache {
            val radiusPx = size.width * .105f
            val highlight = Brush.radialGradient(listOf(Color(0xBFFFF1D2), Color.Transparent), Offset.Zero, radiusPx.coerceAtLeast(1f))
            onDrawBehind {
                translate(size.width * (.32f + .18f * drift(phase.value)), 1.dp.toPx()) {
                    scale(1f, .08f, Offset.Zero) { drawCircle(highlight, radiusPx, Offset.Zero) }
                }
            }
        })
        content()
    }
}

@Composable
internal fun SunsetBell(phase: State<Float>, diameter: Dp) {
    ReminderGlass(phase, Modifier.size(diameter), radius = diameter / 2,
        textureAlignment = Alignment.CenterStart, veil = SunsetPlum.copy(alpha = .42f)) {
        Icon(painterResource(R.drawable.ic_reminder_bell), null,
            Modifier.align(Alignment.Center).size(diameter * .58f)
                .border(.6.dp, SunsetIvory.copy(alpha = .32f), CircleShape), tint = SunsetIvory)
    }
}

@Composable
internal fun SunsetLandscape(modifier: Modifier = Modifier) {
    val shade = remember {
        Brush.verticalGradient(0f to Color.Transparent, .6f to Color.Transparent, 1f to Color(0xEF090C20))
    }
    Box(modifier) {
        Image(painterResource(R.drawable.alarm_shafaq), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(shade))
    }
}

@Composable
internal fun GlassAlarmBell(phase: State<Float>, diameter: Dp) {
    Box(Modifier.size(diameter).drawWithCache {
        val radius = size.minDimension / 2
        val glow = Brush.radialGradient(
            0f to Color(0xBFFFBC71), .4f to Color(0x65F46953),
            .64f to Color(0x28AF4797), 1f to Color.Transparent,
            center = Offset(radius, radius), radius = (radius * 4f).coerceAtLeast(1f)
        )
        val lens = Brush.verticalGradient(listOf(
            Color(0x77FFF0CA), Color(0x49EE9162), Color(0x50733864), Color(0x86FFC9AF)
        ))
        val rim = Brush.linearGradient(listOf(
            Color.White, Color(0xFFFFE3BC), Color(0x6AFDE0E8), Color(0xFFFFCBA3)
        ))
        val reflection = Brush.radialGradient(listOf(Color(0xCCFFF8D7), Color.Transparent),
            Offset(radius * .77f, -radius * .16f), radius.coerceAtLeast(1f))
        val ring = Stroke(1.dp.toPx())
        onDrawBehind {
            val pulse = drift(phase.value * 2)
            scale(1.12f, .93f) { drawCircle(glow, radius * 4f, alpha = .85f + .15f * pulse) }
            drawCircle(SunsetGold, radius * (1.37f + pulse * .055f), alpha = .4f - .1f * pulse, style = ring)
            drawCircle(lens, radius)
            drawCircle(reflection, radius)
            drawCircle(rim, radius, style = ring)
        }
    }, contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.Notifications, stringResource(R.string.alarm_ringing), Modifier.size(diameter * .54f).graphicsLayer {
            val cycle = phase.value * 2f % 1f
            rotationZ = if (cycle < .4f) 9f * drift(cycle * 6f) * (1f - cycle / .4f) else 0f
            transformOrigin = TransformOrigin(.5f, .14f)
        }, tint = Color(0xFFFFF3D1))
    }
}

internal fun drift(phase: Float): Float = sin(phase * (PI * 2).toFloat())
