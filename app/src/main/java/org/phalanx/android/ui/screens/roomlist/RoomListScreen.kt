package org.phalanx.android.ui.screens.roomlist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.LiftOverlay
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.components.RoomListPlaceholder
import org.phalanx.android.ui.screens.search.SearchOverlay

@Composable
fun RoomListScreen(
    onOpenRoom: (String) -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBridges: () -> Unit,
    onOpenCatchUp: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenPeople: () -> Unit,
    viewModel: RoomListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val avatar by viewModel.avatar.collectAsStateWithLifecycle()
    val actionFailed by viewModel.actionFailed.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val catchUp by viewModel.catchUp.collectAsStateWithLifecycle()
    val reminders by viewModel.reminderCount.collectAsStateWithLifecycle()
    var menuFor by remember { mutableStateOf<RoomSummary?>(null) }
    val peek: PeekViewModel = hiltViewModel()
    val peekLines by peek.lines.collectAsStateWithLifecycle()
    var searching by rememberSaveable { mutableStateOf(false) }
    var searchFrom by remember { mutableStateOf(Offset.Zero) }
    var accountOpen by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { NoticeHostState() }
    val failure = stringResource(R.string.timeline_action_failed)
    LaunchedEffect(actionFailed) {
        if (actionFailed) {
            snackbar.showReport(failure, failure = true)
            viewModel.dismissFailure()
        }
    }
    val resources = LocalResources.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scope = rememberCoroutineScope()
    val loaded = state as? RoomListUiState.Loaded

    // From the menu or a swipe: archiving offers an undo, unarchiving needs none.
    fun toggleArchived(room: RoomSummary) {
        val archiving = !room.isLowPriority
        viewModel.setArchived(room, archiving)
        if (archiving) {
            val message = resources.getString(R.string.roomlist_archived, room.name)
            scope.launch {
                snackbar.showUndo(message, resources.getString(R.string.undo)) { viewModel.setArchived(room, false) }
            }
        }
    }
    // Another list starts at its top, so the bar over it comes back, clear.
    LaunchedEffect(loaded?.filter, loaded?.source) {
        scrollBehavior.state.heightOffset = 0f
        scrollBehavior.state.contentOffset = 0f
    }
    // A filter is a place the list went to: going back leaves it, not the app.
    BackHandler(enabled = loaded != null && loaded.filter != RoomFilter.All) { viewModel.setFilter(RoomFilter.All) }
    GlassScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            RoomListTopBar(
                title = loaded?.filter?.takeIf { it != RoomFilter.All }?.label ?: R.string.roomlist_title,
                scrollBehavior = scrollBehavior,
                actions = {
                    if (loaded != null) FilterButton(loaded.filter, loaded.archivedCount, viewModel::setFilter)
                    AccountButton(profile?.label.orEmpty(), avatar) { accountOpen = true }
                }
            )
        },
        bottomBar = {
            loaded?.let {
                HomeBar(
                    sources = it.sources,
                    selected = it.source,
                    onSource = viewModel::setSource,
                    onSearch = { searching = true },
                    onSearchPlaced = { at -> searchFrom = at }
                )
            }
        },
        notices = snackbar
    ) { padding ->
        // Keyed on the kind of state, so the skeleton fades into the list once, not on every update.
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedContent(
            targetState = state,
            contentKey = { it::class },
            transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) }
        ) { current ->
            when (current) {
                RoomListUiState.Loading -> RoomListPlaceholder(padding)
                is RoomListUiState.Loaded -> RoomList(
                    current,
                    drafts,
                    padding,
                    catchUp,
                    onOpenCatchUp,
                    onOpenRoom,
                    onLongClick = {
                        menuFor = it
                        peek.peek(it.id)
                    },
                    liftedId = menuFor?.id,
                    onToggleRead = { viewModel.setUnread(it, !it.hasUnread) },
                    onToggleArchived = ::toggleArchived
                )
            }
        }
    }

    SearchReveal(searching, from = { searchFrom }) {
        SearchOverlay(onClose = { searching = false }, onOpenRoom = onOpenRoom, onOpenMessage = onOpenMessage)
    }

    if (accountOpen) {
        // Each place closes the sheet first, so coming back from it finds the chats.
        fun going(to: () -> Unit): () -> Unit = {
            accountOpen = false
            to()
        }
        AccountSheet(
            account = profile,
            avatar = avatar,
            reminders = reminders,
            archived = loaded?.archivedCount ?: 0,
            onDismiss = { accountOpen = false },
            places = AccountPlaces(
                account = going(onOpenAccount),
                bookmarks = going(onOpenBookmarks),
                reminders = going(onOpenReminders),
                archived = going {
                    viewModel.setSource(RoomSource.All)
                    viewModel.setFilter(RoomFilter.Archived)
                },
                people = going(onOpenPeople),
                bridges = going(onOpenBridges),
                settings = going(onOpenSettings)
            )
        )
    }

    // The menu follows the room as its actions land, so a toggle shows its new state at once.
    val menuRoom = menuFor?.let { picked -> loaded?.rooms?.firstOrNull { it.id == picked.id } ?: picked }
    val left = stringResource(R.string.roomlist_left, menuRoom?.name.orEmpty())
    LiftOverlay(
        item = menuRoom,
        onDismiss = { menuFor = null },
        closeLabel = stringResource(R.string.menu_close),
        stage = { room -> PeekCard(room, peekLines) },
        sheet = { room ->
            RoomActions(
                room = room,
                onToggleRead = { viewModel.setUnread(room, !room.hasUnread) },
                onToggleFavourite = { viewModel.setFavourite(room, !room.isFavourite) },
                onNotifyMode = { viewModel.setNotifyMode(room, it) },
                onArchive = {
                    menuFor = null
                    toggleArchived(room)
                },
                onDetails = {
                    menuFor = null
                    onOpenDetails(room.id)
                },
                onLeave = {
                    menuFor = null
                    viewModel.leave(room)
                    scope.launch { snackbar.showReport(left) }
                }
            )
        }
    )
}
