package org.phalanx.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/** A face with nothing known about it, and the fallback while one loads: a soft rounded square. */
internal val AvatarShape: Shape = RoundedCornerShape(percent = 40)

/**
 * A chat's face, in M3 Expressive's shapes: a nine-sided cookie for a person, a four-leaf clover for
 * a group, so the two read apart at a glance before any name does.
 */
@Composable
internal fun faceShape(isDirect: Boolean): Shape =
    (if (isDirect) MaterialShapes.Cookie9Sided else MaterialShapes.Clover4Leaf).toShape()

/** The ink on a face with no picture: dark, as every [avatarTone] is light. */
internal val AvatarInk = Color(0xFF1D1A14)

/** The tag on something waiting on the user's answer, and on something they promised. */
internal val QuestionTone = Color(0xFFE6C77A)
internal val PromiseTone = Color(0xFF9FD3C7)

private val Tones = listOf(
    Color(0xFFF2A679),
    Color(0xFF9FD3C7),
    Color(0xFF8EC5E8),
    Color(0xFFE8A0B4),
    Color(0xFFF5C99B),
    Color(0xFFB39DDB),
    Color(0xFFC5D98F),
    Color(0xFFE6C77A),
    Color(0xFFD9B38C)
)

/**
 * The tone a face with no picture falls on: one per name, the same every time and on every
 * device, so people are told apart at a glance.
 */
internal fun avatarTone(name: String): Color = Tones[Math.floorMod(name.hashCode(), Tones.size)]

/** A stable colour per sender from the theme's accent roles, so names stay legible in any palette. */
@Composable
internal fun senderColor(sender: String): Color {
    val colors = MaterialTheme.colorScheme
    val palette = listOf(colors.primary, colors.tertiary, colors.secondary)
    return palette[Math.floorMod(sender.hashCode(), palette.size)]
}
