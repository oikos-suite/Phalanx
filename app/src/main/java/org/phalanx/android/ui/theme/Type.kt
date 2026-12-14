package org.phalanx.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.phalanx.android.R

/*
 * One bundled variable font (Google Sans Flex, OFL) serves both families. It is bundled rather than
 * fetched through Google's downloadable-fonts provider: that provider is a Play services
 * dependency, which this app does not have, and it cannot dial the roundness axis per style.
 */

/** How far up the font's 0–100 `ROND` axis titles sit; full roundness on bold weights eats letterforms. */
private const val TITLE_ROUNDNESS = 65f

private fun flexFont(weight: FontWeight, roundness: Float) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", roundness)
    )
)

private val weights =
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)

internal val PhalanxBodyFontFamily = FontFamily(weights.map { flexFont(it, roundness = 0f) })

internal val PhalanxRoundedFontFamily = FontFamily(weights.map { flexFont(it, TITLE_ROUNDNESS) })

/**
 * Compose trims the line box to the requested `lineHeight` by default, and Material's `Tab`
 * positions a label by its last baseline inside a fixed slot; between them tall descenders get
 * clipped. Centring the glyphs and trimming nothing keeps every tail intact.
 */
private val FullLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/*
 * Tabular figures (the font's `tnum` feature) on titles and labels: times, counts and the storage
 * total keep the same width as they change, so a column of times lines up and a number counting
 * up does not wobble. Body text keeps proportional figures, which read better inside a sentence.
 */
private const val TABULAR_FIGURES = "tnum"

private fun title(weight: FontWeight, size: TextUnit, line: TextUnit, spacing: TextUnit = 0.sp) = TextStyle(
    fontFamily = PhalanxRoundedFontFamily,
    lineHeightStyle = FullLineHeight,
    fontWeight = weight,
    fontSize = size,
    lineHeight = line,
    letterSpacing = spacing,
    fontFeatureSettings = TABULAR_FIGURES
)

private fun body(weight: FontWeight, size: TextUnit, line: TextUnit, spacing: TextUnit = 0.sp) = TextStyle(
    fontFamily = PhalanxBodyFontFamily,
    lineHeightStyle = FullLineHeight,
    fontWeight = weight,
    fontSize = size,
    lineHeight = line,
    letterSpacing = spacing
)

private fun label(weight: FontWeight, size: TextUnit, line: TextUnit, spacing: TextUnit = 0.sp) =
    body(weight, size, line, spacing).copy(fontFeatureSettings = TABULAR_FIGURES)

/** One weight step up: the Expressive "emphasized" twin of a style, for a selected or key element. */
private fun TextStyle.emphasized(): TextStyle {
    val current = fontWeight?.weight ?: FontWeight.Normal.weight
    return copy(fontWeight = FontWeight((current + EMPHASIS_STEP).coerceAtMost(FontWeight.Black.weight)))
}

private const val EMPHASIS_STEP = 200

private val DisplayLarge = title(FontWeight.ExtraBold, 54.sp, 60.sp, (-1).sp)
private val DisplayMedium = title(FontWeight.ExtraBold, 45.sp, 52.sp, (-0.75).sp)
private val DisplaySmall = title(FontWeight.Bold, 36.sp, 44.sp, (-0.5).sp)
private val HeadlineLarge = title(FontWeight.Bold, 32.sp, 40.sp, (-0.5).sp)
private val HeadlineMedium = title(FontWeight.Bold, 26.sp, 34.sp, (-0.2).sp)
private val HeadlineSmall = title(FontWeight.Bold, 22.sp, 28.sp)
private val TitleLarge = title(FontWeight.SemiBold, 20.sp, 26.sp)
private val TitleMedium = title(FontWeight.SemiBold, 16.sp, 22.sp, 0.1.sp)
private val TitleSmall = title(FontWeight.Medium, 14.sp, 20.sp, 0.1.sp)
private val BodyLarge = body(FontWeight.Normal, 16.sp, 24.sp, 0.3.sp)
private val BodyMedium = body(FontWeight.Normal, 14.sp, 20.sp, 0.2.sp)
private val BodySmall = body(FontWeight.Normal, 12.sp, 16.sp)
private val LabelLarge = label(FontWeight.SemiBold, 14.sp, 20.sp, 0.1.sp)
private val LabelMedium = label(FontWeight.Medium, 12.sp, 16.sp, 0.4.sp)
private val LabelSmall = label(FontWeight.SemiBold, 10.sp, 14.sp, 0.5.sp)

/**
 * Every style of the scale, the emphasized ones included. A style left out falls back to Material's
 * default, which is the platform font (Roboto on most phones), not this app's: that is how the large
 * top-bar titles and the big avatars' initials used to come out in another typeface.
 */
internal val PhalanxTypography = Typography(
    displayLarge = DisplayLarge,
    displayMedium = DisplayMedium,
    displaySmall = DisplaySmall,
    headlineLarge = HeadlineLarge,
    headlineMedium = HeadlineMedium,
    headlineSmall = HeadlineSmall,
    titleLarge = TitleLarge,
    titleMedium = TitleMedium,
    titleSmall = TitleSmall,
    bodyLarge = BodyLarge,
    bodyMedium = BodyMedium,
    bodySmall = BodySmall,
    labelLarge = LabelLarge,
    labelMedium = LabelMedium,
    labelSmall = LabelSmall,
    displayLargeEmphasized = DisplayLarge.emphasized(),
    displayMediumEmphasized = DisplayMedium.emphasized(),
    displaySmallEmphasized = DisplaySmall.emphasized(),
    headlineLargeEmphasized = HeadlineLarge.emphasized(),
    headlineMediumEmphasized = HeadlineMedium.emphasized(),
    headlineSmallEmphasized = HeadlineSmall.emphasized(),
    titleLargeEmphasized = TitleLarge.emphasized(),
    titleMediumEmphasized = TitleMedium.emphasized(),
    titleSmallEmphasized = TitleSmall.emphasized(),
    bodyLargeEmphasized = BodyLarge.emphasized(),
    bodyMediumEmphasized = BodyMedium.emphasized(),
    bodySmallEmphasized = BodySmall.emphasized(),
    labelLargeEmphasized = LabelLarge.emphasized(),
    labelMediumEmphasized = LabelMedium.emphasized(),
    labelSmallEmphasized = LabelSmall.emphasized()
)
