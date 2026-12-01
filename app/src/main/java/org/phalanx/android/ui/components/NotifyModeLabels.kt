package org.phalanx.android.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import org.phalanx.android.R
import org.phalanx.android.data.model.NotifyMode
import org.phalanx.android.ui.theme.Symbols

/** The bell for each mode, the same in the list, its menu and the room's details. */
internal val NotifyMode.icon: ImageVector
    @Composable get() = when (this) {
        NotifyMode.All -> Symbols.Notifications
        NotifyMode.Mentions -> Symbols.AlternateEmail
        NotifyMode.Muted -> Symbols.NotificationsOff
    }

/** Its name as one of three choices. */
@get:StringRes
internal val NotifyMode.choiceLabel: Int
    get() = when (this) {
        NotifyMode.All -> R.string.notify_all
        NotifyMode.Mentions -> R.string.notify_mentions
        NotifyMode.Muted -> R.string.notify_muted
    }

/** What the mode means, under the choices. */
@get:StringRes
internal val NotifyMode.explanation: Int
    get() = when (this) {
        NotifyMode.All -> R.string.notify_all_summary
        NotifyMode.Mentions -> R.string.notify_mentions_summary
        NotifyMode.Muted -> R.string.notify_muted_summary
    }
