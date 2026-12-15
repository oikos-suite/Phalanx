package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.data.model.ArchivedKind
import org.phalanx.android.data.model.DeletedMessage
import org.phalanx.android.data.model.Device
import org.phalanx.android.data.model.LockTimeout
import org.phalanx.android.data.model.ReactionSummary
import org.phalanx.android.ui.components.NoticeHost
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.account.SignOutSheet
import org.phalanx.android.ui.screens.deleted.DeletedMessagesLayout
import org.phalanx.android.ui.screens.devices.DevicesUiState
import org.phalanx.android.ui.screens.devices.RemoveDialog
import org.phalanx.android.ui.screens.room.Reactors
import org.phalanx.android.ui.screens.room.ReactorsSheet
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.screens.settings.DuressRemoveSheet
import org.phalanx.android.ui.screens.settings.FeatureCard
import org.phalanx.android.ui.screens.settings.FeatureShapes
import org.phalanx.android.ui.screens.settings.FeatureStatus
import org.phalanx.android.ui.screens.settings.LockDelay
import org.phalanx.android.ui.theme.Symbols
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What the oikos design rules touch beyond the main screens: chrome over scrolled content, sheets,
 * confirmations, notices and choice controls. Windows (dialogs, sheets) are captured from the screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class OikosScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val all = RoomListUiState.Loaded(SampleRooms.rooms, sources = SampleRooms.sources)

    /** Twice the chats, older copies below, so the list is long enough to run under the bar. */
    private val long = all.copy(
        rooms = SampleRooms.rooms + SampleRooms.rooms.map {
            it.copy(id = it.id + "-2", lastActivityMillis = it.lastActivityMillis?.minus(WEEK), unreadCount = 0)
        }
    )

    private fun start(dark: Boolean = true, content: @Composable () -> Unit) {
        Locale.setDefault(Locale.FRANCE)
        compose.setContent { Themed(dark, content) }
    }

    /** The list scrolled up: the bar has collapsed and chats run under it. */
    @Test
    fun homeScrolled() {
        start { Home(long) }
        // From the middle of the screen, so the list scrolls, not the network row above it.
        compose.onRoot().performTouchInput { swipeUp() }
        compose.onRoot().captureRoboImage("$OUTPUT/35_accueil_defile.png")
    }

    @Test
    fun homeScrolledLight() {
        start(dark = false) { Home(long) }
        compose.onRoot().performTouchInput { swipeUp() }
        compose.onRoot().captureRoboImage("$OUTPUT/35_accueil_defile_clair.png")
    }

    @Test
    fun lockDelay() = compose.shoot("26_delai_verrouillage") {
        Column(Modifier.padding(16.dp)) { LockDelay(LockTimeout.FiveMinutes) {} }
    }

    @Test
    fun removeDevice() {
        val device = Device("LAPTOP", "Element Desktop", null, 0L, isCurrent = false)
        start { RemoveDialog(device, DevicesUiState(removing = device), {}, {}, {}) }
        settle()
        captureScreenRoboImage("$OUTPUT/27_appareil_deconnecter.png")
    }

    @Test
    fun clearDeleted() {
        val now = System.currentTimeMillis()
        val deleted = listOf(
            DeletedMessage("\$d1", "Weekend à Lyon", "Tom", ArchivedKind.Text, "Je viens pas", false, now, now)
        )
        start { DeletedMessagesLayout(deleted, onBack = {}, onClear = {}) }
        compose.onNodeWithText("Tout effacer").performClick()
        settle()
        captureScreenRoboImage("$OUTPUT/28_supprimes_effacer.png")
    }

    @Test
    fun signOutSheet() {
        start { SignOutSheet(signingOut = false, onConfirm = {}, onDismiss = {}) }
        settle()
        captureScreenRoboImage("$OUTPUT/37_feuille_deconnexion.png")
    }

    @Test
    fun reactors() {
        val reactions = listOf(
            ReactionSummary("👍", 3, byMe = true, senderIds = listOf("@lea:ex.org", "@sam:ex.org", "@k:ex.org")),
            ReactionSummary("❤️", 2, byMe = false, senderIds = listOf("@lea:exemple.org", "@noe:exemple.org"))
        )
        start { ReactorsSheet(Reactors(reactions, "👍", members = null)) {} }
        settle()
        captureScreenRoboImage("$OUTPUT/38_reactions.png")
    }

    /** A failure reported over the home screen. */
    @Test
    fun failureNotice() = notice("29_bandeau_erreur") { showReport("L'action n'a pas pu aboutir.", failure = true) }

    /** Something done that can be taken back. */
    @Test
    fun undoNotice() = notice("29_bandeau_annuler") { showUndo("Rappel annulé", "Annuler") {} }

    /** The pill back to the first unread message, floating over the timeline. */
    @Test
    fun unreadJump() = compose.shoot("39_conversation_non_lus") { Conversation(unread = 12) }

    /** An AI feature card with its switch on, as on the AI settings page. */
    @Test
    fun featureCard() = compose.shoot("40_carte_ia") {
        Box(Modifier.padding(16.dp)) {
            FeatureCard(
                icon = Symbols.Summarize,
                shape = FeatureShapes.Summaries,
                title = stringResource(R.string.feature_summaries),
                description = stringResource(R.string.feature_summaries_description),
                status = FeatureStatus("Gemma 3 1B", ready = true),
                checked = true
            ) {}
        }
    }

    /** Removing the duress code, confirmed in a danger sheet instead of a button in a dialog. */
    @Test
    fun duressRemove() {
        start { DuressRemoveSheet(onConfirm = {}, onDismiss = {}) }
        settle()
        captureScreenRoboImage("$OUTPUT/41_contrainte_supprimer.png")
    }

    private fun notice(name: String, show: suspend NoticeHostState.() -> Unit) {
        compose.mainClock.autoAdvance = false
        start {
            val host = remember { NoticeHostState() }
            LaunchedEffect(Unit) { host.show() }
            Box {
                Home(all)
                NoticeHost(host)
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MILLIS)
        compose.onRoot().captureRoboImage("$OUTPUT/$name.png")
    }

    /** Lets a window's entrance animation finish. */
    private fun settle() {
        compose.mainClock.advanceTimeBy(SETTLE_MILLIS)
        if (compose.mainClock.autoAdvance) compose.waitForIdle()
    }
}

private const val SETTLE_MILLIS = 1_500L
private const val WEEK = 7 * 24 * 60 * 60_000L
