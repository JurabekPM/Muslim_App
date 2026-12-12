package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale

@Composable
internal fun AlarmStylePicker(useShom: Boolean, onSelect: (Boolean) -> Unit) {
    Text(stringResource(R.string.alarm_lock_style), Modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StyleChoice(shom = false, selected = !useShom, modifier = Modifier.weight(1f)) { onSelect(false) }
        StyleChoice(shom = true, selected = useShom, modifier = Modifier.weight(1f)) { onSelect(true) }
    }
}

@Composable
private fun StyleChoice(shom: Boolean, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val fill by animateColorAsState(if (selected) colors.secondaryContainer else colors.surfaceContainer,
        label = "Lock screen selection")
    val stroke by animateColorAsState(if (selected) colors.tertiary else colors.outlineVariant,
        label = "Lock screen border")
    Surface(
        modifier.pressScale(rememberPressScale(interaction))
            .selectable(selected, interaction, null, role = Role.RadioButton, onClick = onClick),
        color = fill, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, stroke),
    ) {
        Column(Modifier.padding(5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(13.dp)).background(SunsetPlum)) {
                Image(painterResource(if (shom) R.drawable.shom_sky else R.drawable.reminder_shom),
                    null, Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop, alignment = BiasAlignment(0f, .07f), alpha = if (shom) 1f else .54f)
                if (shom) {
                    Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(22.dp)
                        .background(waveTint, waveShape))
                } else {
                    Icon(Icons.Filled.Notifications, null, Modifier.align(Alignment.TopCenter).padding(top = 5.dp)
                        .size(29.dp).background(SunsetGold.copy(alpha = .25f), CircleShape).padding(5.dp), tint = SunsetIvory)
                    Spacer(Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).width(68.dp).height(9.dp)
                        .background(buttonTint, CircleShape))
                }
                if (selected) Icon(painterResource(R.drawable.ic_menu_check), null, Modifier.align(Alignment.TopEnd)
                    .padding(4.dp).size(18.dp).background(fill, CircleShape).padding(3.dp), tint = colors.onSecondaryContainer)
            }
            Text(stringResource(if (shom) R.string.alarm_style_shom else R.string.alarm_style_classic),
                Modifier.padding(top = 5.dp, bottom = 2.dp), textAlign = TextAlign.Center,
                color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                style = MaterialTheme.typography.titleSmall)
        }
    }
}

private val buttonTint = Brush.verticalGradient(listOf(Color(0xFFBDEEFF), Color(0xFF138BF0), Color(0xFF0665C8)))
private val waveTint = Brush.verticalGradient(listOf(Color(0xFFFFD299), Color(0xFF8F3A5D), Color(0xFF311839)))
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
