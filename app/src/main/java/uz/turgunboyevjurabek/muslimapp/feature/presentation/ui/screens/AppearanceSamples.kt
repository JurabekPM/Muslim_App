package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderStatus
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.qibla.QiblaState
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.AppearanceChoice
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerScheduleRows
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.ScheduleRegion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.scheduleDate

internal enum class AppearanceSample(override val label: Int) : AppearanceChoice {
    Home(R.string.home), Tasbex(R.string.tasbih), Week(R.string.weekly), Month(R.string.monthly),
    Menu(R.string.menu), Reminders(R.string.reminder_title), Qibla(R.string.qibla),
    Mosques(R.string.nearby_mosques), Regions(R.string.regions), Alarm(R.string.alarm_lock_style),
}

@Composable
internal fun OtherAppearanceSample(
    sample: AppearanceSample,
    region: String?,
    reminders: ReminderSettings,
    reminderStatus: ReminderStatus?,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("appearance-other-preview"),
        shape = shape,
        color = colors.surfaceContainerLow,
    ) {
        when (sample) {
            AppearanceSample.Home -> Unit
            AppearanceSample.Alarm -> Box(
                Modifier.fillMaxWidth().height(360.dp).clip(shape).consumeWindowInsets(WindowInsets.safeDrawing),
            ) {
                AlarmSample(reminders.useShom, reminders.waveColor, reminderStatus)
            }
            AppearanceSample.Reminders -> Column {
                Box(Modifier.consumeWindowInsets(WindowInsets.safeDrawing)) {
                    ReminderScenery(reminders, reminderStatus, reminderSettingsColors(), onBack = {})
                }
                Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    SampleRow(stringResource(R.string.reminder_master), R.drawable.ic_reminder_bell)
                    SampleRow(stringResource(R.string.reminder_signal), R.drawable.ic_tasbex_feedback)
                }
            }
            AppearanceSample.Tasbex -> Column(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.tasbih_free_count), style = MaterialTheme.typography.labelLarge)
                Text("33", style = MaterialTheme.typography.displayMedium)
                ShapeCount(112.dp, DpOffset(56.dp, 56.dp), 0.dp, 9.dp, null, null, onClick = {})
            }
            AppearanceSample.Week, AppearanceSample.Month -> Column(
                Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ScheduleRegion(region ?: stringResource(R.string.regions), scheduleDate("13.12.2026"))
                PrayerScheduleRows("06:06", "07:29", "12:10", "15:09", "16:54", "18:14", 30.dp)
            }
            AppearanceSample.Qibla -> Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                val fixture = remember {
                    mutableStateOf(QiblaState(qiblaDirection = 243f, trueHeading = 211f, turn = 32f, reliable = true))
                }
                QiblaCompassDial(fixture, facingQibla = false, maxWidth = 220.dp)
            }
            AppearanceSample.Menu -> Column {
                SampleRow(stringResource(R.string.appearance_title), R.drawable.ic_appearance_palette)
                SampleRow(stringResource(R.string.language), R.drawable.ic_menu_language)
                SampleRow(stringResource(R.string.reminder_title), R.drawable.ic_reminder_bell)
            }
            AppearanceSample.Mosques -> Column {
                SampleRow(stringResource(R.string.mosque_list), R.drawable.ic_mosque_map)
                SampleRow(stringResource(R.string.mosque_unnamed), R.drawable.ic_mosque)
            }
            AppearanceSample.Regions -> Column {
                SampleRow(region ?: stringResource(R.string.regions), R.drawable.ic_qibla_location)
                SampleRow(stringResource(R.string.mosque_regions), R.drawable.ic_mosque_country)
            }
        }
    }
}

@Composable
private fun SampleRow(label: String, icon: Int) {
    ListItem(
        headlineContent = { Text(label, style = MaterialTheme.typography.titleMedium) },
        leadingContent = { Icon(painterResource(icon), null, Modifier.size(22.dp)) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    )
}
