package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.ui.theme.Hue
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.control
import org.phalanx.android.ui.theme.isDark
import org.phalanx.android.ui.theme.tone

/**
 * The parts side by side as one pill, always in the same order so a part keeps its place when the
 * cache is cleared. On first show it sweeps in from the start; afterwards each part eases to its
 * new width. The legend below says the same in words, so the bar is hidden from screen readers.
 */
@Composable
internal fun StorageBar(usage: StorageUsage, modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    val motion = MaterialTheme.motionScheme
    val sweep = remember { Animatable(if (reduced) 1f else 0f) }
    val sweepSpec = motion.slowSpatialSpec<Float>()
    LaunchedEffect(Unit) { sweep.animateTo(1f, sweepSpec) }
    val sizes = usage.parts.toMap()
    val total = usage.total.coerceAtLeast(1).toFloat()
    val widths = StoragePart.entries.map { part ->
        val fraction = (sizes[part] ?: 0L) / total
        val width by animateFloatAsState(fraction, motion.defaultSpatialSpec(), label = part.name)
        part.hue.fill to width
    }
    val track = MaterialTheme.colorScheme.control
    Canvas(
        modifier
            .fillMaxWidth()
            .height(BarHeight)
            .clip(CircleShape)
            .clearAndSetSemantics { }
    ) {
        drawRect(track)
        val gap = BarGap.toPx()
        val reveal = sweep.value.coerceIn(0f, 1f)
        // Parts too thin to show are left out. The gap only goes between two parts: the last one
        // runs to the end of what is revealed, so no sliver of track is left after it.
        val shown = widths.map { (tone, fraction) -> tone to size.width * fraction.coerceAtLeast(0f) * reveal }
            .filter { (_, width) -> width > gap }
        var x = 0f
        shown.forEachIndexed { index, (tone, width) ->
            val last = index == shown.lastIndex
            val end = if (last) size.width * reveal else x + width - gap
            drawRect(tone, topLeft = Offset(x, 0f), size = Size(end - x, size.height))
            x += width
        }
    }
}

/** A hue strong enough to hold a shape by itself: its ink in the light, a mid tone in the dark. */
private val Hue.fill: Color
    @Composable get() = seed.tone(
        lightness = if (MaterialTheme.colorScheme.isDark) DARK_FILL else LIGHT_FILL,
        maxChroma = FILL_CHROMA
    )

private const val DARK_FILL = 0.72f
private const val LIGHT_FILL = 0.62f
private const val FILL_CHROMA = 0.1f
private val BarHeight = 16.dp
private val BarGap = 3.dp
