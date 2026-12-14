package org.phalanx.android.ui.screens.room

import androidx.compose.animation.core.Animatable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * A message that arrives while the conversation is open rises from the bottom into place;
 * messages already there when it opened, and older pages, just appear. An own message animates
 * only as its local echo: once sent it can come back as a fresh row, and must not animate twice.
 * It leaves from the composer's field (see [ComposerAnchor]), whole from the first frame, as the
 * words the user just typed, sliding out from under the composer; it is held hidden for the one
 * frame it takes to know how far that is.
 */
@Composable
internal fun Modifier.appear(isNew: Boolean, own: Boolean, sent: Boolean): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val animate = isNew && !reducedMotion && !(own && sent)
    val anchor = LocalComposerAnchor.current.takeIf { own && animate }
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    var fieldRise by remember { mutableStateOf<Float?>(null) }
    val step = with(LocalDensity.current) { APPEAR_RISE.toPx() }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        if (anchor != null) snapshotFlow { fieldRise }.first { it != null }
        if (progress.value < 1f) progress.animateTo(1f, spring)
    }
    val measured = if (anchor == null) {
        this
    } else {
        onGloballyPositioned { if (fieldRise == null) fieldRise = anchor.riseTo(it) ?: step }
    }
    return measured.graphicsLayer {
        val value = progress.value
        val rise = if (anchor == null) step else fieldRise ?: 0f
        transformOrigin = TransformOrigin(if (own) 1f else 0f, 1f)
        translationY = (1f - value) * rise
        scaleX = APPEAR_SCALE + (1f - APPEAR_SCALE) * value
        scaleY = APPEAR_SCALE + (1f - APPEAR_SCALE) * value
        alpha = when {
            anchor == null -> value.coerceIn(0f, 1f)
            fieldRise == null -> 0f
            else -> 1f
        }
    }
}

private const val APPEAR_SCALE = 0.9f
private val APPEAR_RISE = 48.dp
