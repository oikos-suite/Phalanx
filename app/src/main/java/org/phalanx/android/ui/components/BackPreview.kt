package org.phalanx.android.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * How far a back gesture over an overlay has gone, from 0 (not started) to 1 (about to close). The
 * overlay follows it with [backPreview], so the user sees what back will do before letting go, as
 * the system shows for leaving the app.
 */
@Stable
internal class BackPreview {
    internal val progress = Animatable(0f)

    /** +1 when swiped from the left edge, -1 from the right: the overlay leans with the finger. */
    internal var lean by mutableFloatStateOf(1f)
}

/**
 * Closes an overlay on back, previewing it while the predictive back gesture is held: the
 * overlay shrinks and leans away; let go and [onBack] runs, the overlay leaving from where the
 * gesture left it; cancel and it settles back. Call it unconditionally and pass [enabled].
 */
@Composable
internal fun rememberBackPreview(enabled: Boolean, onBack: () -> Unit): BackPreview {
    val preview = remember { BackPreview() }
    val currentOnBack by rememberUpdatedState(onBack)
    val reducedMotion = LocalReducedMotion.current
    val settle = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val scope = rememberCoroutineScope()
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect { event ->
                preview.lean = if (event.swipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                if (!reducedMotion) preview.progress.snapTo(event.progress)
            }
            currentOnBack()
        } catch (cancelled: CancellationException) {
            scope.launch { preview.progress.animateTo(0f, settle) }
            throw cancelled
        }
    }
    // Shown again: a closed overlay must not reopen still shrunk from the gesture that closed it.
    LaunchedEffect(enabled) { if (enabled) preview.progress.snapTo(0f) }
    return preview
}

/**
 * For an overlay covering the screen: as the back gesture goes on it shrinks to the Material 90 %,
 * its corners rounding like a card, and leans with the finger, uncovering the screen it returns to.
 */
internal fun Modifier.backPreview(preview: BackPreview): Modifier = graphicsLayer {
    val progress = preview.progress.value
    lean(preview, progress, SCREEN_SHRINK)
    shape = RoundedCornerShape(SCREEN_CORNER * progress)
    clip = progress > 0f
}

/** For a sheet or a tray, already inside the screen: it shrinks less, and stays on the bottom edge. */
internal fun Modifier.sheetBackPreview(preview: BackPreview): Modifier = graphicsLayer {
    lean(preview, preview.progress.value, SHEET_SHRINK)
    transformOrigin = BottomCenter
}

private fun GraphicsLayerScope.lean(preview: BackPreview, progress: Float, shrinkTo: Float) {
    val scale = 1f - (1f - shrinkTo) * progress
    scaleX = scale
    scaleY = scale
    translationX = preview.lean * progress * LEAN.toPx()
}

private const val SCREEN_SHRINK = 0.9f
private const val SHEET_SHRINK = 0.95f
private val SCREEN_CORNER = 28.dp
private val LEAN = 8.dp
private val BottomCenter = TransformOrigin(0.5f, 1f)
