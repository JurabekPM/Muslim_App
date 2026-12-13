package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaArtwork
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaPrayer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimeline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isWideTabletWindow
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.prayerName

private val appearanceSaver = listSaver<AppAppearance, String>(
    save = { value -> listOf(value.mode.name, value.palette.name, value.home.name, value.panorama.name,
        value.alignment.name, value.schedule?.name.orEmpty(), value.font.name, value.weight.name) },
    restore = { values -> AppAppearance(
        AppThemeMode.valueOf(values[0]), AppPalette.valueOf(values[1]), HomeStyle.valueOf(values[2]),
        HomePanorama.valueOf(values[3]), PrayerAlignment.valueOf(values[4]),
        values[5].takeIf(String::isNotEmpty)?.let(HomeScheduleStyle::valueOf),
        AppFont.valueOf(values[6]), AppFontWeight.valueOf(values[7]),
    ) },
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
    val dark = when (draft.mode) {
        AppThemeMode.System -> androidx.compose.foundation.isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val tablet = isTabletWindow()
    val wide = isWideTabletWindow()
    MuslimAppTheme(darkTheme = dark, appearance = draft, updateSystemBars = false) {
        Surface(Modifier.fillMaxSize().testTag("appearance-screen")) {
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
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    AdaptivePanes(
                        wide, 20.dp, firstWeight = 1f,
                        first = { AppearancePreview(draft, region, tablet, reminderSettings, reminderStatus) },
                        second = {
                            Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                                AppearanceSection(R.string.appearance_home_style) {
                                    AppearanceChoices(HomeStyle.entries, draft.home, 2, { draft = draft.copy(home = it) })
                                }
                                if (draft.home == HomeStyle.Panorama) {
                                    AppearanceSection(R.string.appearance_landscape) {
                                        AppearanceChoices(HomePanorama.entries, draft.panorama, 3, { draft = draft.copy(panorama = it) }) { scene ->
                                            Image(painterResource(scene.image), null, Modifier.fillMaxWidth().height(38.dp).clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd)
                                        }
                                    }
                                }
                                AppearanceSection(R.string.appearance_alignment) {
                                    AppearanceChoices(PrayerAlignment.entries, draft.alignment, 3, { draft = draft.copy(alignment = it) })
                                }
                                AppearanceSection(R.string.appearance_schedule) {
                                    AppearanceChoices(HomeScheduleStyle.entries, draft.scheduleStyle(tablet), 2, { draft = draft.copy(schedule = it) })
                                }
                                AppearanceSection(R.string.appearance_palette) {
                                    AppearanceChoices(AppPalette.entries, draft.palette, 3, { draft = draft.copy(palette = it) }) { palette ->
                                        val swatch = palette.colors(dark)
                                        val p = swatch?.page ?: if (dark) Color(0xFF101820) else Color(0xFFF8F8F5)
                                        val a = swatch?.accent ?: Color(0xFFF2D27C)
                                        Row(Modifier.fillMaxWidth().height(27.dp).clip(RoundedCornerShape(7.dp))) {
                                            Box(Modifier.weight(2f).fillMaxHeight().background(p))
                                            Box(Modifier.weight(1f).fillMaxHeight().background(a))
                                            Box(Modifier.weight(1f).fillMaxHeight().background(swatch?.artworkShade ?: Color(0xFF24354D)))
                                        }
                                    }
                                }
                                AppearanceSection(R.string.appearance_mode) {
                                    ThemeModeOptions(draft.mode) { draft = draft.copy(mode = it) }
                                }
                                AppearanceSection(R.string.appearance_typography) {
                                    AppearanceDropdown(R.string.appearance_font_family, AppFont.entries, draft.font) { draft = draft.copy(font = it) }
                                    AppearanceDropdown(R.string.appearance_font_weight, AppFontWeight.entries, draft.weight) { draft = draft.copy(weight = it) }
                                }
                            }
                        },
                    )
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

@Composable
private fun AppearancePreview(
    appearance: AppAppearance,
    region: String?,
    tablet: Boolean,
    reminderSettings: ReminderSettings,
    reminderStatus: ReminderStatus?,
) {
    var screen by rememberSaveable { mutableStateOf(AppearanceSample.Home) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppearanceDropdown(R.string.appearance_preview, AppearanceSample.entries, screen) { screen = it }
        if (screen != AppearanceSample.Home) {
            OtherAppearanceSample(screen, region, reminderSettings, reminderStatus)
            return@Column
        }
        val color = MaterialTheme.colorScheme
        val interval = remember { PrayerInterval(.4134f, 105L) }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(color.surfaceContainerLow)) {
            if (appearance.home == HomeStyle.Panorama) {
                PanoramaArtwork(Modifier.fillMaxWidth().height(223.dp))
            }
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(stringResource(R.string.prayer_times), style = MaterialTheme.typography.titleSmall)
                if (appearance.home == HomeStyle.Panorama) {
                    PanoramaPrayer(prayerName("Peshin"), "12:10", region, interval, "Asr")
                } else {
                    FeaturedPrayerCard(Bugungi(featuredPrayer = "Peshin", featuredTime = "12:10"), interval, "Asr")
                }
                val slots = remember {
                    listOf("Bomdod" to "06:06", "Quyosh" to "07:29", "Peshin" to "12:10",
                        "Asr" to "15:09", "Shom" to "16:54", "Xufton" to "18:14")
                }
                if (appearance.scheduleStyle(tablet) == HomeScheduleStyle.SoftCard) {
                    Surface(shape = RoundedCornerShape(17.dp), color = color.surfaceContainerHigh) {
                        Box(Modifier.padding(8.dp)) { PrayerTimeline(slots, 2) }
                    }
                } else {
                    PrayerTimeline(slots, 2)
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
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        for (line in values.chunked(columns)) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                line.forEach { option ->
                    val active = option == selected
                    val shape = RoundedCornerShape(12.dp)
                    Surface(
                        modifier = Modifier.weight(1f).clip(shape)
                            .selectable(active, role = Role.RadioButton) { onSelect(option) },
                        shape = shape,
                        border = BorderStroke(1.dp, if (active) colors.tertiary else colors.outlineVariant),
                        color = if (active) colors.secondaryContainer else colors.surfaceContainerLow,
                        contentColor = if (active) colors.onSecondaryContainer else colors.onSurface,
                    ) {
                        Column(Modifier.heightIn(min = 48.dp).padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                            artwork?.invoke(option)
                            Text(stringResource(option.label), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                repeat(columns - line.size) { Spacer(Modifier.weight(1f)) }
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
