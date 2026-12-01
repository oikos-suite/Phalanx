package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/** What one direction of a row's swipe does: its icon, its word and its colours. */
internal class SwipeAction(
    val icon: ImageVector,
    @StringRes val label: Int,
    val container: Color,
    val content: Color,
    val perform: () -> Unit
)
