package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/**
 * The account's blocked users, each with an unblock button; with none, one quiet row that says so
 * and how to block. The list lives on the server, so it is the same on every device.
 */
@Composable
internal fun BlockedUsersSection(blocked: List<String>?, onUnblock: (String) -> Unit) {
    val users = blocked.orEmpty()
    if (users.isEmpty()) {
        SegmentedRow(
            headline = stringResource(if (blocked == null) R.string.loading else R.string.settings_blocked_none),
            supporting = stringResource(R.string.settings_blocked_summary),
            shape = segmentedShape(0, 1),
            modifier = Modifier.padding(top = 16.dp),
            leading = { Icon(Symbols.Block, contentDescription = null) }
        )
        return
    }
    SegmentedSection(stringResource(R.string.settings_blocked_users)) {
        users.forEachIndexed { index, userId ->
            SegmentedRow(
                headline = userId,
                shape = segmentedShape(index, users.size),
                leading = { Icon(Symbols.Block, contentDescription = null) },
                trailing = {
                    PressTextButton(onClick = { onUnblock(userId) }) { Text(stringResource(R.string.settings_unblock)) }
                }
            )
        }
    }
}
