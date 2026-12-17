package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.daily.Bugungi
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.PrayerInterval
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.*
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.rememberAppearanceReveal
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.AdaptivePanes
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.CenteredContent
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustAnchor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.FeaturedPrayerCard
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaArtwork
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PanoramaPrayer
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.PrayerTimeline
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.dustAnchor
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
) {
    var draft by rememberSaveable(initial, stateSaver = appearanceSaver) { mutableStateOf(initial) }
    var section by rememberSaveable { mutableStateOf(AppearanceSectionTab.Home) }
    var showSchedule by rememberSaveable { mutableStateOf(false) }
    var displayedMode by remember(initial) { mutableStateOf(draft.mode) }
    var displayedPalette by remember(initial) { mutableStateOf(draft.palette) }
    val systemDark = isSystemInDarkTheme()
    val dark = displayedMode.isDark(systemDark)
    val reveal = rememberAppearanceReveal()
    val displayedAppearance = draft.copy(mode = displayedMode, palette = displayedPalette)
    fun selectColors(next: AppAppearance, anchor: Offset?) {
        if (next == draft) return
        draft = next
        val colorsChanged = next.mode.isDark(systemDark) != dark || next.palette != displayedPalette
        reveal.change(anchor, colorsChanged) {
            displayedMode = next.mode
            displayedPalette = next.palette
        }
    }
    val tablet = isTabletWindow()
    val wide = isWideTabletWindow()
    MuslimAppTheme(darkTheme = dark, appearance = displayedAppearance) {
        Surface(Modifier.fillMaxSize().testTag("appearance-screen").then(reveal.modifier())) {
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
                    val modePicker: @Composable () -> Unit = {
                        AppearanceSection(R.string.appearance_mode) {
                            AppearanceChoices(
                                AppThemeMode.entries, displayedMode, 3, trackAnchor = true,
                                onSelect = { mode, anchor -> selectColors(draft.copy(mode = mode), anchor) },
                            )
                        }
                    }
                    val preview: @Composable () -> Unit = {
                        AppearancePreview(
                            draft, region, tablet,
                            showSchedule = showSchedule, onToggleSchedule = { showSchedule = !showSchedule },
                        )
                    }
                    val options: @Composable () -> Unit = {
                        AppearanceTabs(section) { section = it }
                        Spacer(Modifier.height(12.dp))
                        AppearanceOptions(
                            draft = displayedAppearance, section = section, dark = dark, tablet = tablet, wide = wide,
                            onPalette = { palette, anchor -> selectColors(draft.copy(palette = palette), anchor) },
                            onChange = { draft = it.copy(mode = draft.mode, palette = draft.palette) },
                        )
                    }
                    if (wide) {
                        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) { modePicker() }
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
                            modePicker()
                            preview()
                            Column { options() }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton({ selectColors(AppAppearance(), null) }, Modifier.weight(1f)) {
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

private fun AppThemeMode.isDark(systemDark: Boolean): Boolean = when (this) {
    AppThemeMode.System -> systemDark
    AppThemeMode.Light -> false
    AppThemeMode.Dark -> true
}

private enum class AppearanceSectionTab(@androidx.annotation.StringRes val label: Int) {
    Home(R.string.appearance_section_home),
    Colors(R.string.appearance_section_colors),
    Text(R.string.appearance_section_text),
}

@Composable
private fun AppearanceTabs(selected: AppearanceSectionTab, onSelect: (AppearanceSectionTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(15.dp)
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).background(colors.surfaceContainerHigh, shape)
            .padding(3.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (option in AppearanceSectionTab.entries) {
            val active = option == selected
            val tabShape = RoundedCornerShape(12.dp)
            Box(
                Modifier.weight(if (option == AppearanceSectionTab.Home) 1.25f else 1f).fillMaxHeight()
                    .heightIn(min = 48.dp).clip(tabShape)
                    .background(if (active) colors.surfaceContainerLow else Color.Transparent)
                    .selectable(active, role = Role.Tab) { onSelect(option) }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(option.label),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) colors.onSurface else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AppearanceOptions(
    draft: AppAppearance,
    section: AppearanceSectionTab,
    dark: Boolean,
    tablet: Boolean,
    wide: Boolean,
    onPalette: (AppPalette, Offset?) -> Unit,
    onChange: (AppAppearance) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        when (section) {
            AppearanceSectionTab.Home -> HomeAppearanceOptions(draft, tablet, onChange)
            AppearanceSectionTab.Colors -> AppearancePaletteOptions(draft.palette, dark, onPalette)
            AppearanceSectionTab.Text -> AdaptivePanes(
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
private fun HomeAppearanceOptions(draft: AppAppearance, tablet: Boolean, onChange: (AppAppearance) -> Unit) {
    AppearanceSection(R.string.appearance_home_style) {
        AppearanceChoices(HomeStyle.entries, draft.home, 2, { value, _ -> onChange(draft.copy(home = value)) })
    }
    AppearanceSection(R.string.appearance_alignment) {
        AppearanceChoices(PrayerAlignment.entries, draft.alignment, 3, { value, _ -> onChange(draft.copy(alignment = value)) })
    }
    AppearanceSection(R.string.appearance_schedule) {
        AppearanceChoices(HomeScheduleStyle.entries, draft.scheduleStyle(tablet), 2, { value, _ -> onChange(draft.copy(schedule = value)) })
    }
}

@Composable
private fun AppearancePaletteOptions(selected: AppPalette, dark: Boolean, onSelect: (AppPalette, Offset?) -> Unit) {
    AppearanceSection(R.string.theme) {
        AppearanceChoices(AppPalette.entries, selected, 3, onSelect, trackAnchor = true) { palette ->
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
}

@Composable
private fun AppearancePreview(
    appearance: AppAppearance,
    region: String?,
    tablet: Boolean,
    showSchedule: Boolean,
    onToggleSchedule: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val colors = MaterialTheme.colorScheme
        val interval = remember { PrayerInterval(.4134f, 105L) }
        val slots = remember {
            listOf("Bomdod" to "06:06", "Quyosh" to "07:29", "Peshin" to "12:10",
                "Asr" to "15:09", "Shom" to "16:54", "Xufton" to "18:14")
        }
        val (name, time) = slots[2]
        Surface(Modifier.testTag("appearance-home-preview"), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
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
    onSelect: (T, Offset?) -> Unit,
    trackAnchor: Boolean = false,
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
                        val anchor = if (trackAnchor) remember(option) { DustAnchor() } else null
                        Surface(
                            modifier = Modifier.weight(1f).fillMaxHeight().clip(shape)
                                .then(if (anchor != null) Modifier.dustAnchor(anchor) else Modifier)
                                .selectable(active, role = Role.RadioButton) { onSelect(option, anchor?.centerInWindow()) },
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
