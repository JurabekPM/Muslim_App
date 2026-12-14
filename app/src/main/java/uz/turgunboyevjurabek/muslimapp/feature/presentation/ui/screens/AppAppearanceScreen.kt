package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.data.reminder.ReminderStatus
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.ReminderSettings
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.*
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptivePanes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.CenteredContent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaArtwork
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaPrayer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimeline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isWideTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.menuPageWidth
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.prayerName

private val appearanceSaver = listSaver<AppAppearance, String>(
    save = { value -> listOf(value.mode.name, value.palette.name, value.home.name,
        value.alignment.name, value.schedule?.name.orEmpty(), value.font.name, value.weight.name) },
    restore = { saved ->
        // Older drafts stored the manually chosen panorama in slot 3.
        val values = if (saved.size == 8) saved.take(3) + saved.drop(4) else saved
        AppAppearance(
            mode = AppThemeMode.valueOf(values[0]),
            palette = AppPalette.valueOf(values[1]),
            home = HomeStyle.valueOf(values[2]),
            alignment = PrayerAlignment.valueOf(values[3]),
            schedule = values[4].takeIf(String::isNotEmpty)?.let(HomeScheduleStyle::valueOf),
            font = AppFont.valueOf(values[5]),
            weight = AppFontWeight.valueOf(values[6]),
        )
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppAppearanceScreen(
    initial: AppAppearance,
    region: String?,
    onApply: (AppAppearance) -> Unit,
    onBack: () -> Unit,
    reminderSettings: ReminderSettings = ReminderSettings(),
    reminderStatus: ReminderStatus? = null,
) {
    var draft by rememberSaveable(initial, stateSaver = appearanceSaver) { mutableStateOf(initial) }
    var sample by rememberSaveable { mutableStateOf(AppearanceSample.Home) }
    var showSchedule by rememberSaveable { mutableStateOf(false) }
    val dark = when (draft.mode) {
        AppThemeMode.System -> androidx.compose.foundation.isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val tablet = isTabletWindow()
    val wide = isWideTabletWindow()
    MuslimAppTheme(darkTheme = dark, appearance = draft) {
        Surface(Modifier.fillMaxSize().testTag("appearance-screen")) {
            CenteredContent(menuPageWidth()) {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                    TopAppBar(
                        title = { Text(stringResource(R.string.appearance_title)) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                            }
                        },
                        windowInsets = WindowInsets(0, 0, 0, 0),
                    )
                    val preview: @Composable () -> Unit = {
                        AppearancePreview(
                            draft, region, tablet, reminderSettings, reminderStatus,
                            screen = sample, onScreenSelected = { sample = it },
                            showSchedule = showSchedule, onToggleSchedule = { showSchedule = !showSchedule },
                        )
                    }
                    val options: @Composable () -> Unit = {
                        AppearanceOptions(draft, dark, tablet, wide) { draft = it }
                    }
                    if (wide) {
                        Row(
                            Modifier.weight(1f).padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                                preview()
                            }
                            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
                                options()
                            }
                        }
                    } else {
                        Column(
                            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            preview()
                            options()
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton({ draft = AppAppearance() }, Modifier.weight(1f)) {
                            Text(stringResource(R.string.appearance_restore), textAlign = TextAlign.Center)
                        }
                        Button({ onApply(draft) }, Modifier.weight(1f).testTag("appearance-apply")) {
                            Text(stringResource(R.string.appearance_apply), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceOptions(draft: AppAppearance, dark: Boolean, tablet: Boolean, wide: Boolean, onChange: (AppAppearance) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        AppearanceSection(R.string.appearance_home_style) {
            AppearanceChoices(HomeStyle.entries, draft.home, 2, { onChange(draft.copy(home = it)) })
        }
        AppearanceSection(R.string.appearance_alignment) {
            AppearanceChoices(PrayerAlignment.entries, draft.alignment, 3, { onChange(draft.copy(alignment = it)) })
        }
        AppearanceSection(R.string.appearance_schedule) {
            AppearanceChoices(HomeScheduleStyle.entries, draft.scheduleStyle(tablet), 2, { onChange(draft.copy(schedule = it)) })
        }
        AppearanceSection(R.string.theme) {
            AppearanceChoices(AppPalette.entries, draft.palette, 3, { onChange(draft.copy(palette = it)) }) { palette ->
                val swatch = palette.colors(dark)
                val page = swatch?.page ?: if (dark) Color(0xFF101820) else Color(0xFFF8F8F5)
                val accent = swatch?.accent ?: Color(0xFFF2D27C)
                Row(Modifier.fillMaxWidth().height(27.dp).clip(RoundedCornerShape(7.dp))) {
                    Box(Modifier.weight(2f).fillMaxHeight().background(page))
                    Box(Modifier.weight(1f).fillMaxHeight().background(accent))
                    Box(Modifier.weight(1f).fillMaxHeight().background(swatch?.artworkShade ?: Color(0xFF24354D)))
                }
            }
        }
        AppearanceSection(R.string.appearance_mode) {
            ThemeModeOptions(draft.mode) { onChange(draft.copy(mode = it)) }
        }
        AppearanceSection(R.string.appearance_typography) {
            AdaptivePanes(
                sideBySide = wide && LocalDensity.current.fontScale < 1.4f,
                stackedSpacing = 7.dp,
                first = {
                    AppearanceDropdown(R.string.appearance_font_family, AppFont.entries, draft.font) {
                        onChange(draft.copy(font = it))
                    }
                },
                second = {
                    AppearanceDropdown(R.string.appearance_font_weight, AppFontWeight.entries, draft.weight) {
                        onChange(draft.copy(weight = it))
                    }
                },
            )
        }
    }
}

@Composable
private fun AppearancePreview(
    appearance: AppAppearance,
    region: String?,
    tablet: Boolean,
    reminderSettings: ReminderSettings,
    reminderStatus: ReminderStatus?,
    screen: AppearanceSample,
    onScreenSelected: (AppearanceSample) -> Unit,
    showSchedule: Boolean,
    onToggleSchedule: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppearanceDropdown(R.string.appearance_preview, AppearanceSample.entries, screen, onScreenSelected)
        if (screen != AppearanceSample.Home) {
            OtherAppearanceSample(screen, region, reminderSettings, reminderStatus)
            return@Column
        }
        val colors = MaterialTheme.colorScheme
        val interval = remember { PrayerInterval(.4134f, 105L) }
        val slots = remember {
            listOf("Bomdod" to "06:06", "Quyosh" to "07:29", "Peshin" to "12:10",
                "Asr" to "15:09", "Shom" to "16:54", "Xufton" to "18:14")
        }
        val (name, time) = slots[2]
        Surface(shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
            Column(Modifier.fillMaxWidth()) {
                Box {
                    if (appearance.home == HomeStyle.Panorama) {
                        PanoramaArtwork(name, Modifier.matchParentSize(), backdrop = colors.surfaceContainerLow)
                    }
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.prayer_times), style = MaterialTheme.typography.titleSmall)
                        if (appearance.home == HomeStyle.Panorama) {
                            PanoramaPrayer(prayerName(name), time, region, interval, "Asr")
                        } else {
                            FeaturedPrayerCard(Bugungi(featuredPrayer = name, featuredTime = time), interval, "Asr")
                        }
                    }
                }
                TextButton(
                    onToggleSchedule,
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp).testTag("appearance-schedule-preview-toggle"),
                ) {
                    Text(
                        stringResource(R.string.prayer_schedule),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Icon(if (showSchedule) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null)
                }
                AnimatedVisibility(showSchedule) {
                    Box(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp).testTag("appearance-schedule-preview")) {
                        if (appearance.scheduleStyle(tablet) == HomeScheduleStyle.SoftCard) {
                            Surface(shape = RoundedCornerShape(17.dp), color = colors.surfaceContainerHigh) {
                                Box(Modifier.padding(8.dp)) { PrayerTimeline(slots, 2) }
                            }
                        } else {
                            PrayerTimeline(slots, 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSection(@androidx.annotation.StringRes label: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun <T : AppearanceChoice> AppearanceChoices(
    values: List<T>,
    selected: T,
    columns: Int,
    onSelect: (T) -> Unit,
    artwork: (@Composable (T) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale
        val count = if (maxWidth < 300.dp || (maxWidth < 420.dp && fontScale >= 1.4f)) minOf(2, columns) else columns
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            for (line in values.chunked(count)) {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    line.forEach { option ->
                        val active = option == selected
                        val shape = RoundedCornerShape(12.dp)
                        Surface(
                            modifier = Modifier.weight(1f).fillMaxHeight().clip(shape)
                                .selectable(active, role = Role.RadioButton) { onSelect(option) },
                            shape = shape,
                            border = BorderStroke(1.dp, if (active) colors.tertiary else colors.outlineVariant),
                            color = if (active) colors.secondaryContainer else colors.surfaceContainerLow,
                            contentColor = if (active) colors.onSecondaryContainer else colors.onSurface,
                        ) {
                            Column(
                                Modifier.heightIn(min = 48.dp).padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                            ) {
                                artwork?.invoke(option)
                                Text(stringResource(option.label), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    repeat(count - line.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun <T : AppearanceChoice> AppearanceDropdown(
    @androidx.annotation.StringRes label: Int,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(stringResource(label), style = MaterialTheme.typography.labelSmall)
                Text(stringResource(selected.label), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.Default.KeyboardArrowDown, null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    onClick = { open = false; onSelect(option) },
                    modifier = Modifier.testTag("appearance-option-${option.label}"),
                )
            }
        }
    }
}
