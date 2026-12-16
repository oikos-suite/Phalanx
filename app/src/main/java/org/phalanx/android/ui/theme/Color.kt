package org.phalanx.android.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Fallback palette for devices without Monet dynamic colour (below API 31, or when the user turns
 * it off): the oikos schemes (oikos-suite/design, tokens/tokens.json), shared with the other apps of
 * the suite. Violet primary; a greyed violet secondary, so every tonal fill (chips, tonal buttons,
 * slider tracks) stays in the primary's family and a view keeps one accent; rose tertiary for the
 * rare second note; all on cool violet-grey surfaces. The roles oikos doesn't list (dim, bright,
 * inverse) are derived from the same surfaces.
 */

internal val PhalanxLightScheme = lightColorScheme(
    primary = Color(0xFF6D5DF6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E0FF),
    onPrimaryContainer = Color(0xFF1B0A6B),
    secondary = Color(0xFF5F5A78),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E0FA),
    onSecondaryContainer = Color(0xFF1C1930),
    tertiary = Color(0xFFE8577D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9E1),
    onTertiaryContainer = Color(0xFF3E0018),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF1B1A22),
    surface = Color(0xFFFAF8FF),
    onSurface = Color(0xFF1B1A22),
    surfaceVariant = Color(0xFFE2DFE9),
    onSurfaceVariant = Color(0xFF474553),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F2FA),
    surfaceContainer = Color(0xFFEEEBF4),
    surfaceContainerHigh = Color(0xFFE8E5EE),
    surfaceContainerHighest = Color(0xFFE2DFE9),
    surfaceDim = Color(0xFFDAD7E0),
    surfaceBright = Color(0xFFFAF8FF),
    outline = Color(0xFF787584),
    outlineVariant = Color(0xFFC9C4D5),
    inverseSurface = Color(0xFF302F38),
    inverseOnSurface = Color(0xFFF3EFF8),
    inversePrimary = Color(0xFFC4BFFF),
    scrim = Color(0xFF000000)
)

internal val PhalanxDarkScheme = darkColorScheme(
    primary = Color(0xFFC4BFFF),
    onPrimary = Color(0xFF2A1A8F),
    primaryContainer = Color(0xFF453E8C),
    onPrimaryContainer = Color(0xFFE4E0FF),
    secondary = Color(0xFFC9C3E0),
    onSecondary = Color(0xFF312D45),
    secondaryContainer = Color(0xFF403C55),
    onSecondaryContainer = Color(0xFFE6E0FA),
    tertiary = Color(0xFFFFB1C3),
    onTertiary = Color(0xFF61001F),
    tertiaryContainer = Color(0xFF8A2F4C),
    onTertiaryContainer = Color(0xFFFFD9E1),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF13121A),
    onBackground = Color(0xFFE5E1EC),
    surface = Color(0xFF13121A),
    onSurface = Color(0xFFE5E1EC),
    surfaceVariant = Color(0xFF36343F),
    onSurfaceVariant = Color(0xFFC9C4D5),
    surfaceContainerLowest = Color(0xFF0E0D14),
    surfaceContainerLow = Color(0xFF1B1A23),
    surfaceContainer = Color(0xFF201F29),
    surfaceContainerHigh = Color(0xFF2B2934),
    surfaceContainerHighest = Color(0xFF36343F),
    surfaceDim = Color(0xFF13121A),
    surfaceBright = Color(0xFF3A3842),
    outline = Color(0xFF938F9F),
    outlineVariant = Color(0xFF484554),
    inverseSurface = Color(0xFFE5E1EC),
    inverseOnSurface = Color(0xFF302F38),
    inversePrimary = Color(0xFF6D5DF6),
    scrim = Color(0xFF000000)
)
