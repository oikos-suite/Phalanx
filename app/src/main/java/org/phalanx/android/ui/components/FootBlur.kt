package org.phalanx.android.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Blurs the foot of a scrolling list more and more towards its bottom edge, over the last [height]:
 * what runs under a floating toolbar melts away behind it instead of showing sharp around it.
 *
 * A progressive blur of the list's own pixels, which Android draws from 13 on; below that the list
 * stays sharp. Nothing at all when glass is off, so the setting and battery saver turn it off too.
 */
@Composable
internal fun Modifier.footBlur(height: Dp): Modifier {
    if (LocalGlass.current == null) return this
    return blur {
        val whole = size.height
        if (whole > height) {
            val sharpUntil = 1f - height / whole
            blurRadiusSpec = BlurRadiusSpec.verticalGradient(
                stops = listOf(
                    BlurStop(fraction = 0f, radius = 0.dp),
                    BlurStop(fraction = sharpUntil, radius = 0.dp),
                    BlurStop(fraction = 1f, radius = FootBlurRadius)
                )
            )
        }
    }
}

private val FootBlurRadius = 12.dp
