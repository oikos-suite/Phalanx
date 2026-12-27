package org.phalanx.android.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/** A group's face: a square softened enough to sit in a column of circles. */
private val GroupShape: Shape = RoundedCornerShape(percent = 32)

/**
 * A chat's face: a circle for a person, a soft square for a group, so the two read apart before any
 * name does and a photo is never cut by an ornament.
 */
internal fun faceShape(isDirect: Boolean): Shape = if (isDirect) CircleShape else GroupShape

/** Dark ink for a light ground picked by the user, such as a chat theme's. */
internal val DarkInk = Color(0xFF1D1A14)

/** A ground and the ink that reads on it, both of one hue. */
@Immutable
internal class Tone(val container: Color, val content: Color)

/**
 * One hue of the faces, from its [seed]. Every hue's pair shares one lightness and one strength per
 * theme, so no face shouts over another.
 */
internal enum class Hue(val seed: Color) {
    Violet(VioletSeed),
    Blue(BlueSeed),
    Sky(SkySeed),
    Teal(TealSeed),
    Green(GreenSeed),
    Rose(RoseSeed),
    Magenta(MagentaSeed),
    Coral(CoralSeed),
    Amber(AmberSeed);

    private val dark = Tone(seed.tone(lightness = 0.47f, maxChroma = 0.09f), seed.tone(0.95f, maxChroma = 0.03f))
    private val light = Tone(seed.tone(lightness = 0.89f, maxChroma = 0.06f), seed.tone(0.38f, maxChroma = 0.1f))

    val tone: Tone
        @Composable get() = if (MaterialTheme.colorScheme.isDark) dark else light

    companion object {
        /** One per name, the same every time and on every device, so people are told apart at a glance. */
        fun of(name: String): Hue = entries[Math.floorMod(name.hashCode(), entries.size)]
    }
}

private val VioletSeed = Color(0xFF6A5AA8)
private val BlueSeed = Color(0xFF2F62B0)
private val SkySeed = Color(0xFF006E98)
private val TealSeed = Color(0xFF007373)
private val GreenSeed = Color(0xFF007A4B)
private val RoseSeed = Color(0xFFA23E5B)
private val MagentaSeed = Color(0xFF8C458A)
private val CoralSeed = Color(0xFFA1432C)
private val AmberSeed = Color(0xFF8D5800)

/** A sender's name over their messages, in the hue of their face. */
@Composable
internal fun senderColor(sender: String): Color {
    val seed = Hue.of(sender).seed
    return if (MaterialTheme.colorScheme.isDark) {
        seed.tone(lightness = 0.82f, maxChroma = 0.09f)
    } else {
        seed.tone(lightness = 0.45f, maxChroma = 0.11f)
    }
}
