package org.phalanx.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.phalanx.android.ui.theme.LocalReducedMotion

private const val INTRO_MILLIS = 600L
private const val STAGGER_MILLIS = 60L
private const val MAX_STAGGERED = 12
private val EntranceRise = 24.dp
private const val ENTRANCE_SCALE = 0.96f

/**
 * True for a list's first moments on screen: the rows composed then get [listEntrance]'s cascade.
 * Saved with the screen, so the cascade greets an arrival once: coming back to the list from what
 * it opened, or previewing it under a back gesture, finds the rows already in place.
 */
@Composable
internal fun rememberIntro(): Boolean {
    var intro by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(INTRO_MILLIS)
        intro = false
    }
    return intro
}

/**
 * A list's own item animation on the theme's motion: a row fades in, slides to its new place and
 * fades out on the curves the rest of the app moves on, and reduced motion shortens it too. Called
 * bare, `animateItem()` brings springs of its own that follow neither.
 */
@Composable
internal fun LazyItemScope.itemMotion(): Modifier {
    val motion = MaterialTheme.motionScheme
    return Modifier.animateItem(
        fadeInSpec = motion.defaultEffectsSpec(),
        placementSpec = motion.defaultSpatialSpec(),
        fadeOutSpec = motion.fastEffectsSpec()
    )
}

/**
 * Rows on screen when the list first shows rise and grow into place one after another; rows scrolled to
 * later, or added afterwards, are left to the list's own item animations.
 */
@Composable
internal fun Modifier.listEntrance(index: Int, intro: Boolean): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(if (intro && !reducedMotion && index < MAX_STAGGERED) 0f else 1f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * STAGGER_MILLIS)
            progress.animateTo(1f, spring)
        }
    }
    val rise = with(LocalDensity.current) { EntranceRise.toPx() }
    return graphicsLayer {
        val value = progress.value
        alpha = value.coerceIn(0f, 1f)
        translationY = (1f - value) * rise
        val scale = ENTRANCE_SCALE + (1f - ENTRANCE_SCALE) * value
        scaleX = scale
        scaleY = scale
    }
}
