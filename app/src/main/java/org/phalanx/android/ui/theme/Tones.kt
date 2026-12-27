package org.phalanx.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import kotlin.math.hypot

/**
 * [this] colour's hue at another [lightness] (0 to 1), as vivid as it was but never past
 * [maxChroma]. Oklab keeps two hues at one lightness looking equally light, so every face, bubble
 * and accent has the same weight whatever colour it comes from.
 */
internal fun Color.tone(lightness: Float, maxChroma: Float): Color {
    val lab = convert(ColorSpaces.Oklab)
    val chroma = hypot(lab.green, lab.blue)
    val scale = if (chroma > maxChroma) maxChroma / chroma else 1f
    return Color(lightness, lab.green * scale, lab.blue * scale, 1f, ColorSpaces.Oklab).convert(ColorSpaces.Srgb)
}

/**
 * [this] neutral, as light as it was, leaning towards [seed]'s hue. A little greyer than it was: a
 * dark ground turned amber reads as brown long before one turned blue reads as blue.
 */
private fun Color.leaning(seed: Color): Color {
    val lab = convert(ColorSpaces.Oklab)
    return seed.tone(lab.red, hypot(lab.green, lab.blue) * GREYED)
}

/** The user's own bubbles in a chat of colour [seed]: deep enough for light ink in both themes. */
internal fun ColorScheme.bubbleOf(seed: Color): Color =
    if (isDark) seed.tone(DARK_BUBBLE, DARK_CHROMA) else seed.tone(LIGHT_BUBBLE, LIGHT_CHROMA)

/**
 * The scheme a chat wears: the app's own, with its accent and its greys turned to [seed], the colour
 * of the chat's face. Everything inside (links, quotes, chips, cards) follows without knowing it.
 */
internal fun ColorScheme.wearing(seed: Color): ColorScheme {
    val dark = isDark
    fun tone(inDark: Float, inLight: Float, chroma: Float) = seed.tone(if (dark) inDark else inLight, chroma)
    return copy(
        primary = tone(inDark = 0.82f, inLight = 0.48f, chroma = 0.12f),
        onPrimary = tone(inDark = 0.26f, inLight = 1f, chroma = 0.07f),
        primaryContainer = tone(inDark = 0.42f, inLight = 0.9f, chroma = 0.08f),
        onPrimaryContainer = tone(inDark = 0.94f, inLight = 0.32f, chroma = 0.08f),
        secondary = tone(inDark = 0.82f, inLight = 0.48f, chroma = 0.04f),
        secondaryContainer = tone(inDark = 0.37f, inLight = 0.91f, chroma = 0.04f),
        onSecondaryContainer = tone(inDark = 0.93f, inLight = 0.3f, chroma = 0.04f),
        background = background.leaning(seed),
        surface = surface.leaning(seed),
        onSurface = onSurface.leaning(seed),
        surfaceVariant = surfaceVariant.leaning(seed),
        onSurfaceVariant = onSurfaceVariant.leaning(seed),
        surfaceContainerLowest = surfaceContainerLowest.leaning(seed),
        surfaceContainerLow = surfaceContainerLow.leaning(seed),
        surfaceContainer = surfaceContainer.leaning(seed),
        surfaceContainerHigh = surfaceContainerHigh.leaning(seed),
        surfaceContainerHighest = surfaceContainerHighest.leaning(seed),
        outline = outline.leaning(seed),
        outlineVariant = outlineVariant.leaning(seed)
    )
}

private const val GREYED = 0.7f
private const val DARK_BUBBLE = 0.42f
private const val DARK_CHROMA = 0.09f
private const val LIGHT_BUBBLE = 0.5f
private const val LIGHT_CHROMA = 0.13f
