package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.ArchivedKind
import org.phalanx.android.data.model.Bookmark
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.data.model.BridgeHealth
import org.phalanx.android.data.model.BridgeNetwork
import org.phalanx.android.data.model.BridgeStatus
import org.phalanx.android.data.model.DeletedMessage
import org.phalanx.android.data.model.Device
import org.phalanx.android.data.model.LinkReason
import org.phalanx.android.data.model.LinkSuggestion
import org.phalanx.android.data.model.Person
import org.phalanx.android.data.model.Reminder
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.bookmarks.BookmarksLayout
import org.phalanx.android.ui.screens.bridges.BridgesLayout
import org.phalanx.android.ui.screens.deleted.DeletedMessagesLayout
import org.phalanx.android.ui.screens.devices.DevicesLayout
import org.phalanx.android.ui.screens.devices.DevicesUiState
import org.phalanx.android.ui.screens.people.PeopleLayout
import org.phalanx.android.ui.screens.people.PeopleState
import org.phalanx.android.ui.screens.reminders.RemindersLayout
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The list screens reached from settings and the room list's menu. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class ListScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val now = System.currentTimeMillis()
    private val rooms = SampleRooms.rooms
    private val chats = rooms.associateBy { it.id }

    @Test
    fun reminders() = compose.shoot("14_rappels") {
        val reminders = listOf(
            Reminder("r1", "!lyon", "\$m8", "Weekend à Lyon", "Inès", "Je prends les billets", now + 40 * MINUTE),
            Reminder("r2", "!maman", "\$x1", "Maman", "Maman", "Appelle mamie pour dimanche", now + 300 * MINUTE),
            Reminder("r3", "!agence", "\$x2", "Agence Dupont", "Agence", "Signer le bail", now + 1_500 * MINUTE)
        )
        RemindersLayout(reminders, chats, remember { NoticeHostState() }, {}, { _, _ -> }) {}
    }

    @Test
    fun bookmarks() = compose.shoot("15_signets") {
        val bookmarks = listOf(
            Bookmark("!lyon", "\$m5", "Weekend à Lyon", "Tom", "Le Vieux Lyon le matin, puis Fourvière", now),
            Bookmark("!lea", "\$x3", "Léa Dubois", "Léa", "Code de l'immeuble : 4821B", now - 2 * DAY),
            Bookmark("!grimpe", "\$x4", "Grimpe du jeudi", "Inès", "Salle Climb Up, jeudi 19 h", now - 9 * DAY)
        )
        BookmarksLayout(bookmarks, chats, failed = false, onBack = {}, onOpenMessage = { _, _ -> }, onRemove = {})
    }

    @Test
    fun devices() = compose.shoot("16_appareils") {
        val devices = listOf(
            Device("PIXEL", "Phalanx sur Pixel 7", null, now, isCurrent = true),
            Device("LAPTOP", "Element Desktop", null, now - 3 * DAY, isCurrent = false),
            Device("TABLET", "Phalanx sur tablette", null, now - 20 * DAY, isCurrent = false)
        )
        DevicesLayout(DevicesUiState(devices), onBack = {}, onRemove = {}, onRetry = {})
    }

    @Test
    fun bridges() = compose.shoot("17_ponts") {
        val statuses = listOf(
            BridgeStatus.Available(BridgeNetwork.WhatsApp, "@whatsappbot:exemple.org", "!wa"),
            BridgeStatus.Available(BridgeNetwork.Signal, "@signalbot:exemple.org", "!sig"),
            BridgeStatus.Available(BridgeNetwork.Telegram, "@telegrambot:exemple.org", null),
            BridgeStatus.Available(BridgeNetwork.Discord, "@discordbot:exemple.org", null),
            BridgeStatus.Unavailable(BridgeNetwork.Instagram),
            BridgeStatus.Unavailable(BridgeNetwork.Messenger)
        )
        val health =
            mapOf(BridgeNetwork.WhatsApp to BridgeHealth.Connected, BridgeNetwork.Signal to BridgeHealth.LoggedOut)
        BridgesLayout(statuses, null, false, health, onBack = {}, onOpenRoom = {}, onConnect = {})
    }

    @Test
    fun people() = compose.shoot("18_personnes") {
        val lea = rooms.first { it.id == "!lea" }
        val tom = rooms.first { it.id == "!tom" }
        val state = PeopleState(
            suggestions = listOf(
                LinkSuggestion(lea, lea.copy(id = "!lea-wa", bridge = Bridge.WhatsApp), LinkReason.SamePhone)
            ),
            people = listOf(Person("Tom Rivière", listOf(tom, tom.copy(id = "!tom-sig", bridge = Bridge.Signal))))
        )
        PeopleLayout(state, remember { NoticeHostState() }, {}, {}, {}, {}, {})
    }

    @Test
    fun deleted() = compose.shoot("19_supprimes") {
        val deleted = listOf(
            gone("\$d1", "Weekend à Lyon", "Tom", ArchivedKind.Text, "Finalement je viens pas", 50),
            gone("\$d2", "Club de lecture", "Nora", ArchivedKind.Image, "", 1_440)
        )
        DeletedMessagesLayout(deleted, onBack = {}, onClear = {})
    }

    /** What each of these screens says before it holds anything. */
    @Test
    fun remindersEmpty() = compose.shoot("14_rappels_vide") {
        RemindersLayout(emptyList(), chats, remember { NoticeHostState() }, {}, { _, _ -> }) {}
    }

    @Test
    fun bookmarksEmpty() = compose.shoot("15_signets_vide") {
        BookmarksLayout(emptyList(), chats, failed = false, onBack = {}, onOpenMessage = { _, _ -> }, onRemove = {})
    }

    @Test
    fun peopleEmpty() = compose.shoot("18_personnes_vide") {
        PeopleLayout(PeopleState(emptyList(), emptyList()), remember { NoticeHostState() }, {}, {}, {}, {}, {})
    }

    @Test
    fun deletedEmpty() = compose.shoot("19_supprimes_vide") {
        DeletedMessagesLayout(emptyList(), onBack = {}, onClear = {})
    }

    private fun gone(id: String, room: String, sender: String, kind: ArchivedKind, text: String, minutesAgo: Long) =
        DeletedMessage(id, room, sender, kind, text, false, now - minutesAgo * MINUTE, now - (minutesAgo - 2) * MINUTE)

    private companion object {
        const val MINUTE = 60_000L
        const val DAY = 86_400_000L
    }
}
