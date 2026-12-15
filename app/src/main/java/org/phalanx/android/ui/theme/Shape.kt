package org.phalanx.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Every rounded corner in the app comes from here, on oikos's scale (8, 12, 18, 26, 36, plus the
 * chip's 10, the tile's 24 and the card's 28). ShapeScaleTest fails on any other radius written in
 * a screen, so two things of the same kind never end up a few dp apart.
 */

/** Something small inside a card: a thumbnail, a quote, a picker row. */
internal val SmallShape = RoundedCornerShape(12.dp)

/** Something inside a card or over the content: a field, a banner, an inner panel. */
internal val MediumShape = RoundedCornerShape(18.dp)

/** A tile: a settings page, an attachment kind, a call to action inside a list. */
internal val TileShape = RoundedCornerShape(24.dp)

/** Expressive shape scale — noticeably rounder than baseline Material, for a soft, tactile feel. */
internal val PhalanxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = SmallShape,
    medium = MediumShape,
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

/** A filter chip: a little rounder than baseline Material. */
internal val ChipShape = RoundedCornerShape(10.dp)

/** A card standing on its own: a group, a summary, something to act on. */
internal val CardShape = RoundedCornerShape(28.dp)
