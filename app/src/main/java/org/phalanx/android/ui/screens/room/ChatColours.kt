package org.phalanx.android.ui.screens.room

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import org.phalanx.android.ui.theme.bubbleOf
import org.phalanx.android.ui.theme.wearing

/**
 * Everything of one chat, wearing that chat's colour: the scheme's accent and its greys lean to
 * [seed], the colour of its face, so the page, the bubbles, the links and the sheets it opens all
 * belong to the same person at a glance. A [theme] picked for the chat stands in for its face.
 *
 * Only the bubbles' colour eases from one to the next. The scheme changes at once: every part of the
 * screen reads it, and animating it would redraw them all on each frame.
 */
@Composable
internal fun ChatColours(seed: Color, theme: ChatTheme?, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val colour = theme?.tint ?: seed
    val worn = remember(scheme, colour) { scheme.wearing(colour) }
    val bubble by animateColorAsState(
        theme?.tint ?: scheme.bubbleOf(seed),
        MaterialTheme.motionScheme.slowEffectsSpec()
    )
    MaterialExpressiveTheme(colorScheme = worn) {
        CompositionLocalProvider(
            LocalRoomTint provides bubble,
            LocalChatTheme provides theme,
            content = content
        )
    }
}
