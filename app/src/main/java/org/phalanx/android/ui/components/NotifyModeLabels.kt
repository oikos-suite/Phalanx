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

/**
 * The quick toggle's label: what the room is set to when it is quiet, the action when it is not,
 * so the button never leaves the user guessing whether it says the state or the action.
 */
@get:StringRes
internal val NotifyMode.toggleLabel: Int
    get() = when (this) {
        NotifyMode.All -> R.string.menu_mute
        NotifyMode.Mentions -> R.string.notify_mentions
        NotifyMode.Muted -> R.string.notify_muted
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

/** A quiet room is brought back to every message; a room at the default is muted outright. */
internal fun NotifyMode.toggled(): NotifyMode = if (this == NotifyMode.All) NotifyMode.Muted else NotifyMode.All
