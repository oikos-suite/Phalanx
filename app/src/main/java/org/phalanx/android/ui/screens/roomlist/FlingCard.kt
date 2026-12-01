package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.core.animate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * A card that can be flung off either side, as the top of a deck: past [FlingThreshold] (with a
 * haptic tick as it crosses) it leaves the screen tilted the way it went, then [onFlingRight] or
 * [onFlingLeft] runs; short of it, it springs back. A tap runs [onClick]. Setting [thrown] to 1 or
 * -1 throws it right or left as a fling would, for the buttons under the deck.
 */
@Composable
internal fun FlingCard(
    onFlingRight: () -> Unit,
    onFlingLeft: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    thrown: Int = 0,
    content: @Composable () -> Unit
) {
    // Written synchronously on every delta, as in a row's swipe, so a release never races it.
    var offset by remember { mutableFloatStateOf(0f) }
    val width = remember { floatArrayOf(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val threshold = with(LocalDensity.current) { FlingThreshold.toPx() }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fast = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val reducedMotion = LocalReducedMotion.current
    LaunchedEffect(thrown) {
        if (thrown == 0) return@LaunchedEffect
        if (!reducedMotion) {
            animate(offset, thrown * width[0] * THROW_REACH, animationSpec = fast) { value, _ -> offset = value }
        }
        if (thrown > 0) onFlingRight() else onFlingLeft()
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { width[0] = it.width.toFloat() }
            .graphicsLayer {
                translationX = offset
                rotationZ = if (width[0] > 0f) offset / width[0] * MAX_TILT else 0f
            }
            .clickable(onClickLabel = stringResource(R.string.focus_open), onClick = onClick)
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    val after = offset + delta
                    if (abs(offset) < threshold && abs(after) >= threshold) {
                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    }
                    offset = after
                },
                onDragStopped = {
                    val released = offset
                    scope.launch {
                        if (abs(released) < threshold) {
                            animate(released, 0f, animationSpec = spring) { value, _ -> offset = value }
                        } else {
                            val away = if (released > 0f) width[0] * THROW_REACH else -width[0] * THROW_REACH
                            if (!reducedMotion) {
                                animate(released, away, animationSpec = fast) { value, _ -> offset = value }
                            }
                            if (released > 0f) onFlingRight() else onFlingLeft()
                        }
                    }
                }
            )
    ) { content() }
}

private val FlingThreshold = 112.dp
private const val MAX_TILT = 12f
private const val THROW_REACH = 1.3f
