package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.captureRoboImage
import java.util.Locale
import kotlin.math.roundToInt
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.R
import org.phalanx.android.ui.components.LiftOverlay
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.navigation.LocalSharedTransitionScope
import org.phalanx.android.ui.navigation.LocalTopEntry
import org.phalanx.android.ui.navigation.RoomDetailsRoute
import org.phalanx.android.ui.navigation.RoomListRoute
import org.phalanx.android.ui.navigation.RoomRoute
import org.phalanx.android.ui.navigation.screen
import org.phalanx.android.ui.screens.room.ComposerState
import org.phalanx.android.ui.screens.roomlist.PeekCard
import org.phalanx.android.ui.screens.roomlist.RoomActions
import org.phalanx.android.ui.screens.roomlist.RoomListUiState
import org.phalanx.android.ui.theme.avatarTone
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Motion, frame by frame. Each film settles its screen, stops the clock, starts one transition and
 * saves a frame at each of [FRAMES] as `[name]_[ms].png`, so it can be read as a filmstrip and
 * held against the same film from another commit.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class MotionScreenshots {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private lateinit var nav: NavHostController

    /** A chat tapped in the list opens. */
    @Test
    fun listToConversation() {
        setJourney()
        film("30_liste_conversation") { nav.navigate(RoomRoute(SampleChat.room.id)) }
    }

    /** Back from the conversation to the list. */
    @Test
    fun conversationBackToList() {
        setJourney()
        compose.runOnUiThread { nav.navigate(RoomRoute(SampleChat.room.id)) }
        film("31_conversation_retour") { nav.popBackStack() }
    }

    /** The conversation's bar tapped: its details open. */
    @Test
    fun conversationToDetails() {
        setJourney()
        compose.runOnUiThread { nav.navigate(RoomRoute(SampleChat.room.id)) }
        film("32_conversation_details") { nav.navigate(RoomDetailsRoute(SampleChat.room.id)) }
    }

    /** A draft sent: the field empties as the message shows in the conversation. */
    @Test
    fun send() {
        var composer by mutableStateOf(ComposerState().withDraft(SampleChat.DRAFT))
        var entries by mutableStateOf(SampleChat.entries)
        setThemed { Conversation(composer, entries) }
        film("33_envoi") {
            composer = ComposerState()
            entries = listOf(SampleChat.sending) + SampleChat.entries
        }
    }

    /** A chat's long-press menu, with the back gesture held at a quarter, half and most of the way. */
    @Test
    fun backOverMenu() {
        val room = SampleRooms.rooms[1]
        setThemed {
            Home(home)
            LiftOverlay(
                item = room,
                onDismiss = {},
                closeLabel = stringResource(R.string.menu_close),
                stage = { PeekCard(it, SampleRooms.peek) },
                sheet = { RoomActions(it, {}, {}, {}, {}, {}, {}) }
            )
        }
        compose.waitForIdle()
        val dispatcher = compose.activity.onBackPressedDispatcher
        compose.runOnUiThread { dispatcher.dispatchOnBackStarted(backAt(0f)) }
        BACK_STEPS.forEach { progress ->
            compose.runOnUiThread { dispatcher.dispatchOnBackProgressed(backAt(progress)) }
            compose.waitForIdle()
            val percent = (progress * PERCENT).roundToInt().toString().padStart(2, '0')
            compose.onRoot().captureRoboImage("$OUTPUT/34_retour_menu_$percent.png")
        }
    }

    private fun setThemed(content: @Composable () -> Unit) {
        // Times and dates follow the same French locale as the strings.
        Locale.setDefault(Locale.FRANCE)
        compose.setContent { Themed(content = content) }
    }

    private fun setJourney() = setThemed {
        nav = rememberNavController()
        Journey(nav)
    }

    private fun film(name: String, start: () -> Unit) {
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread(start)
        var at = 0L
        FRAMES.forEach { ms ->
            compose.mainClock.advanceTimeBy(ms - at)
            at = ms
            compose.onRoot().captureRoboImage("$OUTPUT/${name}_${ms.toString().padStart(3, '0')}.png")
        }
    }
}

/**
 * The nav host as PhalanxNavHost sets it up, with the same shared layout, transitions and screen
 * wrapper, over the three screens a chat goes through: the list, the conversation, its details.
 */
@Composable
private fun Journey(nav: NavHostController) {
    val spatial: FiniteAnimationSpec<IntOffset> = MaterialTheme.motionScheme.defaultSpatialSpec()
    val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()
    SharedTransitionLayout {
        CompositionLocalProvider(
            LocalSharedTransitionScope provides this,
            LocalTopEntry provides nav.currentBackStackEntryAsState().value
        ) {
            NavHost(
                navController = nav,
                startDestination = RoomListRoute,
                enterTransition = { slideInHorizontally(spatial) { it / SHIFT_DIVISOR } + fadeIn(effects) },
                exitTransition = { slideOutHorizontally(spatial) { -it / SHIFT_DIVISOR } + fadeOut(effects) },
                popEnterTransition = { slideInHorizontally(spatial) { -it / SHIFT_DIVISOR } + fadeIn(effects) },
                popExitTransition = { slideOutHorizontally(spatial) { it / SHIFT_DIVISOR } + fadeOut(effects) }
            ) {
                screen<RoomListRoute> { Home(home) }
                screen<RoomRoute> { Conversation() }
                screen<RoomDetailsRoute> {
                    val room = SampleChat.room
                    Column(Modifier.fillMaxSize().screenGlow(avatarTone(room.name)).padding(horizontal = 16.dp)) {
                        Details(room, translating = false)
                    }
                }
            }
        }
    }
}

private fun backAt(progress: Float) = BackEventCompat(0f, BACK_Y, progress, BackEventCompat.EDGE_LEFT)

private val home = RoomListUiState.Loaded(SampleRooms.rooms, sources = SampleRooms.sources)

/** Milliseconds after the transition starts: its first frame, then until it has nearly settled. */
private val FRAMES = listOf(16L, 64L, 128L, 192L, 288L, 416L, 640L)
private val BACK_STEPS = listOf(0.25f, 0.5f, 0.9f)
private const val PERCENT = 100
private const val BACK_Y = 1200f

/** As in PhalanxNavHost: the screens shift by a quarter of the width. */
private const val SHIFT_DIVISOR = 4
