package org.phalanx.android.ui.screens.room

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.phalanx.android.ui.theme.DarkInk

/**
 * The colour of the user's own bubbles in the open chat, from [ChatColours], which the record and
 * send buttons share. It eases when it changes, so only what reads it redraws. Unspecified outside
 * a chat.
 */
internal val LocalRoomTint = compositionLocalOf { Color.Unspecified }

/** Legible ink on [tint]: dark on a light tone, white on a deep one. */
internal fun inkOn(tint: Color): Color = if (tint.luminance() > INK_SWITCH) DarkInk else Color.White

private const val INK_SWITCH = 0.4f
