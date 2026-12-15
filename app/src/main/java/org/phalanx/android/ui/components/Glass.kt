package org.phalanx.android.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

/**
 * Frosted glass (oikos): chrome floating over scrolling content (the top bars, the notices) lets
 * what is under it show through, blurred and tinted by the theme, instead of hiding it behind a
 * solid card. Nothing else gets glass: never rows, cards, sheets or message bubbles.
 *
 * This is the app's glass, which blurs the screens themselves. Null when the "Verre dépoli" setting
 * is off, below Android 12, and while battery saver is on or the system turns blurs off (see
 * [rememberSystemBlurBlock]): there every glass surface stays solid, with its shadow.
 */
val LocalGlass = staticCompositionLocalOf<HazeState?> { null }

/** Android 12 and up: below that Haze would draw a plain scrim, the content sharp through it. */
fun isGlassSupported(): Boolean = HazeBlurDefaults.isBlurEnabledByDefault()

/** The app's glass for the setting's value, see [LocalGlass]. */
@Composable
fun rememberGlass(enabled: Boolean): HazeState? = remember(enabled) {
    if (enabled && isGlassSupported()) HazeState() else null
}

/**
 * A page's own glass, for its top bar: Haze never samples a source the effect itself sits in, so
 * the bar can't use the app's. Null whenever the app's glass is.
 */
@Composable
fun rememberPageGlass(): HazeState? {
    val on = LocalGlass.current != null
    return remember(on) { if (on) HazeState() else null }
}

/** Marks what [state]'s glass blurs. Nothing at all when glass is off. */
fun Modifier.glassSource(state: HazeState?): Modifier = if (state == null) this else hazeSource(state)

/** How much of the glass's own colour covers the blur: enough to keep the text on it legible. */
private const val GLASS_FILL_ALPHA = 0.6f

/** How much the content is blurred: a touch over Haze's default, so text behind can't be read. */
private val GlassBlurRadius = 24.dp

/**
 * Blurs what [state]'s source draws under this node, tinted by [fill] (a colour scheme role, never
 * a neutral grey). The caller clips to its shape first. [alpha] is read while drawing, so a fade
 * recomposes nothing, and at 0 the blur isn't drawn at all. The backdrop is first painted with the
 * screen's background, so an empty area doesn't show the sharp content through the blur.
 */
@Composable
fun Modifier.glass(state: HazeState?, fill: Color, alpha: () -> Float = { 1f }): Modifier {
    if (state == null) return this
    val background = MaterialTheme.colorScheme.background
    val style = remember(background, fill, alpha) {
        HazeBlurStyle {
            blurRadius(GlassBlurRadius)
            backgroundColor(background)
            colorEffects(listOf(HazeColorEffect.tint(fill.copy(alpha = GLASS_FILL_ALPHA))))
            alpha(alpha())
        }
    }
    return hazeBlur(input = HazeInput.Sources(state), style = style)
}

/** The hairline that draws a glass edge now that it has no shadow: white 60% light, 8% dark. */
@Composable
fun glassEdgeColor(): Color {
    val dark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE
    return Color.White.copy(alpha = if (dark) 0.08f else 0.6f)
}

private const val DARK_LUMINANCE = 0.5f

/** A control sitting on glass (a field, a chip): surface-container-lowest at 55%, glass showing. */
@Composable
fun glassControlColor(): Color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.55f)

/**
 * A [Surface] that turns to glass over [state]'s source: its [color] tints the blur, and its
 * shadow, which would show through as a grey smudge, gives way to the [glassEdgeColor] hairline.
 * Over a null [state] it is the same solid card, with its shadow.
 */
@Composable
fun GlassSurface(
    state: HazeState?,
    shape: Shape,
    color: Color,
    shadowElevation: Dp,
    modifier: Modifier = Modifier,
    contentColor: Color = contentColorFor(color),
    content: @Composable () -> Unit
) {
    Surface(
        shape = shape,
        color = if (state == null) color else Color.Transparent,
        contentColor = contentColor,
        shadowElevation = if (state == null) shadowElevation else 0.dp,
        border = if (state == null) null else BorderStroke(1.dp, glassEdgeColor()),
        modifier = modifier.clip(shape).glass(state, color),
        content = content
    )
}
