package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.ai.CatchUp
import org.phalanx.android.data.model.NotifyMode
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.catchup.CardState
import org.phalanx.android.ui.screens.catchup.CatchUpCard
import org.phalanx.android.ui.screens.catchup.CatchUpLayout
import org.phalanx.android.ui.screens.details.DetailsHeader
import org.phalanx.android.ui.screens.details.DetailsNotifySection
import org.phalanx.android.ui.screens.room.ChatColours
import org.phalanx.android.ui.theme.Hue
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The catch-up of unread chats and a conversation's details. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class CatchUpScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val rooms = SampleRooms.rooms

    @Test
    fun catchUp() = compose.shoot("08_rattrapage") {
        val cards = listOf(
            CatchUpCard(
                rooms[1],
                CardState.Done(
                    CatchUp(
                        points = listOf("Le weekend du 20 est confirmé", "Inès prend les billets de train"),
                        waiting = "Tom attend votre avis sur le bouchon de samedi",
                        promised = null
                    ),
                    "\$m9"
                )
            ),
            CatchUpCard(
                rooms[2],
                CardState.Done(
                    CatchUp(listOf("Séance jeudi 19 h à la salle habituelle"), null, "Apporter les dégaines"),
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

    @Test
    fun details() = compose.shoot("09_details") { Details(rooms[1].copy(memberCount = 4)) }

    @Test
    fun detailsPerson() = compose.shoot("09_details_personne", dark = false) { Details(rooms[0]) }
}

/** The details' face and first section, on the ground and in the colours their screen gives them. */
@Composable
internal fun Details(room: RoomSummary) {
    ChatColours(Hue.of(room.name).seed, theme = null) {
        GlassScaffold { padding ->
            Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
                DetailsHeader(room, null, {}, {})
                DetailsNotifySection(NotifyMode.All) {}
            }
        }
    }
}
