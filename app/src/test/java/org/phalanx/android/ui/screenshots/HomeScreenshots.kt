package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.RoomListPlaceholder
import org.phalanx.android.ui.screens.roomlist.AccountButton
import org.phalanx.android.ui.screens.roomlist.CatchUpSummary
import org.phalanx.android.ui.screens.roomlist.FilterButton
import org.phalanx.android.ui.screens.roomlist.HomeBar
import org.phalanx.android.ui.screens.roomlist.RoomFilter
import org.phalanx.android.ui.screens.roomlist.RoomList
import org.phalanx.android.ui.screens.roomlist.RoomListTopBar
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceCount
import org.phalanx.android.ui.screens.roomlist.catchUpOf
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The home screen as RoomListScreen lays it out, fed sample chats instead of the view models. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class HomeScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val all = RoomListUiState.Loaded(SampleRooms.rooms, sources = SampleRooms.sources)

    @Test
    fun home() = compose.shoot("01_accueil") { Home(all) }

    @Test
    fun homeLight() = compose.shoot("01_accueil_clair", dark = false) { Home(all) }

    @Test
    fun homeWhatsApp() = compose.shoot("01_accueil_whatsapp") {
        val source = RoomSource.Network(Bridge.WhatsApp)
        Home(all.copy(rooms = SampleRooms.rooms.filter { it.bridge == source.bridge }, source = source))
    }

    /** Several chats unread: the catch-up offers to sum them up. */
    @Test
    fun homeCatchUp() = compose.shoot("03_accueil_rattrapage") { Home(all, catchUp = catchUpOf(all.rooms)) }

    @Test
    fun homeCatchUpLight() = compose.shoot("03_accueil_rattrapage_clair", dark = false) {
        Home(all, catchUp = catchUpOf(all.rooms))
    }

    @Test
    fun homeCatchUpWhatsApp() = compose.shoot("03_whatsapp_rattrapage") {
        val source = RoomSource.Network(Bridge.WhatsApp)
        val rooms = all.rooms.filter { it.bridge == source.bridge }
        Home(all.copy(rooms = rooms, source = source), catchUp = catchUpOf(all.rooms))
    }

    /** Every network at once: the bar at the foot scrolls to the one picked. */
    @Test
    fun homeManyNetworks() = compose.shoot("02_accueil_reseaux") {
        val sources = SampleRooms.sources + listOf(Bridge.Telegram, Bridge.Discord, Bridge.Instagram, Bridge.Messenger)
            .map { SourceCount(RoomSource.Network(it), 1, unread = if (it == Bridge.Discord) 3 else 0) }
        Home(all.copy(sources = sources, source = RoomSource.Network(Bridge.Discord)))
    }

    /** No bridge at all: the search stands alone. */
    @Test
    fun homeMatrixOnly() = compose.shoot("02_accueil_matrix", dark = false) {
        val sources = listOf(RoomSource.All, RoomSource.Matrix).map { SourceCount(it, all.rooms.size) }
        Home(all.copy(rooms = all.rooms.map { it.copy(bridge = null) }, sources = sources))
    }

    /** The very first moments, before the list has arrived. */
    @Test
    fun homeLoading() = compose.shoot("02_accueil_chargement") {
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
        GlassScaffold(
            topBar = {
                RoomListTopBar(
                    title = R.string.roomlist_title,
                    scrollBehavior = scrollBehavior,
                    actions = { AccountButton("K", null) {} },
                    status = {}
                )
            }
        ) { RoomListPlaceholder(it) }
    }

    /** The archives, opened from the account sheet: the title says so, the filter button is filled in. */
    @Test
    fun archived() = compose.shoot("03_archivees") {
        Home(all.copy(rooms = all.rooms.takeLast(2), filter = RoomFilter.Archived, archivedCount = 2))
    }

    /** A filter nothing matches. */
    @Test
    fun filterEmpty() = compose.shoot("03_filtre_vide") {
        Home(all.copy(rooms = emptyList(), filter = RoomFilter.Unread))
    }
}

/** The home screen as RoomListScreen lays it out. [catchUp] is what is waiting to be read, for its row. */
@Composable
internal fun Home(
    state: RoomListUiState.Loaded,
    account: String = "K",
    catchUp: CatchUpSummary? = null
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    GlassScaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            RoomListTopBar(
                title = state.filter.takeIf { it != RoomFilter.All }?.label ?: R.string.roomlist_title,
                scrollBehavior = scrollBehavior,
                actions = {
                    FilterButton(state.filter, state.archivedCount) {}
                    AccountButton(account, null) {}
                },
                status = {}
            )
        },
        bottomBar = { HomeBar(state.sources, state.source, onSource = {}, onSearch = {}) }
    ) { padding ->
        RoomList(
            state = state,
            drafts = emptyMap(),
            padding = padding,
            catchUp = catchUp,
            onOpenCatchUp = {},
            onOpenRoom = {},
            onLongClick = {}
        )
    }
}
