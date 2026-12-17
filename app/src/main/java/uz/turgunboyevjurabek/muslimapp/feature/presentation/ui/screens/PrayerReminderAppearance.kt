package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderStatus
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.label
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.localizedBaseName
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.appLocale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isWideTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppPalette
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFont
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppFontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalAppAppearance
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.prayerClockStyle

internal data class ReminderSettingsColors(
    val tag: String,
    @param:DrawableRes val landscape: Int,
    val backdrop: Color,
    val sheetTop: Color,
    val heroShade: Color,
    val text: Color,
    val secondary: Color,
    val time: Color,
    val tint: Color,
    val rim: Color,
    val highlight: Color,
    val selected: Color,
    val track: Color,
    val actionTop: Color,
    val actionBottom: Color,
    val onAction: Color,
    val heroWash: Color = Color.Transparent,
)

private val Pearl = ReminderSettingsColors(
    "pearl", R.drawable.reminder_pearl_landscape,
    backdrop = Color(0xFFF1EAE1), sheetTop = Color(0xFFE9DECF),
    heroShade = Color(0xFFF6EEE0),
    text = Color(0xFF2D2924), secondary = Color(0xFF574B40), time = Color(0xFF493622),
    tint = Color(0xFFFFFCF6), rim = Color(0xFFFFFDF8),
    highlight = Color(0xFF977243), selected = Color(0xFFF4E2BF),
    track = Color(0xFF7F5D37), actionTop = Color(0xFF775936), actionBottom = Color(0xFF533A23),
    onAction = Color(0xFFFFF9EC),
)

private val Slate = ReminderSettingsColors(
    "slate", R.drawable.reminder_slate_landscape,
    backdrop = Color(0xFF222123), sheetTop = Color(0xFF2C2929),
    heroShade = Color(0xFF292625),
    text = Color(0xFFF3EDE5), secondary = Color(0xFFC8BEB2), time = Color(0xFFE7D9C5),
    tint = Color(0xFF59504A), rim = Color(0xFFA99D91),
    highlight = Color(0xFFB19A7D), selected = Color(0xFF483D35),
    track = Color(0xFF8D7960), actionTop = Color(0xFFB7A68F), actionBottom = Color(0xFF9E8C75),
    onAction = Color(0xFF261F1A),
)

@Composable
internal fun reminderSettingsColors(): ReminderSettingsColors {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < .5f
    val base = if (dark) Slate else Pearl
    if (LocalAppAppearance.current.palette == AppPalette.Classic) return base
    return base.copy(
        backdrop = colors.background, sheetTop = colors.surfaceContainerLow,
        heroShade = lerp(colors.background, colors.surfaceContainerLow, .20f), text = colors.onSurface,
        secondary = colors.onSurfaceVariant, time = lerp(colors.onSurface, colors.primary, .24f),
        tint = colors.surfaceContainerHighest,
        rim = colors.outlineVariant, highlight = colors.tertiary, selected = colors.secondaryContainer,
        track = colors.tertiary, actionTop = lerp(colors.primary, if (dark) Color.White else colors.onSurface, .12f),
        actionBottom = colors.primary, onAction = colors.onPrimary,
        heroWash = colors.primary.copy(alpha = if (dark) .14f else .09f),
    )
}

internal fun Modifier.reminderPanel(colors: ReminderSettingsColors, shape: RoundedCornerShape) =
    clip(shape)
        .background(Brush.verticalGradient(listOf(colors.tint.copy(alpha = .38f), colors.tint.copy(alpha = .18f))))
        .reminderReflection(colors.rim, .12f)
        .border(1.dp, Brush.linearGradient(listOf(colors.rim.copy(alpha = .46f),
            colors.rim.copy(alpha = .13f), colors.rim.copy(alpha = .26f))), shape)

internal fun Modifier.reminderReflection(color: Color, strength: Float) = drawWithCache {
    val glint = Brush.radialGradient(
        listOf(color.copy(alpha = strength), Color.Transparent),
        Offset(size.width * .37f, -size.height * .78f), (size.width * .60f).coerceAtLeast(1f),
    )
    val lower = Brush.verticalGradient(
        .56f to Color.Transparent, 1f to color.copy(alpha = strength * .30f),
    )
    onDrawBehind {
        drawRect(glint)
        drawRect(lower)
    }
}

internal fun Modifier.reminderHighlight(colors: ReminderSettingsColors, amount: Float) = drawWithCache {
    val reflection = Brush.radialGradient(
        listOf(colors.highlight.copy(alpha = .16f), Color.Transparent),
        Offset(size.width * .10f, 0f), (size.width * .65f).coerceAtLeast(1f),
    )
    onDrawBehind {
        if (amount > 0f) {
            drawRect(colors.selected, alpha = amount * .81f)
            drawRect(reflection, alpha = amount)
        }
    }
}

private val HeroFont = FontFamily(Font(R.font.nunito_extrabold, FontWeight.ExtraBold))
private val TimeFont = FontFamily(Font(R.font.alarm_digits, FontWeight(610)))

@Composable
internal fun ReminderScenery(
    settings: ReminderSettings,
    status: ReminderStatus?,
    colors: ReminderSettingsColors,
    onBack: () -> Unit,
) {
    val next = status?.takeIf { settings.enabled && it.allowed }?.next
    val appearance = LocalAppAppearance.current
    val heroFont = HeroFont.takeIf { appearance.font == AppFont.Original }
    val heroWeight = appearance.weight.textWeight(FontWeight.ExtraBold, 120)
    val timeStyle = MaterialTheme.typography.displaySmall
    val originalTime = appearance.font == AppFont.Original && appearance.weight == AppFontWeight.Automatic
    val clock = if (originalTime) {
        timeStyle.copy(fontFamily = TimeFont, fontWeight = FontWeight(610), fontFeatureSettings = "tnum")
    } else {
        appearance.prayerClockStyle(timeStyle)
    }
    val base = colors.backdrop
    val sky = colors.heroShade
    val leftShade = remember(sky) {
        Brush.horizontalGradient(
            0f to sky.copy(alpha = .94f), .47f to sky.copy(alpha = .81f),
            .84f to Color.Transparent,
        )
    }
    val verticalShade = remember(base) {
        Brush.verticalGradient(0f to base.copy(alpha = .18f), .74f to Color.Transparent, 1f to base)
    }
    Box(Modifier.fillMaxWidth().testTag("reminder-hero-${colors.tag}")) {
        Image(painterResource(colors.landscape), null, Modifier.matchParentSize(),
            alignment = BiasAlignment(1f, -.05f), contentScale = ContentScale.Crop)
        if (colors.heroWash.alpha > 0f) Spacer(Modifier.matchParentSize().background(colors.heroWash))
        Spacer(Modifier.matchParentSize().background(leftShade))
        Spacer(Modifier.matchParentSize().background(verticalShade))
        if (isWideTabletWindow()) {
            val edgeShade = remember(base) {
                Brush.horizontalGradient(0f to base, .055f to Color.Transparent, .92f to Color.Transparent, 1f to base)
            }
            Spacer(Modifier.matchParentSize().background(edgeShade))
        }
        Column(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = colors.text)
                }
                Text(stringResource(R.string.reminder_title), Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall, fontFamily = heroFont,
                    fontWeight = heroWeight)
            }
            Column(Modifier.fillMaxWidth(.70f).heightIn(min = 161.dp)
                .padding(start = 22.dp, end = 8.dp, top = 7.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.Center) {
                Text(stringResource(R.string.reminder_next), color = colors.text,
                    style = MaterialTheme.typography.labelLarge)
                Crossfade(next, label = "Next reminder") { reminder ->
                    if (reminder != null) {
                        Column {
                            Text(stringResource(reminder.prayer.label), fontSize = 27.sp, lineHeight = 32.sp,
                                fontFamily = heroFont, fontWeight = heroWeight)
                            Text(reminder.time, color = colors.time, fontSize = 48.sp, lineHeight = 52.sp, style = clock)
                        }
                    } else {
                        Text(reminderSubtitle(settings, status), style = MaterialTheme.typography.titleLarge,
                            fontFamily = heroFont, fontWeight = heroWeight)
                    }
                }
                status?.let {
                    Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(painterResource(R.drawable.ic_qibla_location), null, Modifier.size(17.dp), tint = colors.time)
                        Text(it.region.localizedBaseName(appLocale()), color = colors.text,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = appearance.weight.textWeight(FontWeight.Medium))
                    }
                }
            }
        }
    }
}
