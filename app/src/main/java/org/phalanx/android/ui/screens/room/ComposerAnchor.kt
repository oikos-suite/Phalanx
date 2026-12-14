package org.phalanx.android.ui.screens.room

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

/**
 * Where the composer's field ends on screen. A message just sent leaves from there, sliding out
 * from under the composer into its place, so the words visibly go from the field to the
 * conversation instead of vanishing from one and appearing in the other.
 */
@Stable
internal class ComposerAnchor {
    /** The field's bottom edge in root pixels; NaN until the field is laid out. */
    var bottom by mutableFloatStateOf(Float.NaN)
        private set

    fun place(coordinates: LayoutCoordinates) {
        bottom = coordinates.bottomInRoot()
    }

    /** How far below [coordinates] the field ends, or null before the field is laid out. */
    fun riseTo(coordinates: LayoutCoordinates): Float? =
        bottom.takeUnless { it.isNaN() }?.let { (it - coordinates.bottomInRoot()).coerceAtLeast(0f) }
}

/** Provided by the conversation; null elsewhere, where messages rise by a fixed step instead. */
internal val LocalComposerAnchor = staticCompositionLocalOf<ComposerAnchor?> { null }

/** Marks the composer's field as the place sent messages leave from. */
internal fun Modifier.composerAnchor(anchor: ComposerAnchor?): Modifier =
    if (anchor == null) this else onGloballyPositioned(anchor::place)

private fun LayoutCoordinates.bottomInRoot() = positionInRoot().y + size.height
