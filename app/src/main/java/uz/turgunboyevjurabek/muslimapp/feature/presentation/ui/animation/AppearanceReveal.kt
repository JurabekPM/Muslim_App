package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
internal fun rememberAppearanceReveal(): AppearanceReveal {
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val context = LocalContext.current
    return remember(scope, layer, context) {
        AppearanceReveal(scope, layer, context::prayerMotionEnabled)
    }
}

internal class AppearanceReveal(
    private val scope: CoroutineScope,
    private val layer: GraphicsLayer,
    private val motionEnabled: () -> Boolean,
) {
    private var capture by mutableStateOf<CompletableDeferred<Unit>?>(null)
    private var previous by mutableStateOf<ImageBitmap?>(null)
    private val progress = Animatable(0f)
    private var windowPosition = Offset.Zero
    private var origin = Offset.Zero
    private var snapshotJob: Job? = null
    private var animationJob: Job? = null

    fun change(anchor: Offset?, colorsChanged: Boolean, apply: () -> Unit) {
        snapshotJob?.cancel()
        if (!colorsChanged || !motionEnabled()) {
            apply()
            return
        }
        snapshotJob = scope.launch {
            // Capture the current frame, including any reveal that is still running.
            val recorded = CompletableDeferred<Unit>()
            capture = recorded
            val image = try {
                withTimeoutOrNull(180) {
                    recorded.await()
                    layer.toImageBitmap()
                }
            } catch (_: IllegalStateException) {
                null
            } finally {
                if (capture === recorded) capture = null
            }
            animationJob?.cancel()
            progress.snapTo(0f)
            origin = anchor?.minus(windowPosition)
                ?: Offset((image?.width ?: 0) / 2f, (image?.height ?: 0) / 2f)
            previous = image
            apply()
            if (image != null) {
                animationJob = scope.launch {
                    progress.animateTo(1f, tween(440, easing = FastOutSlowInEasing))
                    previous = null
                }
            }
        }
    }

    fun modifier(): Modifier = Modifier
        .onGloballyPositioned { windowPosition = it.positionInWindow() }
        .drawWithCache {
            val hole = Path()
            onDrawWithContent {
                val pending = capture
                if (pending != null && !pending.isCompleted && size.width >= 1 && size.height >= 1) {
                    layer.record {
                        this@onDrawWithContent.drawContent()
                        drawPrevious(hole)
                    }
                    drawLayer(layer)
                    pending.complete(Unit)
                } else {
                    drawContent()
                    drawPrevious(hole)
                }
            }
        }

    private fun DrawScope.drawPrevious(hole: Path) {
        val image = previous ?: return
        if (image.width != size.width.roundToInt() || image.height != size.height.roundToInt()) return
        val center = Offset(origin.x.coerceIn(0f, size.width), origin.y.coerceIn(0f, size.height))
        val reach = hypot(maxOf(center.x, size.width - center.x), maxOf(center.y, size.height - center.y))
        hole.reset()
        hole.addOval(Rect(center, reach * progress.value))
        clipPath(hole, ClipOp.Difference) { drawImage(image) }
    }
}
