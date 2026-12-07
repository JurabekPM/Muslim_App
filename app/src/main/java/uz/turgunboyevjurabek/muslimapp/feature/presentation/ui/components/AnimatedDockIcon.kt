package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import kotlin.math.PI
import kotlin.math.sin
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.AppRoute
import uz.turgunboyevjurabek.muslimapp.feature.presentation.navigation.BottomNavigationItem

private const val IconViewport = 24f
private val iconPhaseEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val selectIcon = tween<Float>(320, easing = LinearEasing)
private val deselectIcon = tween<Float>(245, easing = LinearEasing)

@Composable
internal fun AnimatedDockIcon(
    item: BottomNavigationItem,
    selected: Boolean,
    showSelection: Boolean,
    modifier: Modifier = Modifier,
    tint: (colorProgress: Float) -> Color,
) {
    val target = if (selected) 1f else 0f
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    val progress = animateFloatAsState(
        targetValue = target,
        animationSpec = if (selected) selectIcon else deselectIcon,
        label = "Bottom navigation icon selection",
    )
    val outline = painterResource(item.outlineIcon)
    val filled = painterResource(item.filledIcon)
    val tasbex = if (item.route == AppRoute.TASBEX) {
        val outlineVector = ImageVector.vectorResource(item.outlineIcon)
        val filledVector = ImageVector.vectorResource(item.filledIcon)
        remember(outlineVector, filledVector) { TasbexIconArtwork(outlineVector, filledVector) }
    } else null

    Canvas(modifier) {
        val selection = when {
            !showSelection -> 0f
            (motionScale?.scaleFactor ?: 1f) <= 0f -> target
            else -> progress.value
        }
        val color = tint(iconPhase(selection, 0f, 0.5f))
        val filter = ColorFilter.tint(color)
        when {
            selection <= 0f -> drawIcon(outline, filter)
            selection >= 1f -> drawIcon(filled, filter)
            tasbex != null -> inIconViewport { tasbex.draw(this, color, selection) }
            item.route == AppRoute.MENU -> inIconViewport { drawMenu(color, selection) }
            item.route == AppRoute.HOME -> {
                val lift = -size.height * (0.95f / IconViewport) *
                    iconWave(iconPhase(selection, 0f, 0.85f))
                translate(top = lift) {
                    val fill = iconPhase(selection, 0.07f, 0.87f)
                    drawVerticalFill(filled, outline, filter, size.height * (1f - fill))
                }
            }
            item.route == AppRoute.WEEKLY || item.route == AppRoute.MONTHLY -> {
                val header = iconPhase(selection, 0.05f, 0.42f)
                val page = iconPhase(selection, 0.28f, 0.94f)
                val headerHeight = 10.25f / IconViewport
                val edge = size.height * (headerHeight * header + (1f - headerHeight) * page)
                drawVerticalFill(outline, filled, filter, edge)
            }
            else -> {
                drawIcon(outline, filter, 1f - selection)
                drawIcon(filled, filter, selection)
            }
        }
    }
}

private fun iconPhase(progress: Float, start: Float, end: Float): Float =
    iconPhaseEasing.transform(((progress - start) / (end - start)).coerceIn(0f, 1f))

private fun iconWave(phase: Float): Float = sin(PI * phase).toFloat()

private inline fun DrawScope.inIconViewport(draw: DrawScope.() -> Unit) {
    scale(size.width / IconViewport, size.height / IconViewport, pivot = Offset.Zero) { draw() }
}

private fun DrawScope.drawIcon(painter: Painter, filter: ColorFilter, alpha: Float = 1f) {
    val viewport = size
    with(painter) { draw(viewport, alpha, filter) }
}

private fun DrawScope.drawVerticalFill(
    below: Painter,
    above: Painter,
    filter: ColorFilter,
    edge: Float,
) {
    // Each pixel belongs to one artwork, so the door and calendar digits keep real cutouts.
    if (edge > 0f) clipRect(bottom = edge) { drawIcon(above, filter) }
    if (edge < size.height) clipRect(top = edge) { drawIcon(below, filter) }
}

private fun DrawScope.drawMenu(color: Color, progress: Float) {
    val weight = iconPhase(progress, 0.18f, 0.82f)
    val stroke = 1.85f + 1.15f * weight
    val leftEdge = 3.075f + 0.425f * weight
    val rightEdge = IconViewport - leftEdge
    for (line in 0..2) {
        val delay = 0.15f * line
        val collapse = iconPhase(progress, delay, delay + 0.22f)
        val expand = iconPhase(progress, delay + 0.24f, delay + 0.67f)
        val width = (rightEdge - leftEdge) * (1f - 0.74f * collapse * (1f - expand))
        val left = if (line == 1) rightEdge - width else leftEdge
        val y = 6f + line * 6f
        drawLine(
            color,
            start = Offset(left + stroke / 2f, y),
            end = Offset(left + width - stroke / 2f, y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

private class TasbexIconArtwork(outline: ImageVector, filled: ImageVector) {
    private val beads = outline.namedPath("beads").pathData.filterIsInstance<PathNode.MoveTo>()
    private val outlinedTassel = outline.namedPath("tassel")
    private val tasselStroke = Stroke(outlinedTassel.strokeLineWidth, cap = outlinedTassel.strokeLineCap)
    private val tasselOutline = outlinedTassel.pathData.toPath()
    private val tasselFill = filled.namedPath("tassel").pathData.toPath()

    fun draw(scope: DrawScope, color: Color, progress: Float) = with(scope) {
        val tassel = iconPhase(progress, 0.57f, 0.95f)
        val sway = 7f * iconWave(tassel)
        rotate(sway, Offset(14.5f, 17f)) {
            if (tassel < 1f) drawPath(tasselOutline, color, alpha = 1f - tassel, style = tasselStroke)
            if (tassel > 0f) drawPath(tasselFill, color, alpha = tassel)
        }
        beads.forEachIndexed { index, node ->
            val delay = index * 0.05f
            val fill = iconPhase(progress, delay, delay + 0.40f)
            val outerRadius = 1.675f + 0.175f * fill
            val innerRadius = 0.625f * (1f - fill)
            val center = Offset(node.x, node.y + 1.15f)
            if (innerRadius > 0f) {
                drawCircle(
                    color,
                    radius = (outerRadius + innerRadius) / 2f,
                    center = center,
                    style = Stroke(width = outerRadius - innerRadius),
                )
            } else {
                drawCircle(color, radius = outerRadius, center = center)
            }
        }
    }

    private fun ImageVector.namedPath(name: String): VectorPath =
        root.filterIsInstance<VectorPath>().first { it.name == name }
}
