package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.screens

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustAnchor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.DustMotion
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.drawDust
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.dustAnchor
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberDustFeedback
import androidx.compose.runtime.withFrameNanos

import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.displayName
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.Icons
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceFontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.isTabletWindow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.RegionGpsState
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.RegionHierarchy
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.RegionSelection
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.RegionSearchIndex
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.Regions
import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.preferences.SelectRegionViewModel
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.pressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.rememberPressScale
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components.shimmers.ShimmerPlaceholder
import uz.turgunboyevjurabek.muslimapp.R

private const val gpsBadgeExitMillis = 180

@Composable
internal fun RegionSelectionScreen(
    selectRegionViewModel: SelectRegionViewModel,
    findingLocation: Boolean,
    gpsState: RegionGpsState,
    onLocate: () -> Unit,
    onCancelLocation: () -> Unit,
    onManualRegionSaved: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val selection by selectRegionViewModel.selection.collectAsStateWithLifecycle()
    var outgoingSelection by remember { mutableStateOf<RegionSelection?>(null) }
    var groupSlug by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Int?>(null) }

    val group = groupSlug?.let(RegionHierarchy.groupsBySlug::get)
    val displayedSelection = outgoingSelection ?: selection
    val tablet = isTabletWindow()
    val listState = rememberLazyGridState()
    val matching = remember(query, group) {
        when {
            query.isNotBlank() -> RegionSearchIndex.search(
                query,
                candidates = group?.let { listOf(it.region) + it.children } ?: Regions.supported,
            )
            group != null -> listOf(group.region) + group.children
            else -> RegionHierarchy.groups.map { it.region }
        }
    }

    fun showGroup(slug: String?) {
        focusManager.clearFocus()
        keyboard?.hide()
        query = ""
        groupSlug = slug
        listState.requestScrollToItem(0)
    }

    fun goBack() {
        if (group != null) showGroup(null) else onClose()
    }

    BackHandler(enabled = group != null || saving) {
        if (!saving) goBack()
    }

    val gpsDust = rememberDustFeedback()
    val locateAnchor = remember { DustAnchor() }
    val selectionAnchor = remember { DustAnchor() }
    fun saveSelection(next: RegionSelection) {
        if (saving) return
        onCancelLocation()
        saving = true
        message = null
        focusManager.clearFocus()
        keyboard?.hide()
        scope.launch {
            val previous = selection
            try {
                if (previous != next) {
                    val animateBadge = previous?.fromGps == true && !next.fromGps &&
                        listState.layoutInfo.visibleItemsInfo.any { it.key == "location" }
                    if (animateBadge) outgoingSelection = previous
                    selectRegionViewModel.saveRegion(next)
                    if (!next.fromGps && previous?.region?.slug != next.region.slug) onManualRegionSaved()
                    if (animateBadge) delay(gpsBadgeExitMillis.toLong())
                }
                if (next.fromGps && gpsDust != null) {
                    if (selectionAnchor.centerInWindow() == null) withFrameNanos { }
                    val from = locateAnchor.centerInWindow()
                    val to = selectionAnchor.centerInWindow()
                    if (from != null && to != null && gpsDust.play(DustMotion.Transfer, from = from, to = to)) {
                        delay(DustMotion.Transfer.millis.toLong())
                    }
                }
                onClose()
            } catch (_: IOException) {
                message = R.string.region_save_failed
            } finally {
                outgoingSelection = null
                saving = false
            }
        }
    }

    LaunchedEffect(gpsState) {
        if (gpsState is RegionGpsState.Resolved) {
            saveSelection(RegionSelection(gpsState.region, fromGps = true))
        }
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val interaction = remember { MutableInteractionSource() }
            IconButton(
                onClick = ::goBack,
                enabled = !saving,
                modifier = Modifier.pressScale(rememberPressScale(interaction)),
                interactionSource = interaction,
            ) {
                Surface(shape = RoundedCornerShape(13.dp), color = colors.surfaceContainerHigh) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(R.drawable.ic_qibla_back),
                            contentDescription = stringResource(R.string.back),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
            Text(
                stringResource(R.string.regions),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(if (tablet) 2 else 1),
            modifier = Modifier.fillMaxSize(),
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
        ) {
            item(key = "location", span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerHigh,
                    tonalElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp).drawDust(gpsDust, tracksWindow = true),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val selectedRegion: @Composable () -> Unit = {
                            displayedSelection?.let {
                                SelectedRegion(it.region, it.fromGps && outgoingSelection == null, selectionAnchor)
                            }
                        }
                        val locate: @Composable (Modifier) -> Unit = { modifier ->
                            CurrentLocationButton(findingLocation, !saving && !findingLocation, modifier, locateAnchor) {
                                message = null
                                focusManager.clearFocus()
                                keyboard?.hide()
                                onLocate()
                            }
                        }
                        if (tablet) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.weight(1.2f)) { selectedRegion() }
                                locate(Modifier.weight(1f))
                            }
                        } else {
                            selectedRegion()
                            locate(Modifier.fillMaxWidth())
                        }
                        (message ?: (gpsState as? RegionGpsState.Failed)?.message)?.let {
                            Text(
                                stringResource(it),
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                color = colors.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            item(key = "search", span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.padding(top = 12.dp, bottom = 6.dp)) {
                    RegionSearch(query, onValueChange = { query = it }, onSearch = { keyboard?.hide() })
                }
            }
            item(key = "heading", span = { GridItemSpan(maxLineSpan) }) {
                Crossfade(
                    targetState = group?.region?.displayName() ?: stringResource(R.string.main_regions),
                    animationSpec = tween(160),
                    label = "Region group title",
                ) { title ->
                    Text(
                        title,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
                    )
                }
            }
            if (matching.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(R.string.region_not_found),
                        modifier = Modifier.animateItem().fillMaxWidth().padding(vertical = 24.dp),
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            items(matching, key = { "${groupSlug.orEmpty()}/${it.slug}" }) { region ->
                val opensGroup = group == null && region.slug in RegionHierarchy.groupsBySlug
                val wholeGroup = group?.region == region
                val name = region.displayName()
                Column(Modifier.animateItem(fadeInSpec = tween(170), fadeOutSpec = tween(120))) {
                    RegionRow(
                        label = if (wholeGroup) stringResource(R.string.whole_region, name) else name,
                        opensGroup = opensGroup,
                        selected = !opensGroup && region == selection?.region,
                        enabled = !saving,
                    ) {
                        if (opensGroup) showGroup(region.slug)
                        else saveSelection(RegionSelection(region, fromGps = false))
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 38.dp),
                        color = colors.outlineVariant.copy(alpha = 0.55f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedRegion(region: Regions, showGpsBadge: Boolean, selectionAnchor: DustAnchor) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_qibla_location), null, Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(
                region.displayName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
            )
            AnimatedVisibility(
                visible = showGpsBadge,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(tween(gpsBadgeExitMillis)) +
                    shrinkVertically(tween(gpsBadgeExitMillis), shrinkTowards = Alignment.Top),
            ) {
                Surface(
                    modifier = Modifier.padding(top = 3.dp),
                    shape = CircleShape,
                    color = colors.surfaceContainerHighest,
                ) {
                    Text(
                        stringResource(R.string.current_location),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
        Surface(shape = CircleShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
            Box(Modifier.size(27.dp).dustAnchor(selectionAnchor), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_qibla_check), null, Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun RegionRow(
    label: String,
    opensGroup: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().pressScale(rememberPressScale(interaction)),
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.surfaceContainerLow else Color.Transparent,
        contentColor = colors.onSurface,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 50.dp).padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_qibla_location), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = appearanceFontWeight(FontWeight.Medium))
            if (opensGroup) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
            } else if (selected) {
                Icon(painterResource(R.drawable.ic_qibla_check), null, Modifier.size(18.dp), tint = colors.tertiary)
            }
        }
    }
}

@Composable
private fun RegionSearch(value: String, onValueChange: (String) -> Unit, onSearch: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val searchLabel = stringResource(R.string.search_region)
    var focused by remember { mutableStateOf(false) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
            .semantics { contentDescription = searchLabel },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.tertiary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        decorationBox = { input ->
            Surface(
                shape = CircleShape,
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, if (focused) colors.tertiary else colors.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.heightIn(min = 44.dp).padding(start = 14.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = colors.onSurfaceVariant,
                    )
                    Box(Modifier.weight(1f).padding(vertical = 8.dp)) {
                        if (value.isEmpty()) {
                            Text(searchLabel, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                        input()
                    }
                    if (value.isNotEmpty()) {
                        IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_search), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun CurrentLocationButton(
    finding: Boolean, enabled: Boolean, modifier: Modifier, anchor: DustAnchor, onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier.pressScale(rememberPressScale(interaction)),
        shape = CircleShape,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (finding) {
                ShimmerPlaceholder(
                    modifier = Modifier.size(16.dp).dustAnchor(anchor),
                    cornerRadius = 8.dp,
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_qibla_target),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).dustAnchor(anchor),
                )
            }
            Text(
                text = if (finding) stringResource(R.string.finding_location) else stringResource(R.string.use_location),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
            )
        }
    }
}
