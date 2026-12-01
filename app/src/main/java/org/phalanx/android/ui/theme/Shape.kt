package org.phalanx.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Expressive shape scale — noticeably rounder than baseline Material, for a soft, tactile feel. */
internal val PhalanxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

/** A filter chip: a little rounder than baseline Material. */
internal val ChipShape = RoundedCornerShape(10.dp)

/** A card standing on its own: a group, a summary, something to act on. */
internal val CardShape = RoundedCornerShape(28.dp)
