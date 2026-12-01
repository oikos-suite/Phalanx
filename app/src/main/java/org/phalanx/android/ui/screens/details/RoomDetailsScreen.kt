package org.phalanx.android.ui.screens.details

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.BackButton
import org.phalanx.android.ui.components.InlineConfirm
import org.phalanx.android.ui.components.OpenFileEffect
import org.phalanx.android.ui.components.PhalanxSnackbarHost
import org.phalanx.android.ui.components.ScrollHairline
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.scrolledPastTop
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.screens.room.ChatThemeViewModel
import org.phalanx.android.ui.screens.room.ProtectedRoomScreen
import org.phalanx.android.ui.screens.room.chatTint
import org.phalanx.android.ui.screens.room.rememberRoomTint
import org.phalanx.android.ui.screens.room.roomTint
import org.phalanx.android.ui.theme.Symbols

/** Everything about one conversation: who and what it is, pinned messages, shared media and files. */
@Composable
fun RoomDetailsScreen(
    onBack: () -> Unit,
    onLeft: () -> Unit,
    onJumpTo: (roomId: String, eventId: String) -> Unit,
    onOpenMedia: (roomId: String, entryId: String) -> Unit,
    onShowAll: (roomId: String, files: Boolean) -> Unit,
    onOpenRoom: (String) -> Unit,
    viewModel: RoomDetailsViewModel = hiltViewModel()
) {
    val room by viewModel.room.collectAsStateWithLifecycle()
    val trust by viewModel.trust.collectAsStateWithLifecycle()
    val pinned by viewModel.pinned.collectAsStateWithLifecycle()
    val media by viewModel.mediaItems.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val openRequest by viewModel.openRequest.collectAsStateWithLifecycle()
    val left by viewModel.left.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    ProtectedRoomScreen()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(left) { if (left) onLeft() }
    val noticeText = notice?.let { stringResource(it) }
    LaunchedEffect(noticeText) {
        if (noticeText != null) {
            snackbar.showSnackbar(noticeText)
            viewModel.dismissNotice()
        }
    }
    OpenFileEffect(openRequest, viewModel::onOpened) { viewModel.notify(R.string.timeline_open_failed) }

    val open = { message: TimelineEntry.Message ->
        when (val body = message.body) {
            is MessageBody.Image, is MessageBody.Video -> onOpenMedia(viewModel.roomId, message.id)
            is MessageBody.File -> viewModel.openFile(body.media, body.filename, body.mimeType)
            is MessageBody.Audio -> viewModel.openFile(body.media, body.filename, body.mimeType)
            else -> Unit
        }
    }
    val hasMore by viewModel.hasMoreMedia.collectAsStateWithLifecycle()
    var showAllMembers by rememberSaveable { mutableStateOf(false) }
    val members by viewModel.members.collectAsStateWithLifecycle()

    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val translator: RoomTranslateViewModel = hiltViewModel()
    val translation by translator.state.collectAsStateWithLifecycle()
    // The chat's own colour washes down from the top, as it does in the chat itself.
    val avatarTint = rememberRoomTint(room?.avatar, room?.name.orEmpty())
    val chatTheme by hiltViewModel<ChatThemeViewModel>().theme.collectAsStateWithLifecycle()
    val tint = chatTint(avatarTint, chatTheme)
    Scaffold(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface).roomTint(tint),
        containerColor = Color.Transparent,
        topBar = {
            Column {
                // Once the face has scrolled away, the bar takes a ground of its own and the name.
                val away = list.headerScrolledAway()
                val bar by animateColorAsState(
                    if (away) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent,
                    MaterialTheme.motionScheme.defaultEffectsSpec()
                )
                TopAppBar(
                    title = { room?.let { CollapsedTitle(it, away) } },
                    navigationIcon = { BackButton(onBack) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bar)
                )
                ScrollHairline(list.scrolledPastTop())
            }
        },
        snackbarHost = { PhalanxSnackbarHost(snackbar) }
    ) { padding ->
        val current = room ?: return@Scaffold
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 24.dp
            )
        ) {
            item {
                // The face lifts, shrinks and fades as it scrolls under the bar.
                Box(
                    Modifier.graphicsLayer {
                        val gone = if (list.firstVisibleItemIndex > 0) {
                            1f
                        } else {
                            (list.firstVisibleItemScrollOffset / size.height.coerceAtLeast(1f)).coerceIn(0f, 1f)
                        }
                        transformOrigin = TransformOrigin(CENTRE, 0f)
                        scaleX = 1f - gone * HEADER_SHRINK
                        scaleY = 1f - gone * HEADER_SHRINK
                        alpha = 1f - gone
                    }
                ) {
                    DetailsHeader(
                        current,
                        trust,
                        translating = if (translation.installed.isEmpty()) null else translation.chosen != null,
                        onFavourite = viewModel::setFavourite,
                        onUnread = viewModel::setUnread,
                        // The pinned messages sit near the foot, ahead of the last few fixed sections.
                        onPinned = {
                            val at = list.layoutInfo.totalItemsCount - TAIL_ITEMS - pinnedItems(pinned)
                            scope.launch { list.animateScrollToItem(at.coerceAtLeast(0)) }
                        },
                        onTranslate = translator::setEnabled
                    )
                }
            }
            item { AlsoOnSection(onOpenRoom) }
            item { DetailsNotifySection(current.notifyMode, viewModel::setNotifyMode) }
            item { ChatThemeSection(avatarTint) }
            mediaSections(media, hasMore, onShowAll = { files -> onShowAll(viewModel.roomId, files) }, onOpen = open)
            membersSection(members, showAllMembers) { showAllMembers = true }
            item { DetailsPrivacySection(prefs, viewModel) }
            pinnedSection(pinned) { eventId -> onJumpTo(viewModel.roomId, eventId) }
            item { DetailsTranslateSection(translator) }
            item { ManageSection(current.name, current.dmUserId, viewModel::block, viewModel::leave) }
        }
    }
}

/** Blocking the person and leaving, each asking in place before it happens. */
@Composable
private fun ManageSection(name: String, dmUser: String?, onBlock: (String) -> Unit, onLeave: () -> Unit) {
    SegmentedSection(stringResource(R.string.details_manage)) {
        val count = if (dmUser != null) 2 else 1
        if (dmUser != null) {
            InlineConfirm(
                icon = Symbols.Block,
                label = stringResource(R.string.action_block),
                question = stringResource(R.string.block_title, name),
                body = stringResource(R.string.block_body),
                confirmLabel = stringResource(R.string.action_block),
                onConfirm = { onBlock(dmUser) },
                shape = segmentedShape(0, count)
            )
        }
        InlineConfirm(
            icon = Symbols.Logout,
            label = stringResource(R.string.room_action_leave),
            question = stringResource(R.string.details_leave_title),
            body = stringResource(R.string.leave_body),
            confirmLabel = stringResource(R.string.room_action_leave),
            onConfirm = onLeave,
            shape = segmentedShape(count - 1, count)
        )
    }
}

private const val HEADER_SHRINK = 0.6f
private const val CENTRE = 0.5f

// After the pinned messages: translation and managing the chat, one item each.
private const val TAIL_ITEMS = 2

/** The items [pinnedSection] adds: its title, then each message or one line saying there is none. */
private fun pinnedItems(pinned: List<TimelineEntry.Message>?) = 1 + (pinned?.size ?: 0).coerceAtLeast(1)

private fun LazyListScope.pinnedSection(pinned: List<TimelineEntry.Message>?, onOpen: (eventId: String) -> Unit) {
    item { DetailsSectionTitle(R.string.details_pinned) }
    if (pinned.isNullOrEmpty()) {
        item { EmptyNote(stringResource(if (pinned == null) R.string.loading else R.string.details_pinned_none)) }
        return
    }
    itemsIndexed(pinned, key = { _, message -> "pin-${message.id}" }) { index, message ->
        // Pinned events always come from the server, so they always have an event ID.
        PinnedRow(message, segmentedShape(index, pinned.size)) { message.eventId?.let(onOpen) }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
internal fun DetailsSectionTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp)
    )
}
