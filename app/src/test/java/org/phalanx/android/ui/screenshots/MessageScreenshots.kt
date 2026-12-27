package org.phalanx.android.ui.screenshots

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.data.model.LinkPreview
import org.phalanx.android.data.model.LinkPreviewSource
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.PollAnswer
import org.phalanx.android.data.model.ScheduledMessage
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.data.repository.LinkPreviewRepository
import org.phalanx.android.ui.screens.room.ConnectionViewModel
import org.phalanx.android.ui.screens.room.LinkPreviewState
import org.phalanx.android.ui.screens.room.LinkPreviewViewModel
import org.phalanx.android.ui.screens.room.LocalLinkPreviews
import org.phalanx.android.ui.screens.room.OfflineBanner
import org.phalanx.android.ui.screens.room.RecordingRow
import org.phalanx.android.ui.screens.room.ScheduledStrip
import org.phalanx.android.ui.screens.room.VoiceSpeedViewModel
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What a conversation shows besides text: polls, voice messages, files, links, and the strips over its field. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class MessageScreenshots {
    @get:Rule(order = 0)
    val phone = NoHiltPhone()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<NoHiltActivity>()

    private val context by lazy { RuntimeEnvironment.getApplication() }
    private val settings by lazy { SettingsStore(context) }

    @Before
    fun pictures() = SampleMedia.drawPictures(context)

    @Test
    fun poll() = compose.shoot("57_sondage") {
        Conversation(entries = said("Tom", poll(ended = false)) + said("K", poll(ended = true)) + SampleChat.entries)
    }

    @Test
    fun voiceAndFiles() {
        val speed = VoiceSpeedViewModel(settings)
        compose.shoot("57_vocal_fichier") {
            WithModels(speed) {
                Conversation(
                    entries = said("K", voice) + said("Inès", voice) + said("Tom", SampleMedia.billets) +
                        said("Inès", MessageBody.Location("geo:45.7597,4.8422", "Place Bellecour")) +
                        SampleChat.entries
                )
            }
        }
    }

    @Test
    fun link() {
        runBlocking { settings.setLinkPreviews(LinkPreviewSource.Phone) }
        val page = LinkPreview(
            url = PAGE,
            title = "Le Bouchon des Filles, Lyon 1er",
            description = "Cuisine lyonnaise de saison, menu du marché le midi, réservation conseillée le week-end.",
            siteName = "lebouchondesfilles.fr",
            image = pictureBytes()
        )
        val previews = LinkPreviewViewModel(
            object : LinkPreviewRepository {
                override suspend fun preview(url: String, withImage: Boolean) = Result.success(page)
            },
            settings
        )
        compose.shoot("57_lien", ready = { previews.states.value[PAGE] is LinkPreviewState.Ready }) {
            CompositionLocalProvider(LocalLinkPreviews provides previews) {
                Conversation(entries = said("Tom", SampleRooms.text("On va là ? $PAGE")) + SampleChat.entries)
            }
        }
    }

    @Test
    fun recording() = compose.shoot("58_enregistrement") {
        val levels = List(46) { 0.2f + 0.7f * ((it * 37) % 11) / 11f }
        Over(Alignment.BottomCenter) { RecordingRow(levels, onCancel = {}, onSend = {}, onDictate = {}) }
    }

    @Test
    fun scheduled() = compose.shoot("58_programmes") {
        val at = System.currentTimeMillis() + 5 * 60 * 60_000L
        Over(Alignment.BottomCenter) {
            ScheduledStrip(
                listOf(
                    ScheduledMessage("1", "!lyon", "Bon anniversaire Inès ! On se voit ce soir ?", at),
                    ScheduledMessage("2", "!lyon", "Pense à prendre les billets", at, failed = true)
                ),
                onSendNow = {},
                onCancel = {}
            )
        }
    }

    @Test
    fun offline() {
        val connection = ConnectionViewModel(holding("getState" to MutableStateFlow(ConnectionState.Offline)))
        compose.shoot("59_hors_ligne") {
            WithModels(connection) { Over(Alignment.TopCenter) { OfflineBanner(Modifier.padding(top = 120.dp)) } }
        }
    }

    /** The conversation, with [content] laid where its screen puts it. */
    @Composable
    private fun Over(at: Alignment, content: @Composable () -> Unit) = Conversation {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.align(at), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
        }
    }

    private val voice = MessageBody.Audio(
        media = MediaRef("voix"),
        filename = "voix.ogg",
        mimeType = "audio/ogg",
        durationMillis = 23_000L,
        waveform = List(60) { 0.15f + 0.8f * ((it * 53) % 17) / 17f },
        isVoice = true
    )

    private fun poll(ended: Boolean) = MessageBody.Poll(
        question = "On mange où samedi ?",
        answers = listOf(
            PollAnswer("a", "Le Bouchon des Filles", 2),
            PollAnswer("b", "Chez Paul", 1),
            PollAnswer("c", "Pique-nique à la Tête d'Or", 0)
        ),
        maxSelections = 1,
        disclosed = true,
        ended = ended,
        myAnswers = setOf("a")
    )

    private fun said(sender: String, body: MessageBody): List<TimelineEntry> {
        val id = "x-$sender-${body.hashCode()}"
        return listOf(
            SampleChat.photo.copy(
                id = id,
                eventId = "\$$id",
                senderId = "@${sender.lowercase()}:exemple.org",
                senderName = sender,
                isOwn = sender == "K",
                isRead = sender == "K",
                body = body
            )
        )
    }

    private fun pictureBytes() = ByteArrayOutputStream()
        .also { SampleMedia.landscape(PAGE).compress(Bitmap.CompressFormat.PNG, 100, it) }
        .toByteArray()

    private companion object {
        const val PAGE = "https://lebouchondesfilles.fr/"
    }
}
