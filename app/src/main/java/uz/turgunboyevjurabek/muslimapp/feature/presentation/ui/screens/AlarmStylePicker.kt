package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.WaveColor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale

private val WaveColor.label: Int get() = when (this) {
    WaveColor.Sunset -> R.string.alarm_color_sunset
    WaveColor.Jade -> R.string.alarm_color_jade
    WaveColor.Amber -> R.string.alarm_color_amber
    WaveColor.Lilac -> R.string.alarm_color_lilac
}

@Composable
internal fun alarmStyleSummary(wave: Boolean, color: WaveColor): String = stringResource(
    R.string.alarm_style_summary,
    stringResource(if (wave) R.string.alarm_style_shom else R.string.alarm_style_classic),
    stringResource(color.label),
)

@Composable
internal fun AlarmStyleRow(wave: Boolean, color: WaveColor, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().testTag("alarm-style-row").pressScale(rememberPressScale(interaction))
        .clip(RoundedCornerShape(20.dp)).background(colors.surfaceContainerLow)
        .clickable(interaction, null, role = Role.Button, onClick = onOpen)
        .padding(12.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(SunsetPlum)) {
            Image(painterResource(if (wave) R.drawable.shom_sky else R.drawable.reminder_shom),
                null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alpha = if (wave) 1f else .65f)
            if (wave) {
                Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(21.dp)
                    .background(paletteBrush(color), waveShape))
            } else {
                Icon(painterResource(R.drawable.ic_reminder_bell), null, Modifier.align(Alignment.Center)
                    .size(30.dp).background(paletteBrush(color), CircleShape)
                    .border(1.dp, Color(color.palette.halo), CircleShape).padding(5.dp), tint = Color.White)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.alarm_lock_style), style = MaterialTheme.typography.titleMedium)
            Text(alarmStyleSummary(wave, color), color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(painterResource(R.drawable.ic_chevron_down), null, Modifier.size(20.dp).rotate(-90f),
            tint = colors.onSurfaceVariant)
    }
}

@Composable
internal fun StyleOptions(wave: Boolean, onSelect: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup().background(MaterialTheme.colorScheme.surfaceContainer,
        RoundedCornerShape(21.dp)).padding(4.dp)) {
        listOf(false, true).forEach { animated ->
            val colors = MaterialTheme.colorScheme
            val selected = animated == wave
            val interaction = remember { MutableInteractionSource() }
            val fill by animateColorAsState(if (selected) colors.secondaryContainer else Color.Transparent,
                label = "Style selection")
            Row(Modifier.weight(1f).testTag(if (animated) "alarm-style-wave" else "alarm-style-classic")
                .pressScale(rememberPressScale(interaction)).background(fill, RoundedCornerShape(17.dp))
                .selectable(selected, interaction, null, role = Role.RadioButton) { onSelect(animated) }
                .heightIn(min = 48.dp).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically) {
                val tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
                if (selected) Icon(painterResource(R.drawable.ic_menu_check), null, Modifier.size(17.dp), tint = tint)
                Text(stringResource(if (animated) R.string.alarm_style_shom else R.string.alarm_style_classic),
                    color = tint, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun AlarmColorOptions(wave: Boolean, color: WaveColor, onSelect: (WaveColor) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(stringResource(R.string.alarm_palette_title), style = MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WaveColor.entries.forEach { choice ->
            val selected = color == choice
            val interaction = remember { MutableInteractionSource() }
            val stroke by animateColorAsState(if (selected) colors.onSurface else Color.Transparent,
                label = "Palette selection")
            Column(Modifier.weight(1f).testTag("alarm-color-${choice.key}")
                .pressScale(rememberPressScale(interaction))
                .selectable(selected, interaction, null, role = Role.RadioButton) { onSelect(choice) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.fillMaxWidth().height(52.dp).border(2.dp, stroke, RoundedCornerShape(18.dp))
                    .padding(4.dp).clip(RoundedCornerShape(14.dp)).background(Color(choice.palette.halo))) {
                    Spacer(Modifier.matchParentSize().background(paletteBrush(choice),
                        if (wave) waveShape else RectangleShape))
                    if (selected) Icon(painterResource(R.drawable.ic_menu_check), null,
                        Modifier.align(Alignment.Center).size(24.dp).background(Color(choice.palette.ink).copy(alpha = .75f),
                            CircleShape).padding(4.dp), tint = Color.White)
                }
                Text(stringResource(choice.label), style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.onSurface else colors.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun paletteBrush(color: WaveColor) = remember(color) {
    Brush.verticalGradient(color.palette.depth.map { Color(it) })
}

private val waveShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, h * .38f)
    cubicTo(w * .26f, h * .85f, w * .45f, -h * .30f, w * .72f, h * .12f)
    cubicTo(w * .84f, h * .33f, w * .92f, h * .38f, w, h * .2f)
    lineTo(w, h)
    lineTo(0f, h)
    close()
}
