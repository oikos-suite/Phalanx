package org.phalanx.android.ui.screens.roomlist

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import org.phalanx.android.data.model.Bridge

/**
 * The glow at the top of the home screen: the network's own colour while its tab is picked, so
 * the screen says which network it shows before any row does; the theme's accent for all chats
 * and for Matrix. Only the glow takes these colours: icons and text stay in the theme's.
 */
@Composable
internal fun RoomSource.glowTint(): Color {
    val bridge = (this as? RoomSource.Network)?.bridge
    return bridge?.let { NetworkTints[it] } ?: MaterialTheme.colorScheme.primary
}

private val NetworkTints = mapOf(
    Bridge.WhatsApp to Color(0xFF25D366),
    Bridge.Signal to Color(0xFF3A76F0),
    Bridge.Telegram to Color(0xFF2AABEE),
    Bridge.Discord to Color(0xFF5865F2),
    Bridge.Instagram to Color(0xFFE1306C),
    Bridge.Messenger to Color(0xFF0084FF),
    Bridge.Meta to Color(0xFF0866FF),
    Bridge.Slack to Color(0xFFE01E5A),
    Bridge.LinkedIn to Color(0xFF0A66C2),
    Bridge.Bluesky to Color(0xFF1185FE)
)
