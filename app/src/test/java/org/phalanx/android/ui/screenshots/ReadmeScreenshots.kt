package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.core.ai.CatchUp
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.LiftOverlay
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.catchup.CardState
import org.phalanx.android.ui.screens.catchup.CatchUpCard
import org.phalanx.android.ui.screens.catchup.CatchUpLayout
import org.phalanx.android.ui.screens.lock.CodeCheck
import org.phalanx.android.ui.screens.lock.LockLayout
import org.phalanx.android.ui.screens.room.MessageActionsContent
import org.phalanx.android.ui.screens.room.MessageLiftStage
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.screens.settings.SettingsLayout
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The six screens of the README's promo images, in English like the README, on made-up chats
 * (ReadmeSamples). tools/promo/render.py frames them: copy readme_*.png to docs/assets/shots.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = README_PHONE)
class ReadmeScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val profile = AccountProfile("@camille:example.org", "Camille Martin", null)

    @Test
    fun chats() = shoot("readme_chats") {
        Home(RoomListUiState.Loaded(ReadmeSamples.rooms, sources = ReadmeSamples.sources), account = "Camille")
    }

    @Test
    fun chat() = shoot("readme_chat") { Conversation(room = ReadmeSamples.lyon, entries = ReadmeSamples.chat) }

    /** A long press on one of the user's messages: reactions over it, its actions under it. */
    @Test
    fun messageMenu() = shoot("readme_message_menu") {
        Conversation(room = ReadmeSamples.lyon, entries = ReadmeSamples.chat)
        MessageMenu(ReadmeSamples.plan)
    }

    @Test
    fun lock() = shoot("readme_lock") {
        LockLayout(offersCode = true, check = CodeCheck.Idle, onUnlock = {}, onSubmit = {}, onEdited = {})
    }

    @Test
    fun settings() = shoot("readme_settings") {
        SettingsLayout(profile, null, onBack = {}, onOpenAccount = {}, onOpenBridges = {}, onOpenCategory = {})
    }

    /** The catch-up of unread chats, written on the phone. */
    @Test
    fun catchUp() = shoot("readme_catch_up") {
        val rooms = ReadmeSamples.rooms
        val cards = listOf(
            CatchUpCard(
                rooms[1],
                CardState.Done(
                    CatchUp(
                        points = listOf("The weekend of the 20th is confirmed", "Inès is getting the train tickets"),
                        waiting = "Tom is waiting for your answer about Saturday's bouchon",
                        promised = null
                    ),
                    "\$m9"
                )
            ),
            CatchUpCard(
                rooms[2],
                CardState.Done(
                    CatchUp(listOf("Session Thursday 7 pm at the usual gym"), null, "Bring the quickdraws"),
                    "\$g1"
                )
            ),
            CatchUpCard(rooms[0], CardState.Reading)
        )
        CatchUpLayout(
            cards = cards,
            inCloud = false,
            snackbar = remember { NoticeHostState() },
            onBack = {},
            onOpenRoom = {},
            onRemind = { _, _, _, _ -> },
            onCancelReminder = {},
            onDone = {},
            onMarkRead = { _, _ -> },
            onMore = {}
        )
    }

    /** Renders [content] in English and captures every window, so a lifted menu is in the image too. */
    private fun shoot(name: String, content: @Composable () -> Unit) {
        Locale.setDefault(Locale.US)
        compose.setContent { Themed(dark = true, content) }
        compose.mainClock.advanceTimeBy(SETTLE_MILLIS)
        compose.waitForIdle()
        captureScreenRoboImage("$OUTPUT/$name.png")
    }
}

/** The message's long-press menu as RoomScreen opens it, without the view models behind its choices. */
@Composable
private fun MessageMenu(message: TimelineEntry.Message) {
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
                        onEdit = {},
                        onShowVersions = null,
                        onForward = {},
                        onRemind = {},
                        pinned = false,
                        onTogglePin = {},
                        bookmarked = false,
                        onToggleBookmark = {},
                        onDelete = {},
                        onBlock = {}
                    )
                }
            )
        }
    )
}

/** A Pixel 7 in English. */
private const val README_PHONE = "en-rUS-" + RobolectricDeviceQualifiers.Pixel7
private const val SETTLE_MILLIS = 1_500L
