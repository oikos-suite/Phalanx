package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.phalanx.android.ui.theme.LocalReducedMotion

/** What one direction of a row's swipe does: its icon, its word and its colours. */
internal class SwipeAction(
    val icon: ImageVector,
    @StringRes val label: Int,
    val container: Color,
    val content: Color,
    val perform: () -> Unit
)

/**
 * A chat row's sideways gestures: dragging right runs [start], dragging left runs [end], each once
 * the row has travelled past [Threshold] (with a haptic tick as it crosses), revealing the action
 * underneath. The row resists more the further it goes, rounds its corners as it leaves the edge,
 * and springs back on release. Both actions are also offered to accessibility services.
 */
@Composable
internal fun RowSwipe(
    start: SwipeAction,
    end: SwipeAction,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Written synchronously on every delta, as in a message's swipe, so a release never races it.
    var drag by remember { mutableFloatStateOf(0f) }
    val settle = remember { arrayOfNulls<Job>(1) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val threshold = with(LocalDensity.current) { Threshold.toPx() }
    val corner = with(LocalDensity.current) { LeavingCorner.toPx() }
    val spring = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val reducedMotion = LocalReducedMotion.current
    val startLabel = stringResource(start.label)
    val endLabel = stringResource(end.label)
    val action = if (drag >= 0f) start else end
    val progress = (abs(drag) / threshold).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(startLabel) {
                        start.perform()
                        true
                    },
                    CustomAccessibilityAction(endLabel) {
                        end.perform()
                        true
                    }
                )
            }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    val reach = threshold * MAX_REACH
                    val after = (drag + delta * resistance(drag, threshold)).coerceIn(-reach, reach)
                    if (abs(drag) < threshold && abs(after) >= threshold) {
                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    }
                    drag = after
                },
                onDragStarted = { settle[0]?.cancel() },
                onDragStopped = {
                    if (abs(drag) >= threshold) (if (drag > 0f) start else end).perform()
                    settle[0] = scope.launch {
                        if (reducedMotion) {
                            drag = 0f
                        } else {
                            animate(drag, 0f, animationSpec = spring) { value, _ -> drag = value }
                        }
                    }
                }
            )
    ) {
        if (drag != 0f) {
            Row(
                horizontalArrangement = if (drag > 0f) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .matchParentSize()
                    .background(action.container)
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .alpha(progress)
                        .scale(MIN_ICON_SCALE + (1f - MIN_ICON_SCALE) * progress)
                ) {
                    Icon(action.icon, contentDescription = null, tint = action.content)
                    Text(
                        text = stringResource(action.label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = action.content
                    )
                }
            }
        }
        Box(
            Modifier
                .offset { IntOffset(drag.roundToInt(), 0) }
                .graphicsLayer {
                    val radius = corner * progress
                    shape = if (drag > 0f) {
                        RoundedCornerShape(topStart = radius, bottomStart = radius)
                    } else {
                        RoundedCornerShape(topEnd = radius, bottomEnd = radius)
                    }
                    clip = drag != 0f
                }
        ) { content() }
    }
}

/** Free at first, then heavier past the threshold, so the row feels tethered to the edge. */
private fun resistance(drag: Float, threshold: Float): Float =
    if (abs(drag) < threshold) FREE_PULL else HEAVY_PULL

private val Threshold = 96.dp
private val LeavingCorner = 28.dp
private const val FREE_PULL = 0.85f
private const val HEAVY_PULL = 0.3f
private const val MIN_ICON_SCALE = 0.6f
private const val MAX_REACH = 1.5f
