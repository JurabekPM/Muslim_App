@file:OptIn(ExperimentalMaterial3Api::class)

package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State

import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.appearanceFontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.prayerPrismAccent
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.OpticalSizeValue
import dev.chrisbanes.haze.glass.hazeGlass
import kotlinx.coroutines.delay
import uz.turgunboyevjurabek.muslimapp.R
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.AppRoute
import uz.turgunboyevjurabek.muslimapp.feature.data.network.InternetConnection
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.Regions
import uz.turgunboyevjurabek.muslimapp.feature.domain.model.localizedBaseName
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.screenFadeInMillis
import uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation.screenFadeOutMillis
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalLightweightRendering
import uz.turgunboyevjurabek.muslimapp.feature.presentation.theme.LocalAppAppearance

private val glassFadeOverlap = 32.dp
private val glassFadeAboveEdge = 36.dp

@Composable
fun MyTopBar(
    modifier: Modifier,
    route: String?,
    region: Regions?,
    backdrop: HazeState,
    connection: InternetConnection,
    refreshing: Boolean,
    onRegionClick: () -> Unit,
    onBackClick: () -> Unit,
    regionConfirmed: Boolean = false,
    onRegionConfirmationShown: () -> Unit = {},
    panorama: Boolean = false,
    regionPrism: State<Float>? = null,
) {
    val onQiblaScreen = route == AppRoute.QIBLA
    val tablet = isTabletWindow()
    val colors = MaterialTheme.colorScheme
    val darkGlass = colors.surface.luminance() < 0.35f
    val contentWidth = when (route) {
        AppRoute.QIBLA -> if (tablet) TabletPortraitWidth else MaxListWidth
        AppRoute.MENU -> menuPageWidth()
        AppRoute.TASBEX -> if (isWideTabletWindow()) 880.dp else schedulePageWidth()
        else -> schedulePageWidth()
    }

    Box(modifier.fillMaxWidth().zIndex(1f), contentAlignment = Alignment.TopCenter) {
        if (panorama) {
            Box(Modifier.matchParentSize().drawWithCache {
                val shade = Brush.verticalGradient(
                    0f to colors.surface.copy(alpha = .94f),
                    .46f to colors.surface.copy(alpha = .76f),
                    .78f to colors.surface.copy(alpha = .32f),
                    1f to Color.Transparent,
                )
                onDrawBehind { drawRect(shade) }
            })
        } else {
            AppBarGlassBackground(Modifier.matchParentSize(), backdrop)
        }

        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .widthIn(max = contentWidth)
                .fillMaxWidth(),
        ) {
            TopAppBar(
                expandedHeight = if (tablet) 58.dp else 48.dp,
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = colors.onSurface,
                ),
                title = {
                    Column {
                        AppBarTitle(stringResource(titleForRoute(route)))
                        if (tablet) ConnectionSubtitle(connection, refreshing)
                    }
                },
                navigationIcon = {
                    if (onQiblaScreen) {
                        AppBarBackButton(onClick = onBackClick)
                    }
                },
                actions = {
                    if (!onQiblaScreen) {
                        AppBarRegionButton(
                            regionName = region?.localizedBaseName(appLocale()),
                            darkTheme = darkGlass,
                            onClick = onRegionClick,
                            confirmed = regionConfirmed,
                            onConfirmationShown = onRegionConfirmationShown,
                            prism = regionPrism,
                        )
                    }
                },
            )
            if (!tablet) {
                val lineHeight = MaterialTheme.typography.labelSmall.lineHeight
                val statusHeight = with(LocalDensity.current) { lineHeight.toDp() } + 2.dp
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = statusHeight).padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ConnectionSubtitle(connection, refreshing, animateSize = false)
                }
            }
        }
    }
}

@Composable
internal fun AppBarGlassBackground(modifier: Modifier, backdrop: HazeState) {
    val glassColor = MaterialTheme.colorScheme.surface
    val extended = modifier.layout { measurable, constraints ->
        // Extend the background beyond the header without changing its measured height.
        val height = constraints.maxHeight + glassFadeOverlap.roundToPx()
        val layer = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
        layout(constraints.maxWidth, constraints.maxHeight) { layer.place(0, 0) }
    }
    if (LocalLightweightRendering.current) {
        Box(extended.drawWithCache {
            val fadeStart = (size.height - (glassFadeAboveEdge + glassFadeOverlap).toPx()).coerceAtLeast(0f)
            val fade = Brush.verticalGradient(
                0f to glassColor,
                0.36f to glassColor.copy(alpha = 0.82f),
                0.72f to glassColor.copy(alpha = 0.18f),
                1f to Color.Transparent,
                startY = fadeStart,
                endY = size.height,
            )
            onDrawBehind { drawRect(fade) }
        })
        return
    }
    val darkGlass = glassColor.luminance() < 0.35f
    val input = remember(backdrop) { HazeInput.Sources(backdrop) }
    val glass = remember(glassColor, darkGlass) {
        GlassStyle.regular.then {
            shape(RoundedCornerShape(0.dp))
            backgroundColor(glassColor.copy(alpha = 0.76f))
            tint(glassColor.copy(alpha = if (darkGlass) 0.69f else 0.63f))
            optics {
                copy(
                    blurRadius = OpticalSizeValue.Fixed(if (darkGlass) 10.dp else 16.dp),
                    refractionDisplacement = 0.dp,
                )
            }
            specularIntensity(0f)
            ambientResponse(0f)
            edgeShadow(Color.Transparent)
        }
    }

    Box(
        extended
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithCache {
                val fadeStart = (size.height - (glassFadeAboveEdge + glassFadeOverlap).toPx())
                    .coerceAtLeast(0f)
                val fadeStops = Array(21) { index ->
                    val progress = index / 20f
                    val eased = progress * progress * (3f - 2f * progress)
                    progress to Color.Black.copy(alpha = 1f - eased)
                }
                val fade = Brush.verticalGradient(
                    *fadeStops,
                    startY = fadeStart,
                    endY = size.height,
                )
                onDrawWithContent {
                    drawContent()
                    if (darkGlass) drawRect(glassColor.copy(alpha = 0.80f))
                    drawRect(fade, blendMode = BlendMode.DstIn)
                }
            }
            .hazeGlass(input = input, style = glass, performanceMode = HazePerformanceMode.Performance),
    )
}

@Composable
private fun AppBarTitle(title: String) {
    var displayedTitle by remember { mutableStateOf(title) }
    val opacity = remember { Animatable(1f) }
    LaunchedEffect(title) {
        if (displayedTitle != title) {
            opacity.animateTo(0f, tween(screenFadeOutMillis))
            displayedTitle = title
        }
        opacity.animateTo(1f, tween(screenFadeInMillis))
    }
    Text(
        text = displayedTitle,
        modifier = Modifier.graphicsLayer { alpha = opacity.value },
        style = MaterialTheme.typography.titleLarge,
        fontWeight = LocalAppAppearance.current.weight.textWeight(FontWeight.SemiBold, 100),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private enum class ConnectionNotice(val title: Int, val busy: Boolean = false) {
    Connecting(R.string.connecting, busy = true),
    Offline(R.string.offline),
    Restored(R.string.online),
    Refreshing(R.string.refreshing, busy = true),
}

@Composable
private fun ConnectionSubtitle(connection: InternetConnection, refreshing: Boolean, animateSize: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    var interrupted by remember { mutableStateOf(false) }
    var connecting by remember { mutableStateOf(false) }
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(connection) {
        connecting = false
        restored = false
        when (connection) {
            InternetConnection.Offline -> interrupted = true
            InternetConnection.Connecting -> {
                delay(260)
                interrupted = true
                connecting = true
            }
            InternetConnection.Online -> if (interrupted) {
                interrupted = false
                restored = true
                delay(1600)
                restored = false
            }
        }
    }
    val notice = when {
        connection == InternetConnection.Offline -> ConnectionNotice.Offline
        connection == InternetConnection.Connecting && (connecting || interrupted) -> ConnectionNotice.Connecting
        connection == InternetConnection.Online && refreshing -> ConnectionNotice.Refreshing
        connection == InternetConnection.Online && restored -> ConnectionNotice.Restored
        else -> null
    }
    AnimatedContent(
        targetState = notice,
        contentAlignment = Alignment.Center,
        transitionSpec = {
            val fade = fadeIn(tween(180)) togetherWith fadeOut(tween(135))
            if (animateSize) fade else fade.using(null)
        },
        label = "Internet status",
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) { current ->
        if (current != null) {
            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (current.busy) {
                    CircularProgressIndicator(Modifier.size(10.dp), color = colors.tertiary, strokeWidth = 1.5.dp)
                } else {
                    Box(Modifier.size(5.dp).background(colors.tertiary, CircleShape))
                }
                Text(
                    stringResource(current.title),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AppBarBackButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier.padding(horizontal = 4.dp)
            .pressScale(rememberPressScale(interaction))
            .minimumInteractiveComponentSize()
            .size(42.dp),
        shape = CircleShape,
        color = colors.surfaceContainerHigh.copy(alpha = 0.84f),
        contentColor = colors.tertiary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_qibla_back),
                contentDescription = stringResource(R.string.back),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun AppBarRegionButton(
    regionName: String?,
    darkTheme: Boolean,
    onClick: () -> Unit,
    confirmed: Boolean,
    onConfirmationShown: () -> Unit,
    prism: State<Float>?,
) {
    val colors = MaterialTheme.colorScheme
    val dust = rememberDustFeedback()
    LaunchedEffect(confirmed) {
        if (confirmed) {
            dust?.play(DustMotion.Spark)
            onConfirmationShown()
        }
    }
    val interaction = remember { MutableInteractionSource() }
    val label = stringResource(R.string.regions)
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier.padding(end = 12.dp)
            .widthIn(max = 148.dp)
            .pressScale(rememberPressScale(interaction)),
        shape = CircleShape,
        color = if (darkTheme) colors.surfaceContainerHigh.copy(alpha = 0.58f)
        else colors.tertiaryContainer.copy(alpha = 0.50f),
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.tertiary.copy(alpha = if (darkTheme) 0.72f else 0.29f)),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 30.dp)
                .prayerPrismAccent(prism, colors.tertiary, "prayer_prism_region")
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_qibla_location),
                contentDescription = label,
                modifier = Modifier.size(14.dp).drawDust(dust),
                tint = colors.tertiary,
            )
            Text(
                text = regionName ?: label,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = appearanceFontWeight(FontWeight.SemiBold, 100),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = colors.tertiary,
            )
        }
    }
}
