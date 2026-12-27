package org.phalanx.android.ui.screens.roomlist

import androidx.compose.ui.graphics.Color
import org.phalanx.android.data.model.Bridge

/** The network's own colour, the one its app icon wears: the badges take it. */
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
