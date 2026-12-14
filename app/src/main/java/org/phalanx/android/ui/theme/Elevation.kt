package org.phalanx.android.ui.theme

import androidx.compose.ui.unit.dp

/**
 * The three heights a surface may stand at over the screen, from Material's elevation levels,
 * so a shadow says the same thing wherever it is: a card resting on the page, a control floating
 * over the content, or something picked up out of it.
 */
internal object Elevation {
    /** A card set on the page, a little off it: the catch-up summary in a conversation. */
    val Resting = 3.dp

    /** A control floating over content that scrolls under it: notices, the jump to unread. */
    val Floating = 6.dp

    /** What a long press lifted out of the screen: the peeked chat, the message and its menu. */
    val Lifted = 8.dp
}
