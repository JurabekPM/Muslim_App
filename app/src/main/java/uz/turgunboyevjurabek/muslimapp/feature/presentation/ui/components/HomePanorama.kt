package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalAppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.PrayerAlignment
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prayerClockStyle
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.AnimatedValueText
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerPrismAccent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberSunsetProgressPhase
import kotlin.math.sin

internal fun ColorScheme.countdownFill(): Pair<Color, Color> =
    if (surface.luminance() < .30f) {
        lerp(surfaceContainerHigh, tertiary, .25f) to lerp(surfaceContainerHigh, tertiary, .14f)
    } else {
        lerp(secondaryContainer, tertiary, .34f) to lerp(secondaryContainer, tertiary, .16f)
    }

@Composable
internal fun PanoramaArtwork(
    prayer: String?,
    modifier: Modifier = Modifier,
    backdrop: Color = MaterialTheme.colorScheme.background,
    shadeEnd: Boolean = false,
    artworkPrism: State<Float>? = null,
) {
    val appearance = LocalAppAppearance.current
    val tablet = isTabletWindow()
    val page = backdrop
    val reversed = appearance.alignment == PrayerAlignment.End
    val tint = MaterialTheme.colorScheme.tertiary
    Box(modifier.clipToBounds()) {
        val artwork = if (shadeEnd) Modifier.fillMaxWidth(.66f).fillMaxHeight().align(Alignment.CenterStart)
        else Modifier.matchParentSize()
        PrayerArtworkImage(prayer, artwork, mirrored = reversed)
        Box(Modifier.matchParentSize().drawWithCache {
            val artWidth = if (shadeEnd) size.width * .66f else size.width
            val scrim = if (appearance.alignment == PrayerAlignment.Center) {
                Brush.radialGradient(
                    listOf(page.copy(alpha = .95f), page.copy(alpha = if (tablet) .60f else .70f), Color.Transparent),
                    center = Offset(artWidth / 2f, size.height * .57f),
                    radius = artWidth * .62f,
                )
            } else {
                Brush.horizontalGradient(
                    0f to page.copy(alpha = .94f),
                    .28f to page.copy(alpha = if (tablet) .78f else .82f),
                    .53f to page.copy(alpha = if (tablet) .32f else .49f),
                    (if (tablet) .79f else .91f) to Color.Transparent,
                    startX = if (reversed) artWidth else 0f, endX = if (reversed) 0f else artWidth,
                )
            }
            val fade = Brush.verticalGradient(
                0f to page.copy(alpha = if (tablet) .76f else .87f),
                (if (tablet) .20f else .26f) to Color.Transparent,
                (if (tablet) .74f else .61f) to Color.Transparent,
                (if (tablet) .99f else .96f) to page,
            )
            val endShade = if (shadeEnd) {
                val rtl = layoutDirection == LayoutDirection.Rtl
                Brush.horizontalGradient(
                    (if (tablet) .53f else .43f) to Color.Transparent,
                    (if (tablet) .62f else .57f) to page.copy(alpha = if (tablet) .67f else .87f),
                    .66f to page,
                    startX = if (rtl) size.width else 0f,
                    endX = if (rtl) 0f else size.width,
                )
            } else null
            onDrawBehind {
                drawRect(scrim)
                drawRect(fade)
                endShade?.let { drawRect(it) }
            }
        })
        if (artworkPrism != null) {
            Box(
                artwork.prayerPrismAccent(artworkPrism, tint, "prayer_prism_panorama_artwork", featherEdges = true),
            )
        }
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
    compact: Boolean = false,
    progressPrism: State<Float>? = null,
) {
    val appearance = LocalAppAppearance.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().padding(vertical = if (compact) 8.dp else 14.dp).testTag("panorama-prayer"),
        horizontalAlignment = appearance.alignment.horizontal,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        AnimatedValueText(name, style = MaterialTheme.typography.titleLarge, color = scheme.onBackground)
        time?.let {
            val clock = if (compact) MaterialTheme.typography.displaySmall else MaterialTheme.typography.displayMedium
            AnimatedValueText(it, style = appearance.prayerClockStyle(clock), color = scheme.onBackground)
        }
        region?.takeIf { it.isNotBlank() }?.let { label ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                androidx.compose.material3.Icon(painterResource(R.drawable.ic_qibla_location), null, Modifier.size(14.dp), tint = scheme.onSurfaceVariant)
                Text(label, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            }
        }
        if (interval != null && nextName != null) {
            Spacer(Modifier.height(6.dp))
            LiquidCountdown(interval, nextName, progressPrism)
        }
    }
}

@Composable
private fun LiquidCountdown(interval: PrayerInterval, nextName: String, progressPrism: State<Float>?) {
    val alignment = LocalAppAppearance.current.alignment
    val colors = MaterialTheme.colorScheme
    val darkGlass = colors.surface.luminance() < .30f
    val (accent, endTint) = remember(colors) { colors.countdownFill() }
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
    val textStyle = MaterialTheme.typography.labelLarge
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val buttonSize = maxOf(48.dp, with(density) { textStyle.lineHeight.toDp() } + 18.dp)
    val textInset = 16.dp
    BoxWithConstraints(
        Modifier.fillMaxWidth(),
        contentAlignment = when (alignment) {
            PrayerAlignment.Start -> Alignment.CenterStart
            PrayerAlignment.Center -> Alignment.Center
            PrayerAlignment.End -> Alignment.CenterEnd
        },
    ) {
        val room = with(density) { (maxWidth - buttonSize - textInset).roundToPx().coerceAtLeast(1) }
        val textLayout = remember(textMeasurer, content, textStyle, room) {
            textMeasurer.measure(content, textStyle, constraints = Constraints(maxWidth = room))
        }
        val measuredWidth = with(density) { textLayout.size.width.toDp() }
        val measuredHeight = with(density) { textLayout.size.height.toDp() }
        val end = buttonSize + textInset + measuredWidth
        val targetWidth by animateDpAsState(end.coerceAtMost(maxWidth), tween(210), label = "Countdown text width")
        val width = (buttonSize + (targetWidth - buttonSize) * expansion.value)
            .coerceIn((buttonSize - 3.dp).coerceAtMost(maxWidth), maxWidth)
        val expandedHeight = maxOf(buttonSize, measuredHeight + 16.dp)
        val height = buttonSize + (expandedHeight - buttonSize) * expansion.value.coerceIn(0f, 1f)
        Box(
            Modifier.height(expandedHeight + 6.dp).wrapContentHeight(Alignment.CenterVertically)
                .width(width).height(height)
                .graphicsLayer { scaleY = 1f - ((expansion.value - 1f).coerceAtLeast(0f) * .4f) }
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .prayerPrismAccent(progressPrism, accent, "prayer_prism_prayer_progress", featherEdges = true)
                .drawWithCache {
                    val base = Brush.verticalGradient(
                        0f to lerp(colors.surfaceContainerHigh, Color.White, if (darkGlass) .09f else .24f).copy(alpha = .88f),
                        .42f to colors.surfaceContainerHigh.copy(alpha = .89f),
                        1f to colors.surfaceContainer.copy(alpha = .93f),
                    )
                    val progress = fraction.value.coerceIn(0f, 1f)
                    val extent = size.width * progress
                    val rtl = layoutDirection == LayoutDirection.Rtl
                    val edge = if (rtl) size.width - extent else extent
                    val start = if (rtl) size.width else 0f
                    val solid = if (extent > 0f) 1f - (20.dp.toPx() / extent).coerceAtMost(.75f) else 0f
                    val fill = Brush.horizontalGradient(
                        0f to accent,
                        solid to endTint,
                        1f to if (progress == 1f) endTint else endTint.copy(alpha = 0f),
                        startX = start,
                        endX = edge,
                    )
                    val rim = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = if (darkGlass) .28f else .50f),
                        .42f to Color.White.copy(alpha = .05f),
                        1f to Color.White.copy(alpha = .20f),
                    )
                    val glowRadius = size.height * .66f
                    val glowBounds = Offset(-glowRadius, -glowRadius)
                    val glowSize = Size(glowRadius * 2f, glowRadius * 2f)
                    val glow = Brush.radialGradient(
                        listOf(Color.White, Color.Transparent), center = Offset.Zero, radius = glowRadius,
                    )
                    onDrawBehind {
                        drawRect(base)
                        val reveal = expansion.value.coerceIn(0f, 1f)
                        if (reveal > 0f && extent > 0f) {
                            val filled = if (rtl) Offset(edge, 0f) else Offset.Zero
                            drawRect(fill, topLeft = filled, size = Size(extent, size.height),
                                alpha = reveal)
                            val wave = sin((motion?.value ?: 0f) * 6.283185f)
                            val shine = if (darkGlass) .17f + .07f * wave else .33f + .13f * wave
                            translate(edge + wave * 8.dp.toPx(), size.height * .27f) {
                                drawRect(glow, glowBounds, glowSize, alpha = shine * reveal)
                            }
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
                val horizontal = if (iconOnEnd) Alignment.End else Alignment.Start
                Box(
                    Modifier.matchParentSize().padding(
                        start = if (iconOnEnd) textInset else buttonSize,
                        end = if (iconOnEnd) buttonSize else textInset,
                    ),
                    contentAlignment = if (iconOnEnd) Alignment.CenterEnd else Alignment.CenterStart,
                ) {
                    Text(
                        content,
                        Modifier.wrapContentWidth(horizontal, unbounded = true).width(measuredWidth)
                            .graphicsLayer { alpha = textAlpha.value }
                            .testTag("liquid-countdown-value"),
                        style = textStyle,
                        color = colors.onSurface,
                        textAlign = if (iconOnEnd) TextAlign.End else TextAlign.Start,
                    )
                }
            }
        }
    }
}
