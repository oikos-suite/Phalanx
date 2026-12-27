package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.emoji.EmojiCatalog
import org.phalanx.android.core.format.MessageSplitter
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.ui.screens.room.AssistKind
import org.phalanx.android.ui.screens.room.AssistSheet
import org.phalanx.android.ui.screens.room.AssistState
import org.phalanx.android.ui.screens.room.ComposerMode
import org.phalanx.android.ui.screens.room.EmojiPickerSheet
import org.phalanx.android.ui.screens.room.NetworkPicker
import org.phalanx.android.ui.screens.room.PersonThread
import org.phalanx.android.ui.screens.room.SplitPreview
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The choices around a message being written or read: its network, how it splits, another emoji, a translation. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class ComposerScreenshots {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun network() {
        val chat = SampleRooms.rooms.first { it.id == "!tom" }
        val signal = chat.copy(id = "!tom2", bridge = Bridge.Signal)
        val chats = listOf(chat, signal, chat.copy(id = "!tom3", bridge = null))
        compose.shootWindows("58_choix_reseau") {
            Box(Modifier.fillMaxSize().padding(16.dp), Alignment.BottomStart) {
                NetworkPicker(
                    thread = PersonThread(chats, chat, emptyMap()),
                    mode = ComposerMode.New,
                    roomOf = { it },
                    budgetOf = { room -> 2_000.takeIf { room.bridge == Bridge.Signal } },
                    onChoose = {}
                )
            }
        }
        compose.onNodeWithText("WhatsApp", substring = true).performClick()
        compose.mainClock.advanceTimeBy(SETTLE)
        compose.waitForIdle()
        captureScreenRoboImage("$OUTPUT/58_choix_reseau.png")
    }

    @Test
    fun split() = compose.shoot("58_decoupage") {
        val long = List(4) { "Samedi on commence par le Vieux Lyon, puis on monte à Fourvière. ".repeat(5).trim() }
            .joinToString("\n\n")
        Box(Modifier.fillMaxSize().padding(12.dp), Alignment.BottomCenter) {
            SplitPreview(
                parts = MessageSplitter.splitWithCuts(long, SPLIT_AT),
                network = "Signal",
                budget = SPLIT_AT,
                instead = "Matrix",
                onSendInstead = {},
                onClose = {}
            )
        }
    }

    @Test
    fun anyEmoji() = shootEmoji("52_autre_reaction")

    /** Found by its French name, without the accent. */
    @Test
    fun emojiFound() {
        shootEmoji("52_autre_reaction_recherche")
        compose.onNodeWithText("Chercher un emoji").performTextInput("coeur")
        compose.mainClock.advanceTimeBy(SETTLE)
        captureScreenRoboImage("$OUTPUT/52_autre_reaction_recherche.png")
    }

    private fun shootEmoji(name: String) {
        val groups = runBlocking { EmojiCatalog(RuntimeEnvironment.getApplication()).groups() }
        compose.shootFocused(name) {
            Conversation { EmojiPickerSheet(groups, onPick = {}, onDismiss = {}) }
        }
    }

    @Test
    fun translation() = compose.shootWindows("52_traduction") {
        Conversation {
            AssistSheet(
                AssistState.Shown(
                    AssistKind.Translate,
                    "Le Vieux Lyon le matin, puis Fourvière. On peut prendre le funiculaire.",
                    done = true,
                    partial = false
                )
            ) {}
        }
    }
}
private const val SPLIT_AT = 700

private const val SETTLE = 1_500L
