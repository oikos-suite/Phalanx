package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.github.takahirom.roborazzi.captureScreenRoboImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.ai.translation.TranslationModelStore
import org.phalanx.android.core.prefs.RoomPrefsStore
import org.phalanx.android.core.security.SecretBox
import org.phalanx.android.data.model.PeopleLinks
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.model.UserTrust
import org.phalanx.android.data.repository.RoomGalleryRepository
import org.phalanx.android.data.repository.RoomListRepository
import org.phalanx.android.data.repository.SecurityRepository
import org.phalanx.android.ui.screens.details.AlsoOnViewModel
import org.phalanx.android.ui.screens.details.GalleryScreen
import org.phalanx.android.ui.screens.details.GalleryViewModel
import org.phalanx.android.ui.screens.details.RoomDetailsScreen
import org.phalanx.android.ui.screens.details.RoomDetailsViewModel
import org.phalanx.android.ui.screens.details.RoomTranslateViewModel
import org.phalanx.android.ui.screens.media.MediaViewerScreen
import org.phalanx.android.ui.screens.media.MediaViewerViewModel
import org.phalanx.android.ui.screens.room.ChatThemeViewModel
import org.phalanx.android.ui.screens.room.RoomProtectionViewModel
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A conversation's own pages, whole: its details, its photos and files, and one photo opened. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class DetailsScreenshots {
    @get:Rule(order = 0)
    val phone = NoHiltPhone()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<NoHiltActivity>()

    private val context by lazy { RuntimeEnvironment.getApplication() }
    private val background = CoroutineScope(Dispatchers.Unconfined)
    private val prefs by lazy { RoomPrefsStore(context, SecretBox(), background) }
    private val rooms: RoomListRepository = holding("getRooms" to MutableStateFlow<List<RoomSummary>?>(known()))

    private fun known() = SampleRooms.rooms.map {
        if (it.isDirect) it.copy(dmUserId = "@tom:exemple.org") else it.copy(memberCount = 4)
    }

    @Before
    fun pictures() = SampleMedia.drawPictures(context)

    @Test
    @Config(qualifiers = TALL)
    fun group() = shootDetails("60_details_groupe", "!lyon", SampleMedia.gallery)

    /** Nothing pinned, no photo, no file: what most conversations look like at first. */
    @Test
    @Config(qualifiers = TALL)
    fun person() = shootDetails("60_details_personne", "!tom", SampleMedia.empty)

    @Test
    fun photos() = shootGallery("61_galerie_photos", files = false)

    @Test
    fun files() = shootGallery("61_galerie_fichiers", files = true)

    @Test
    fun viewer() = shootViewer("62_visionneuse")

    @Test
    fun viewerInfo() {
        shootViewer("62_visionneuse_infos")
        compose.onNodeWithContentDescription("Détails").performClick()
        compose.mainClock.advanceTimeBy(SETTLE)
        compose.waitForIdle()
        captureScreenRoboImage("$OUTPUT/62_visionneuse_infos.png")
    }

    private fun shootViewer(name: String) {
        val route = SavedStateHandle(mapOf("roomId" to "!lyon", "entryId" to "p2", "fromGallery" to true))
        val viewModel = MediaViewerViewModel(route, holding(), SampleMedia.gallery, holding(), rooms)
        val protection = RoomProtectionViewModel(route, prefs)
        compose.shootWindows(name, ready = ::loaded) {
            WithModels(viewModel, protection) { MediaViewerScreen(onClose = {}, onJumpTo = { _, _ -> }) }
        }
    }

    private fun shootGallery(name: String, files: Boolean) {
        val route = SavedStateHandle(mapOf("roomId" to "!lyon", "files" to files))
        val viewModel = GalleryViewModel(route, SampleMedia.gallery, holding())
        val protection = RoomProtectionViewModel(route, prefs)
        compose.shoot(name, ready = ::loaded, photos = true) {
            WithModels(viewModel, protection) { GalleryScreen(onBack = {}, onOpenMedia = { _, _ -> }) }
        }
    }

    private fun shootDetails(name: String, roomId: String, gallery: RoomGalleryRepository) {
        val route = SavedStateHandle(mapOf("roomId" to roomId))
        val security = object : SecurityRepository by holding<SecurityRepository>() {
            override suspend fun trustOf(userId: String) = UserTrust.Verified
        }
        val models = arrayOf<ViewModel>(
            RoomDetailsViewModel(route, rooms, gallery, holding(), holding(), holding(), security, prefs),
            AlsoOnViewModel(route, rooms, holding("getLinks" to MutableStateFlow<PeopleLinks?>(PeopleLinks()))),
            ChatThemeViewModel(route, prefs),
            RoomTranslateViewModel(route, TranslationModelStore(context, background), prefs),
            RoomProtectionViewModel(route, prefs)
        )
        compose.shoot(name, ready = ::loaded, photos = true) {
            WithModels(*models) {
                RoomDetailsScreen(
                    onBack = {},
                    onLeft = {},
                    onJumpTo = { _, _ -> },
                    onOpenMedia = { _, _ -> },
                    onShowAll = { _, _ -> },
                    onOpenRoom = {}
                )
            }
        }
    }

    private var readAt = 0L

    /** The room's settings read, and then long enough for its photos to be, on the real clock. */
    private fun loaded(): Boolean {
        if (readAt == 0L && prefs.prefs.value != null) readAt = System.nanoTime()
        return readAt != 0L && System.nanoTime() - readAt > LOAD_NANOS
    }
}

private const val SETTLE = 1_500L
private const val LOAD_NANOS = 1_000_000_000L
