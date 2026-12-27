package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.glassSource
import org.phalanx.android.ui.components.rememberPageGlass
import org.phalanx.android.ui.screens.room.AttachTray
import org.phalanx.android.ui.screens.room.ChatColours
import org.phalanx.android.ui.screens.room.ChatTheme
import org.phalanx.android.ui.screens.room.ComposerActions
import org.phalanx.android.ui.screens.room.ComposerAnchor
import org.phalanx.android.ui.screens.room.ComposerPanel
import org.phalanx.android.ui.screens.room.ComposerState
import org.phalanx.android.ui.screens.room.InputRow
import org.phalanx.android.ui.screens.room.LocalComposerAnchor
import org.phalanx.android.ui.screens.room.MessageActions
import org.phalanx.android.ui.screens.room.RoomTopBar
import org.phalanx.android.ui.screens.room.RoomUiState
import org.phalanx.android.ui.screens.room.SummaryMarks
import org.phalanx.android.ui.screens.room.TimelineList
import org.phalanx.android.ui.screens.room.UnreadJump
import org.phalanx.android.ui.screens.room.attachChoices
import org.phalanx.android.ui.theme.Hue
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class RoomScreenshots {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun conversation() = compose.shoot("05_conversation") { Conversation() }

    @Test
    fun conversationLight() = compose.shoot("05_conversation_clair", dark = false) { Conversation() }

    /** A draft in the field, so the send button shows in place of the microphone. */
    @Test
    fun conversationTyping() = compose.shoot("06_conversation_saisie") {
        Conversation(ComposerState().withDraft(SampleChat.DRAFT))
    }

    /** The user's message is the newest one, and has been read. */
    @Test
    fun conversationRead() = compose.shoot("07_conversation_lu") {
        Conversation(entries = listOf(SampleChat.read) + SampleChat.entries)
    }

    /** A photo that hasn't arrived yet: the bubble already has its size. */
    @Test
    fun conversationPhoto() = compose.shoot("07_conversation_photo") {
        Conversation(entries = listOf(SampleChat.photo) + SampleChat.entries)
    }

    /** A look picked for the chat. */
    @Test
    fun conversationTheme() = compose.shoot("36_conversation_theme") { Conversation(theme = ChatTheme.Ocean) }

    /** The "+" open: the composer rises into the attachment tray. */
    @Test
    fun conversationAttach() = compose.shoot("36_conversation_piece_jointe") { Conversation(attaching = true) }
}

/** The conversation as RoomScreen lays it out, from its own bar, timeline and composer field. */
@Composable
internal fun Conversation(
    composer: ComposerState = ComposerState(),
    entries: List<TimelineEntry> = SampleChat.entries,
    attaching: Boolean = false,
    /** Unread messages the pill at the top offers to jump back to. */
    unread: Int? = null,
    room: RoomSummary = SampleChat.room,
    theme: ChatTheme? = null,
    /** A menu or a sheet over the chat, in the chat's own colours as RoomScreen opens them. */
    over: @Composable () -> Unit = {}
) {
    val state = RoomUiState.Ready(room.name, isDirect = false, entries = entries, canLoadOlder = false)
    ChatColours(Hue.of(room.name).seed, theme) {
        CompositionLocalProvider(LocalComposerAnchor provides remember { ComposerAnchor() }) {
            GlassScaffold(
                topBar = {
                    RoomTopBar(room, null, onBack = {}, onOpenDetails = {}, onSummarize = {}, onSearch = {})
                },
                bottomBar = {
                    // Composer's own panel, without its sticker suggestions (they need a view model).
                    ComposerPanel(attaching) {
                        Column {
                            if (attaching) AttachTray(true, attachChoices({}, {}, {}, {}, {}, {})) {}
                            InputRow(composer, composerActions, enterToSend = false, attaching = attaching)
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize()) {
                    // As RoomScreen: the timeline alone is what the unread pill frosts.
                    val listGlass = rememberPageGlass()
                    Box(Modifier.fillMaxSize().glassSource(listGlass)) {
                        TimelineList(state, padding, messageActions, SummaryMarks(emptyList()) {}, {}, null) {}
                    }
                    UnreadJump(
                        unread,
                        onJump = {},
                        onDismiss = {},
                        glass = listGlass,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = padding.calculateTopPadding() + 8.dp)
                    )
                }
            }
        }
        over()
    }
}

internal val messageActions = MessageActions(
    onOpenMedia = {},
    onOpenFile = { _, _, _ -> },
    resolveFile = { _, _, _ -> null },
    onToggleReaction = { _, _ -> },
    onVote = { _, _ -> },
    onShowReactors = { _, _ -> },
    onReply = {},
    onRetry = {},
    onLongPress = {},
    onOpenProfile = {},
    onJumpTo = {}
)

private val composerActions = ComposerActions(
    onDraftChange = {},
    onPickSuggestion = {},
    onPickEmote = {},
    onSend = {},
    onSendMix = {},
    onCancelMode = {},
    onAttach = {},
    onRemoveAttachment = {},
    onEditAttachment = {},
    onRecord = {},
    onCancelRecording = {},
    onSendRecording = {},
    onDictateRecording = {},
    onSchedule = {},
    onSendScheduledNow = {},
    onCancelScheduled = {}
)
