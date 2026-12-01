package org.phalanx.android.ui.screens.room

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.phalanx.android.ui.theme.AvatarInk

/**
 * The open chat's own colour ([rememberRoomTint]): the user's bubbles and the record button wear
 * it, so each chat looks like its face in the list. Unspecified outside a chat.
 */
internal val LocalRoomTint = staticCompositionLocalOf { Color.Unspecified }

/** Legible ink on [tint]: dark on a light tone, white on a deep one. */
internal fun inkOn(tint: Color): Color = if (tint.luminance() > INK_SWITCH) AvatarInk else Color.White

private const val INK_SWITCH = 0.4f
