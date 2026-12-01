package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import org.phalanx.android.R

/**
 * A look picked for one chat, as Instagram's chat themes: the user's bubbles run from [from] to
 * [to], and the blend of the two colours the header, the wash behind the chat and its buttons.
 * [key] is what is stored, so entries can be renamed or reordered without losing a choice.
 */
enum class ChatTheme(val key: String, @StringRes val label: Int, val from: Color, val to: Color) {
    Sunset("sunset", R.string.chat_theme_sunset, SunsetFrom, SunsetTo),
    Ocean("ocean", R.string.chat_theme_ocean, OceanFrom, OceanTo),
    Forest("forest", R.string.chat_theme_forest, ForestFrom, ForestTo),
    Lavender("lavender", R.string.chat_theme_lavender, LavenderFrom, LavenderTo),
    Citrus("citrus", R.string.chat_theme_citrus, CitrusFrom, CitrusTo),
    Berry("berry", R.string.chat_theme_berry, BerryFrom, BerryTo),
    Aurora("aurora", R.string.chat_theme_aurora, AuroraFrom, AuroraTo),
    Candy("candy", R.string.chat_theme_candy, CandyFrom, CandyTo),
    Midnight("midnight", R.string.chat_theme_midnight, MidnightFrom, MidnightTo),
    Graphite("graphite", R.string.chat_theme_graphite, GraphiteFrom, GraphiteTo);

    /** The one colour that stands for the theme, halfway between its two. */
    val tint: Color get() = lerp(from, to, HALF)

    /** The user's bubbles, corner to corner. */
    val bubble: Brush get() = Brush.linearGradient(listOf(from, to))

    companion object {
        fun of(key: String?): ChatTheme? = entries.firstOrNull { it.key == key }
    }
}

/** The chat's colour: its theme's when it has one, else its avatar's; a change of theme fades. */
@Composable
internal fun chatTint(avatarTint: Color, theme: ChatTheme?): Color {
    val tint by animateColorAsState(theme?.tint ?: avatarTint, MaterialTheme.motionScheme.slowEffectsSpec())
    return tint
}

/** The open chat's theme, or null when it wears its avatar's colour. */
internal val LocalChatTheme = staticCompositionLocalOf<ChatTheme?> { null }

private const val HALF = 0.5f

private val SunsetFrom = Color(0xFFFFA06B)
private val SunsetTo = Color(0xFFF06292)
private val OceanFrom = Color(0xFF4FC3F7)
private val OceanTo = Color(0xFF4DB6AC)
private val ForestFrom = Color(0xFFAED581)
private val ForestTo = Color(0xFF4DB6AC)
private val LavenderFrom = Color(0xFFB39DDB)
private val LavenderTo = Color(0xFFF48FB1)
private val CitrusFrom = Color(0xFFFFE082)
private val CitrusTo = Color(0xFFFFAB91)
private val BerryFrom = Color(0xFFBA68C8)
private val BerryTo = Color(0xFFF06292)
private val AuroraFrom = Color(0xFF80DEEA)
private val AuroraTo = Color(0xFFB388FF)
private val CandyFrom = Color(0xFFF8BBD0)
private val CandyTo = Color(0xFFB2EBF2)
private val MidnightFrom = Color(0xFF5C6BC0)
private val MidnightTo = Color(0xFF283593)
private val GraphiteFrom = Color(0xFF90A4AE)
private val GraphiteTo = Color(0xFF546E7A)
