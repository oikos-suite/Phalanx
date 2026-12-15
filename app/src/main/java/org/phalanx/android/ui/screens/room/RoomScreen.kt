package org.phalanx.android.ui.screens.room

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.OpenFileEffect
import org.phalanx.android.ui.components.TimelinePlaceholder
import org.phalanx.android.ui.components.TopNoticeHost
import org.phalanx.android.ui.components.screenGlow

@Composable
fun RoomScreen(
    onBack: () -> Unit,
    onOpenDetails: (roomId: String) -> Unit,
    onOpenMedia: (roomId: String, entryId: String) -> Unit,
    onOpenRoom: (roomId: String) -> Unit,
    viewModel: RoomViewModel = hiltViewModel(),
    summary: SummaryViewModel = hiltViewModel(),
    unread: UnreadViewModel = hiltViewModel(),
    reactorsModel: ReactorsViewModel = hiltViewModel()
) {
    val kitchen: KitchenViewModel = hiltViewModel()
    ProtectedRoomScreen()
    val transcripts: TranscriptViewModel = hiltViewModel()
    val linkPreviews: LinkPreviewViewModel = hiltViewModel()
    val autoTranslations: AutoTranslateViewModel = hiltViewModel()
    val dictation: DictationViewModel = hiltViewModel()
    val canDictate by dictation.available.collectAsStateWithLifecycle()
    val dictating by dictation.writing.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val composerState by viewModel.composer.state.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val openRequest by viewModel.openRequest.collectAsStateWithLifecycle()
    val header by viewModel.header.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val focus by viewModel.focus.collectAsStateWithLifecycle()
    val thread by viewModel.thread.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<TimelineEntry.Message?>(null) }
    var profileOf by remember { mutableStateOf<String?>(null) }
    var attaching by remember { mutableStateOf(false) }
    var stickering by remember { mutableStateOf(false) }
    var editingImage by remember { mutableStateOf<String?>(null) }
    var scheduling by remember { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    val roomSearch: RoomSearchViewModel = hiltViewModel()
    val scheduled by viewModel.scheduled.collectAsStateWithLifecycle()
    val launchers = rememberAttachLaunchers(viewModel)

    LifecycleResumeEffect(viewModel) {
        viewModel.onShown()
        onPauseOrDispose { viewModel.onHidden() }
    }

    OpenFileEffect(openRequest, viewModel::onOpened) { viewModel.notify(R.string.timeline_open_failed) }

    val actions = remember(viewModel) {
        MessageActions(
            // In a person's thread, the media sits in the chat it came from, under that chat's row ID.
            onOpenMedia = { viewModel.originOf(it.id).let { (room, id) -> onOpenMedia(room, id) } },
            onOpenFile = viewModel::openFile,
            resolveFile = viewModel::fileUri,
            onToggleReaction = viewModel::toggleReaction,
            onVote = viewModel::vote,
            onShowReactors = reactorsModel::show,
            onReply = viewModel.composer::reply,
            onRetry = viewModel::retrySend,
            onLongPress = { selected = it },
            onOpenProfile = { profileOf = it },
            onJumpTo = viewModel::jumpTo
        )
    }
    val composerActions = remember(viewModel) {
        val composer = viewModel.composer
        ComposerActions(
            onDraftChange = composer::onDraftChange,
            onPickSuggestion = composer::pickSuggestion,
            onPickEmote = composer::pickEmote,
            onSend = composer::send,
            onSendMix = { mix ->
                composer.clearDraft()
                kitchen.send(mix) { viewModel.notify(R.string.composer_send_failed) }
            },
            onCancelMode = composer::cancelMode,
            onAttach = { attaching = !attaching },
            onRemoveAttachment = composer::removeAttachment,
            onEditAttachment = { editingImage = it },
            onRecord = launchers.record,
            onCancelRecording = composer::cancelRecording,
            onSendRecording = composer::sendRecording,
            onDictateRecording = {
                composer.stopRecording()?.let { voice ->
                    val before = composer.state.value.draft
                    dictation.dictate(voice, { composer.dictated(before, it) }, composer::dictationFailed)
                }
            },
            onSchedule = { scheduling = true },
            onSendScheduledNow = viewModel::sendScheduledNow,
            onCancelScheduled = viewModel::cancelScheduled
        )
    }

    val ready = state as? RoomUiState.Ready
    val prefs = settings?.timelinePrefs() ?: TimelinePrefs()
    val chatTheme by hiltViewModel<ChatThemeViewModel>().theme.collectAsStateWithLifecycle()
    val tint = chatTint(rememberRoomTint(header?.avatar, header?.name ?: ready?.title.orEmpty()), chatTheme)
    CompositionLocalProvider(
        LocalRoomTint provides tint,
        LocalChatTheme provides chatTheme,
        LocalComposerAnchor provides remember { ComposerAnchor() }
    ) {
        GlassScaffold(
            modifier = Modifier.screenGlow(tint),
            containerColor = Color.Transparent,
            topBar = {
                RoomTopBar(
                    header, ready?.title, onBack,
                    onOpenDetails = { onOpenDetails(viewModel.roomId) },
                    onSummarize = if (settings?.aiSummaries == true) summary::start else null,
                    onSearch = { searching = true },
                    thread = thread,
                    typing = ready?.typing?.takeIf { it.isNotEmpty() }?.let { typingText(it, !ready.isDirect) }
                )
            },
            bottomBar = {
                if (ready != null) {
                    ComposerBar(
                        draft = composerState.draft,
                        mode = composerState.mode,
                        settings = settings,
                        room = header,
                        thread = thread,
                        roomOf = { id -> viewModel.originOf(id).first },
                        onChooseNetwork = viewModel::chooseNetwork,
                        onDraftChange = composerActions.onDraftChange
                    ) { parts ->
                        Composer(
                            composerState,
                            composerActions,
                            enterToSend = settings?.enterToSend == true,
                            scheduled = scheduled,
                            canDictate = canDictate,
                            dictating = dictating,
                            parts = parts,
                            attaching = attaching
                        ) {
                            // Each choice leaves the tray for a picker, the scheduler or the stickers.
                            fun pick(open: () -> Unit): () -> Unit = {
                                attaching = false
                                open()
                            }
                            AttachTray(
                                visible = attaching,
                                choices = attachChoices(
                                    photo = pick(launchers.photo),
                                    video = pick(launchers.video),
                                    gallery = pick(launchers.gallery),
                                    // Emoji Kitchen is the only sticker source, so it shows only once on.
                                    sticker = pick { stickering = true }.takeIf { settings?.emojiKitchen == true },
                                    file = pick(launchers.file),
                                    later = pick { scheduling = true }
                                ),
                                onDismiss = { attaching = false }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) }
            ) { current ->
                when (current) {
                    RoomUiState.Loading -> TimelinePlaceholder(padding)
                    RoomUiState.Unavailable -> Centered(padding) {
                        Text(
                            text = stringResource(R.string.room_unavailable),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is RoomUiState.Ready -> CompositionLocalProvider(
                        LocalTimelinePrefs provides prefs,
                        LocalTranscripts provides transcripts,
                        LocalLinkPreviews provides linkPreviews,
                        LocalAutoTranslations provides autoTranslations,
                        LocalPersonThread provides thread,
                        LocalLiftedMessage provides selected?.id
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            val checkpoints by summary.marks.collectAsStateWithLifecycle()
                            val marks = remember(checkpoints) { SummaryMarks(checkpoints, summary::show) }
                            TimelineList(
                                current, padding, actions, marks, viewModel::loadOlder, focus, viewModel::onFocused
                            )
                            val offer by unread.offer.collectAsStateWithLifecycle()
                            Column(
                                modifier = Modifier.align(Alignment.TopCenter)
                                    .padding(top = padding.calculateTopPadding() + 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OfflineBanner()
                                BridgeLoginBanner(header?.bridge, onOpenBotChat = onOpenRoom)
                                SummaryCard(summary, viewModel)
                                UnreadJump(
                                    offer,
                                    onJump = {
                                        unread.jump(viewModel::jumpTo) {
                                            viewModel.notify(R.string.timeline_focus_not_found)
                                        }
                                    },
                                    onDismiss = unread::dismiss,
                                    onSummarize = if (settings?.aiSummaries == true) summary::start else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    TopNoticeHost(notice, onDismiss = viewModel::dismissNotice)

    CompositionLocalProvider(LocalRoomTint provides tint) {
        MessageMenu(selected, onDismiss = { selected = null }, viewModel)
    }
    ProfileMenu(profileOf, onDismiss = { profileOf = null }, onOpenRoom, viewModel)
    val reactors by reactorsModel.reactors.collectAsStateWithLifecycle()
    reactors?.let { ReactorsSheet(it, onDismiss = reactorsModel::dismiss) }
    editingImage?.let { id -> AttachmentEditor(id, composerState, viewModel) { editingImage = null } }
    RoomSearchOverlay(
        visible = searching,
        roomIds = thread?.chats?.map { it.id }?.toSet() ?: setOf(viewModel.roomId),
        search = roomSearch,
        onPick = viewModel::jumpTo,
        onClose = { searching = false }
    )
    if (scheduling) {
        ScheduleSheet(
            exact = viewModel.canScheduleExactly(),
            preview = composerState.draft.takeIf { it.isNotBlank() },
            onDismiss = { scheduling = false },
            onPick = { at ->
                scheduling = false
                viewModel.scheduleDraft(at)
            }
        )
    }
    if (stickering) {
        KitchenSheet(
            onDismiss = { stickering = false },
            onPick = { mix ->
                stickering = false
                kitchen.send(mix) { viewModel.notify(R.string.composer_send_failed) }
            },
            onStarFailed = { viewModel.notify(R.string.kitchen_star_failed) },
            kitchen = kitchen
        )
    }
}

@Composable
private fun Centered(padding: PaddingValues, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { content() }
}
