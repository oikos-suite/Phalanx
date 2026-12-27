package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.data.model.Member
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.data.model.UserTrust
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.LiftOverlay
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.screens.room.MessageActionsContent
import org.phalanx.android.ui.screens.room.MessageLiftStage
import org.phalanx.android.ui.screens.room.QuickProfile
import org.phalanx.android.ui.screens.room.ScheduleSheet
import org.phalanx.android.ui.screens.roomlist.AccountPlaces
import org.phalanx.android.ui.screens.roomlist.AccountSheet
import org.phalanx.android.ui.screens.roomlist.GhostModeViewModel
import org.phalanx.android.ui.screens.roomlist.PeekCard
import org.phalanx.android.ui.screens.roomlist.RoomActions
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The menus that open over a screen: the account sheet, the filters, the long presses and the sheets. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class MenuScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val home = RoomListUiState.Loaded(SampleRooms.rooms, sources = SampleRooms.sources)

    /** The user's own face tapped: everything around the chats. */
    @Test
    fun account() = compose.shootWindows("04_menu_compte") { Account() }

    @Test
    fun accountLight() = compose.shootWindows("04_menu_compte_clair", dark = false) { Account() }

    @Composable
    private fun Account() {
        val context = LocalContext.current
        Home(home)
        AccountSheet(
            account = AccountProfile("@k:exemple.org", "K", null),
            avatar = null,
            reminders = 3,
            archived = 12,
            onDismiss = {},
            places = AccountPlaces({}, {}, {}, {}, {}, {}, {}),
            ghost = remember { GhostModeViewModel(SettingsStore(context)) }
        )
    }

    /** The filter button tapped. */
    @Test
    fun filters() {
        Locale.setDefault(Locale.FRANCE)
        compose.setContent { Themed { Home(home.copy(archivedCount = 12)) } }
        compose.onNodeWithContentDescription("Filtrer").performClick()
        compose.waitForIdle()
        captureScreenRoboImage("$OUTPUT/04_menu_filtres.png")
    }

    /** A long press on a chat: its last messages, and what can be done with it. */
    @Test
    fun chatMenu() = compose.shootWindows("10_menu_discussion") {
        Home(home)
        LiftOverlay(
            item = SampleRooms.rooms[2],
            onDismiss = {},
            closeLabel = stringResource(R.string.menu_close),
            stage = { PeekCard(it, SampleRooms.peek) },
            sheet = { RoomActions(it, {}, {}, {}, {}, {}, {}) }
        )
    }

    /** A long press on someone else's message. */
    @Test
    fun messageMenu() = compose.shootWindows("11_menu_message") {
        Conversation {
            MessageMenu(SampleChat.entries.filterIsInstance<TimelineEntry.Message>().first { it.id == "m5" })
        }
    }

    /** A long press on the user's own message. */
    @Test
    fun ownMessageMenu() = compose.shootWindows("11_menu_message_envoye") {
        Conversation {
            MessageMenu(SampleChat.entries.filterIsInstance<TimelineEntry.Message>().first { it.id == "m7" })
        }
    }

    @Test
    fun schedule() = compose.shootWindows("12_menu_programmer") {
        Conversation {
            ScheduleSheet(exact = true, onDismiss = {}, onPick = {}, preview = SampleChat.DRAFT)
        }
    }

    @Test
    fun profile() = compose.shootWindows("13_menu_profil") {
        Conversation {
            ModalSheet(onDismissRequest = {}) {
                QuickProfile(
                    member = Member("@tom:exemple.org", "Tom Rivière", null),
                    trust = UserTrust.Verified,
                    alsoOn = listOf(SampleRooms.rooms[4]),
                    muted = false,
                    onViewAvatar = {},
                    onOpenChat = {},
                    onMessage = {},
                    onMention = {},
                    onToggleMute = {},
                    onBlock = {}
                )
            }
        }
    }
}

/** The message's long-press menu as RoomScreen opens it, without the view models behind its choices. */
@Composable
internal fun MessageMenu(message: TimelineEntry.Message) {
    LiftOverlay(
        item = message,
        onDismiss = {},
        closeLabel = stringResource(R.string.menu_close),
        stage = { lifted ->
            MessageLiftStage(
                message = lifted,
                pinned = false,
                bookmarked = false,
                found = emptyList(),
                onReact = {},
                onMoreReactions = {},
                onReactWithMix = null,
                onEntityAction = {},
                menu = {
                    MessageActionsContent(
                        message = lifted,
                        onReact = {},
                        emotes = emptyList(),
                        onReply = {},
                        onCopy = {},
                        onTranslate = {},
                        onSummarize = null,
                        onCopyLink = {},
                        onShareLink = {},
                        onEdit = {}.takeIf { lifted.canEdit },
                        onShowVersions = null,
                        onForward = {},
                        onRemind = {},
                        pinned = false,
                        onTogglePin = {},
                        bookmarked = false,
                        onToggleBookmark = {},
                        onDelete = {}
                    )
                }
            )
        }
    )
}
