package org.phalanx.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/*
 * The app stands on two grounds: a tinted page, and cards set on it. In the light theme the cards
 * are the bright ones and the page the quiet one, as on Android's own settings; in the dark theme
 * the page is the deepest tone and the cards one step up. Screens use these names rather than a
 * surface role, whose order would turn the light theme inside out.
 */

internal val ColorScheme.isDark: Boolean get() = surface.luminance() < DARK_LUMINANCE

/** What every screen stands on. */
internal val ColorScheme.page: Color get() = if (isDark) surface else surfaceContainer

/** A group of rows, or anything set down on the page. */
internal val ColorScheme.card: Color get() = if (isDark) surfaceContainer else surfaceContainerLowest

/** Something small that has to stand out from the page by itself: a field, a message, a floating bar. */
internal val ColorScheme.raised: Color get() = if (isDark) surfaceContainerHigh else surfaceContainerLowest

/** Something that answers to a touch inside a card: a button at rest, a chip, a track. */
internal val ColorScheme.control: Color get() = if (isDark) surfaceContainerHighest else surfaceContainerHigh

/** A sheet over the page: its own ground, on which cards read as they do on a page. */
internal val ColorScheme.sheet: Color get() = if (isDark) surfaceContainerLow else surfaceContainer

private const val DARK_LUMINANCE = 0.5f
