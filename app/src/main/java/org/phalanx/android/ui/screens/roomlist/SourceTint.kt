package org.phalanx.android.ui.screens.roomlist

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.phalanx.android.data.model.Bridge

/**
 * The glow at the top of the home screen: the network's own colour while its tab is picked, so
 * the screen says which network it shows before any row does; the theme's accent for all chats,
 * for Matrix and for a brand too dark to glow. Icons and text stay in the theme's colours.
 */
@Composable
internal fun RoomSource.glowTint(): Color {
    val brand = (this as? RoomSource.Network)?.bridge?.brand
    return brand?.takeIf { it.luminance() > MIN_GLOW } ?: MaterialTheme.colorScheme.primary
}

/** The network's own colour, the one its app icon wears: the glow and the badges take it. */
internal val Bridge.brand: Color
    get() = when (this) {
        Bridge.WhatsApp -> Color(0xFF25D366)
        Bridge.Signal -> Color(0xFF3A76F0)
        Bridge.Telegram -> Color(0xFF2AABEE)
        Bridge.Discord -> Color(0xFF5865F2)
        Bridge.Instagram -> Color(0xFFE1306C)
        Bridge.Messenger -> Color(0xFF0084FF)
        Bridge.Meta -> Color(0xFF0866FF)
        Bridge.Slack -> Color(0xFFE01E5A)
        Bridge.GoogleMessages -> Color(0xFF1A73E8)
        Bridge.LinkedIn -> Color(0xFF0A66C2)
        Bridge.Twitter -> Color(0xFF000000)
        Bridge.Bluesky -> Color(0xFF1185FE)
        Bridge.IMessage -> Color(0xFF34C759)
    }

/** X's black would leave the screen without a glow. */
private const val MIN_GLOW = 0.05f
