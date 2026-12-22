package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.SectionLabel
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.screens.room.ChatPickerSheet
import org.phalanx.android.ui.theme.Symbols

/**
 * "Also on": the same conversation's chats on other networks, each opening that chat. Nothing shows
 * until one is linked, from [LinkChatRow].
 */
@Composable
internal fun AlsoOnSection(onOpenRoom: (String) -> Unit, viewModel: AlsoOnViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.others.isEmpty()) return
    SectionLabel(stringResource(R.string.details_also_on))
    AlsoOnChips(state.others, onOpen = onOpenRoom, modifier = Modifier.padding(horizontal = 8.dp))
}

/** Links another of the user's chats to this conversation by hand, one-to-one or group. */
@Composable
internal fun LinkChatRow(shape: Shape, viewModel: AlsoOnViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    var picking by rememberSaveable { mutableStateOf(false) }
    SegmentedRow(
        headline = stringResource(R.string.details_link_chat),
        supporting = if (failed) stringResource(R.string.people_failed) else null,
        supportingColor = MaterialTheme.colorScheme.error,
        shape = shape,
        leading = { Icon(Symbols.Link, contentDescription = null) },
        interaction = Modifier.clickable(role = Role.Button) { picking = true }
    )
    if (picking) {
        ChatPickerSheet(
            R.string.details_link_chat_title,
            state.candidates,
            onPick = { chat ->
                picking = false
                viewModel.link(chat)
            },
            onDismiss = { picking = false }
        )
    }
}
