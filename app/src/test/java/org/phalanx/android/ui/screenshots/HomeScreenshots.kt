package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.test.junit4.createComposeRule
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.screens.roomlist.AccountButton
import org.phalanx.android.ui.screens.roomlist.FocusActions
import org.phalanx.android.ui.screens.roomlist.NetworkTabs
import org.phalanx.android.ui.screens.roomlist.RoomList
import org.phalanx.android.ui.screens.roomlist.RoomListTopBar
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.glowTint
import org.phalanx.android.ui.theme.Symbols
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The home screen as RoomListScreen lays it out, fed sample chats instead of the view models. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = RobolectricDeviceQualifiers.Pixel7)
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
}

@Composable
private fun Home(state: RoomListUiState.Loaded, focus: FocusActions? = null) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.screenGlow(state.source.glowTint()).nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            RoomListTopBar(
                scrollBehavior = scrollBehavior,
                navigationIcon = { IconButton(onClick = {}) { Icon(Symbols.Menu, contentDescription = null) } },
                actions = {
                    IconButton(onClick = {}) { Icon(Symbols.Stacks, contentDescription = null) }
                    IconButton(onClick = {}) { Icon(Symbols.Search, contentDescription = null) }
                    AccountButton("K", null) {}
                },
                tabs = { NetworkTabs(state.sources, state.source) {} },
                status = {}
            )
        }
    ) { padding ->
        RoomList(
            state = state,
            drafts = emptyMap(),
            padding = padding,
            catchUp = null,
            onFilter = {},
            onOpenCatchUp = {},
            onOpenRoom = {},
            onLongClick = {},
            focus = focus
        )
    }
}
