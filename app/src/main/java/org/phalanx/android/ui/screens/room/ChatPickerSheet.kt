package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.core.contacts.nameKey
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.SearchField
import org.phalanx.android.ui.components.SheetRow
import org.phalanx.android.ui.components.SheetTitle
import org.phalanx.android.ui.components.rememberFullSheetState
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceIcon
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

/**
 * Picks one of the user's chats by name, whatever it is for, as [title] says: where a message or a
 * share goes, or which chat is the same person's. A bridged chat carries its network's mark, since
 * one person may have a chat on each. [chats] is null while the list loads.
 */
@Composable
internal fun ChatPickerSheet(
    @StringRes title: Int,
    chats: List<RoomSummary>?,
    onPick: (RoomSummary) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val shown = remember(chats, query) { chats?.filter { nameKey(query) in nameKey(it.name) } }
    ModalSheet(onDismissRequest = onDismiss, sheetState = rememberFullSheetState()) {
        SheetTitle(stringResource(title))
        SearchField(query, { query = it }, R.string.forward_search, Modifier.padding(horizontal = 16.dp))
        when {
            shown == null -> Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) { LoadingIndicator() }
            shown.isEmpty() -> EmptyState(Symbols.Search, stringResource(R.string.details_link_chat_none))
            else -> LazyColumn(Modifier.padding(top = 8.dp).navigationBarsPadding().imePadding()) {
                items(shown, key = { it.id }) { chat ->
                    SheetRow(
                        chat.name,
                        Modifier.clickable(role = Role.Button) { onPick(chat) },
                        leading = { MatrixAvatar(chat.name, chat.avatar, 40.dp, shape = faceShape(chat.isDirect)) },
                        trailing = chat.bridge?.let { bridge -> { SourceIcon(RoomSource.Network(bridge), 20.dp) } }
                    )
                }
            }
        }
    }
}
