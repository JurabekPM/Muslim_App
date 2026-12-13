package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalAppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.PrayerAlignment
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prayerClockStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AnimatedValueText
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase
import kotlin.math.sin

@Composable
internal fun PanoramaArtwork(modifier: Modifier = Modifier) {
    val appearance = LocalAppAppearance.current
    val page = MaterialTheme.colorScheme.background
    val reversed = appearance.alignment == PrayerAlignment.End
    Box(modifier.clipToBounds()) {
        Crossfade(appearance.panorama, Modifier.matchParentSize(), label = "Panorama artwork") { panorama ->
            Image(
                painterResource(panorama.image), null, Modifier.fillMaxSize().graphicsLayer { scaleX = if (reversed) -1f else 1f },
                alignment = BiasAlignment(0.73f, 0f), contentScale = ContentScale.Crop,
            )
        }
        Box(Modifier.matchParentSize().drawWithCache {
            val scrim = if (appearance.alignment == PrayerAlignment.Center) {
                Brush.radialGradient(
                    listOf(page.copy(alpha = .95f), page.copy(alpha = .70f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * .57f),
                    radius = size.width * .62f,
                )
            } else {
                Brush.horizontalGradient(
                    0f to page.copy(alpha = .94f), .28f to page.copy(alpha = .82f),
                    .53f to page.copy(alpha = .49f), .91f to Color.Transparent,
                    startX = if (reversed) size.width else 0f, endX = if (reversed) 0f else size.width,
                )
            }
            val fade = Brush.verticalGradient(
                0f to page.copy(alpha = .87f), .26f to Color.Transparent,
                .61f to Color.Transparent, .96f to page,
            )
            onDrawBehind { drawRect(scrim); drawRect(fade) }
        })
    }
}

@Composable
internal fun PanoramaPrayer(
    name: String,
    time: String?,
    region: String?,
    interval: PrayerInterval?,
    nextName: String?,
    modifier: Modifier = Modifier,
) {
    val appearance = LocalAppAppearance.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = 14.dp).testTag("panorama-prayer"),
        horizontalAlignment = appearance.alignment.horizontal,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        AnimatedValueText(name, style = MaterialTheme.typography.titleLarge, color = scheme.onBackground)
        time?.let {
            AnimatedValueText(it, style = appearance.prayerClockStyle(MaterialTheme.typography.displayMedium), color = scheme.onBackground)
        }
        region?.takeIf { it.isNotBlank() }?.let { label ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                androidx.compose.material3.Icon(painterResource(R.drawable.ic_qibla_location), null, Modifier.size(14.dp), tint = scheme.onSurfaceVariant)
                Text(label, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
        if (interval != null && nextName != null) {
            Spacer(Modifier.height(6.dp))
            LiquidCountdown(interval, nextName)
        }
    }
}

@Composable
private fun LiquidCountdown(interval: PrayerInterval, nextName: String) {
    val alignment = LocalAppAppearance.current.alignment
    val colors = MaterialTheme.colorScheme
    var expanded by rememberSaveable { mutableStateOf(false) }
    val expansion = animateFloatAsState(
        if (expanded) 1f else 0f,
        spring(dampingRatio = .61f, stiffness = Spring.StiffnessMediumLow),
        label = "Glass countdown width",
    )
    val fraction = animateFloatAsState(interval.fraction, tween(650), label = "Glass countdown progress")
    val textAlpha = animateFloatAsState(if (expanded) 1f else 0f, tween(155, if (expanded) 115 else 0), label = "Countdown text")
    val motion = if (expanded) rememberSunsetProgressPhase(5700) else null
    val description = if (expanded) stringResource(R.string.appearance_hide_remaining) else stringResource(R.string.appearance_show_remaining)
    val intervalCaption = interval.remainingCaption(nextName)
    val content = interval.remainingTime()
    val line = with(LocalDensity.current) { MaterialTheme.typography.labelLarge.lineHeight.toDp() }
    val buttonSize = maxOf(46.dp, line + 18.dp)
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(buttonSize + 6.dp),
        contentAlignment = when (alignment) {
            PrayerAlignment.Start -> Alignment.CenterStart
            PrayerAlignment.Center -> Alignment.Center
            PrayerAlignment.End -> Alignment.CenterEnd
        },
    ) {
        val end = (maxWidth - 7.dp).coerceIn(buttonSize, maxOf(buttonSize, 230.dp))
        val width = (buttonSize + (end - buttonSize) * expansion.value).coerceIn(buttonSize - 3.dp, maxWidth.coerceAtLeast(buttonSize))
        Box(
            Modifier.width(width).height(buttonSize)
                .graphicsLayer { scaleY = 1f - ((expansion.value - 1f).coerceAtLeast(0f) * .4f) }
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .drawWithCache {
                    val base = Brush.verticalGradient(
                        0f to lerp(colors.surfaceContainerHigh, Color.White, .24f).copy(alpha = .88f),
                        .42f to colors.surfaceContainerHigh.copy(alpha = .89f),
                        1f to colors.surfaceContainer.copy(alpha = .93f),
                    )
                    val progress = fraction.value.coerceIn(0f, 1f)
                    val extent = size.width * progress
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val edge = if (rtl) size.width - extent else extent
                    val start = if (rtl) size.width else 0f
                    val solid = if (extent > 0f) 1f - (20.dp.toPx() / extent).coerceAtMost(.75f) else 0f
                    val accent = lerp(colors.secondaryContainer, colors.tertiary, .44f)
                    val end = lerp(colors.secondaryContainer, colors.tertiary, .16f)
                    val fill = Brush.horizontalGradient(
                        0f to accent,
                        solid to end,
                        1f to if (progress == 1f) end else end.copy(alpha = 0f),
                        startX = start,
                        endX = edge,
                    )
                    val rim = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = .50f),
                        .42f to Color.White.copy(alpha = .05f),
                        1f to Color.White.copy(alpha = .20f),
                    )
                    onDrawBehind {
                        drawRect(base)
                        val reveal = expansion.value.coerceIn(0f, 1f)
                        if (reveal > 0f && extent > 0f) {
                            val filled = if (rtl) Offset(edge, 0f) else Offset.Zero
                            drawRect(fill, topLeft = filled, size = Size(extent, size.height),
                                alpha = reveal)
                            val wave = sin((motion?.value ?: 0f) * 6.283185f)
                            drawRect(Brush.radialGradient(
                                listOf(Color.White.copy(alpha = (.33f + .13f * wave) * reveal), Color.Transparent),
                                center = Offset(edge + wave * 8.dp.toPx(), size.height * .27f),
                                radius = size.height * .66f,
                            ))
                        }
                        drawRoundRect(rim, cornerRadius = CornerRadius(size.height / 2f), style = Stroke(1.5.dp.toPx()))
                    }
                }
                .clickable(role = Role.Button, onClickLabel = description) { expanded = !expanded }
                .semantics {
                    contentDescription = description
                    if (expanded) stateDescription = intervalCaption
                }
                .testTag("liquid-countdown"),
        ) {
            val iconOnEnd = alignment == PrayerAlignment.End
            Canvas(
                Modifier.width(buttonSize).fillMaxHeight().align(if (iconOnEnd) Alignment.CenterEnd else Alignment.CenterStart),
            ) {
                val radius = 7.dp.toPx()
                val stroke = 1.5.dp.toPx()
                val ink = colors.onSurface
                drawCircle(ink, radius, center, style = Stroke(stroke))
                drawLine(ink, center - Offset(2.5.dp.toPx(), radius + 3.dp.toPx()),
                    center - Offset(-2.5.dp.toPx(), radius + 3.dp.toPx()), stroke, StrokeCap.Round)
                drawLine(ink, center - Offset(0f, 3.5.dp.toPx()), center, stroke, StrokeCap.Round)
                drawLine(ink, center, center + Offset(3.dp.toPx(), 1.4.dp.toPx()), stroke, StrokeCap.Round)
            }
            if (expanded || textAlpha.value > 0f) {
                Text(
                    content,
                    Modifier.align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(start = if (iconOnEnd) 12.dp else buttonSize, end = if (iconOnEnd) buttonSize else 12.dp)
                        .graphicsLayer { alpha = textAlpha.value },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = if (iconOnEnd) TextAlign.End else TextAlign.Start,
                )
            }
        }
    }
}
