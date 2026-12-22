package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.screens.roomlist.AccountButton
import org.phalanx.android.ui.screens.roomlist.CatchUpSummary
import org.phalanx.android.ui.screens.roomlist.FocusActions
import org.phalanx.android.ui.screens.roomlist.HomeToolbar
import org.phalanx.android.ui.screens.roomlist.NetworkTabs
import org.phalanx.android.ui.screens.roomlist.RoomFilter
import org.phalanx.android.ui.screens.roomlist.RoomList
import org.phalanx.android.ui.screens.roomlist.RoomListTopBar
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.catchUpOf
import org.phalanx.android.ui.screens.roomlist.glowTint
import org.phalanx.android.ui.theme.Symbols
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

    @Test
    fun focus() = compose.shoot("02_focus") {
        Home(all, FocusActions(emptySet(), SampleRooms.peek, onPeek = {}, onRead = {}, onLater = {}))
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

    /** The archives, opened from the side panel: their chip alone, as the way back. */
    @Test
    fun archived() = compose.shoot("03_archivees") {
        Home(all.copy(rooms = all.rooms.takeLast(2), filter = RoomFilter.Archived, archivedCount = 2))
    }

    /** A filter nothing matches. */
    @Test
    fun filterEmpty() = compose.shoot("03_filtre_vide") {
        Home(all.copy(rooms = emptyList(), filter = RoomFilter.Unread))
    }

    @Test
    fun focusCatchUp() = compose.shoot("03_focus_rattrapage") {
        Home(
            all,
            FocusActions(emptySet(), SampleRooms.peek, onPeek = {}, onRead = {}, onLater = {}),
            catchUp = catchUpOf(all.rooms)
        )
    }
}

/** [catchUp] is what is waiting to be read, for the card that offers to sum it up. */
@Composable
internal fun Home(
    state: RoomListUiState.Loaded,
    focus: FocusActions? = null,
    account: String = "K",
    catchUp: CatchUpSummary? = null
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    GlassScaffold(
        modifier = Modifier.screenGlow(state.source.glowTint()).nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            RoomListTopBar(
                scrollBehavior = scrollBehavior,
                navigationIcon = { IconButton(onClick = {}) { Icon(Symbols.Menu, contentDescription = null) } },
                actions = {
                    AccountButton(account, null) {}
                },
                tabs = { NetworkTabs(state.sources, state.source) {} },
                status = {}
            )
        },
        floatingActionButton = { HomeToolbar(focusing = focus != null, enabled = true, onSearch = {}, onFocus = {}) },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        RoomList(
            state = state,
            drafts = emptyMap(),
            padding = padding,
            catchUp = catchUp,
            onFilter = {},
            onOpenCatchUp = {},
            onOpenRoom = {},
            onLongClick = {},
            focus = focus
        )
    }
}
