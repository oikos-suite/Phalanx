package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.repository.MessageHit
import org.phalanx.android.data.repository.MessageSearch
import org.phalanx.android.data.repository.SearchRepository
import org.phalanx.android.ui.screens.room.ChatPickerSheet
import org.phalanx.android.ui.screens.room.RoomSearchOverlay
import org.phalanx.android.ui.screens.room.RoomSearchViewModel
import org.phalanx.android.ui.screens.search.SearchOverlay
import org.phalanx.android.ui.screens.search.SearchViewModel
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Everything that finds a conversation or a message by typing: both searches, and the sheets that pick a chat. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class SearchScreenshots {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun pictures() = SampleMedia.drawPictures(RuntimeEnvironment.getApplication())

    @Test
    fun search() = compose.shootFocused("50_recherche") { Search(everywhere("")) }

    @Test
    fun searchResults() =
        compose.shootFocused("50_recherche_resultats", photos = true) { Search(everywhere("lyon")) }

    @Test
    fun searchNothing() = compose.shootFocused("50_recherche_rien") { Search(everywhere("zanzibar", emptyList())) }

    @Test
    fun roomSearch() = compose.shootFocused("51_recherche_discussion") { InRoom("") }

    @Test
    fun roomSearchResults() = compose.shootFocused("51_recherche_discussion_resultats") { InRoom("lyon") }

    @Test
    fun forward() = compose.shootWindows("52_transferer") {
        Conversation {
            ChatPickerSheet(R.string.forward_title, SampleRooms.rooms, onPick = {}, onDismiss = {})
        }
    }

    @Test
    fun linkChat() = compose.shootWindows("52_relier_discussion") {
        ChatPickerSheet(
            R.string.details_link_chat_title,
            SampleRooms.rooms.filter { it.isDirect },
            onPick = {},
            onDismiss = {}
        )
    }

    @Composable
    private fun Search(viewModel: SearchViewModel) =
        SearchOverlay(onClose = {}, onOpenRoom = {}, onOpenMessage = { _, _ -> }, viewModel = viewModel)

    @Composable
    private fun InRoom(query: String) {
        val search = remember { RoomSearchViewModel(Index(hits)).apply { onQueryChange(query) } }
        RoomSearchOverlay(visible = true, roomIds = setOf("!lyon"), search = search, onPick = {}, onClose = {})
    }

    private fun everywhere(query: String, found: List<MessageHit> = hits) = SearchViewModel(
        roomList = holding("getRooms" to MutableStateFlow<List<RoomSummary>?>(SampleRooms.rooms)),
        searches = Index(found),
        mediaFiles = holding()
    ).apply { onQueryChange(query) }

    /** An index that has already found [found], whatever is asked. */
    private class Index(private val found: List<MessageHit>) : SearchRepository {
        override suspend fun open(): MessageSearch = object : MessageSearch {
            override val hits: StateFlow<List<MessageHit>> = MutableStateFlow(found)
            override val loading = MutableStateFlow(false)
            override val endReached = MutableStateFlow(true)

            override suspend fun setQuery(query: String) = Result.success(Unit)

            override suspend fun loadMore() = Result.success(Unit)

            override fun close() = Unit
        }
    }

    private val hits = listOf(
        hit("s1", "!lyon", "Tom", SampleRooms.text("Le Vieux Lyon le matin, puis Fourvière"), 31),
        hit("s2", "!lyon", "Inès", SampleRooms.text("Le train arrive à Lyon Part-Dieu à 18 h 52"), 2_900),
        hit("s3", "!tom", "Tom Rivière", SampleRooms.text("Tu connais un bon bouchon à Lyon ?"), 21_000),
        hit("s4", "!lyon", "Inès", SampleMedia.photo(1), 90),
        hit("s5", "!lyon", "Inès", SampleMedia.photo(2), 95),
        hit("s6", "!lyon", "Tom", SampleMedia.photo(3), 99),
        hit("s7", "!lyon", "Inès", SampleMedia.billets, 1_600)
    )

    private fun hit(id: String, room: String, sender: String, body: MessageBody, minutesAgo: Long) =
        MessageHit(room, "\$$id", sender, null, body, System.currentTimeMillis() - minutesAgo * 60_000L)
}
