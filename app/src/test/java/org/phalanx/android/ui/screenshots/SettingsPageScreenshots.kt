package org.phalanx.android.ui.screenshots

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.work.Configuration
import androidx.work.WorkManager
import java.lang.reflect.Proxy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.core.schedule.MorningCatchUpScheduler
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.PushDistributor
import org.phalanx.android.data.model.PushStatus
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.settings.MediaSettings
import org.phalanx.android.ui.screens.settings.NotificationSettings
import org.phalanx.android.ui.screens.settings.NotificationsViewModel
import org.phalanx.android.ui.screens.settings.SettingsCategory
import org.phalanx.android.ui.screens.settings.SettingsCategoryFrame
import org.phalanx.android.ui.screens.settings.SettingsCategoryScreen
import org.phalanx.android.ui.screens.settings.SettingsViewModel
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The settings pages driven by their view models, on default settings and repositories that hold nothing. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class SettingsPageScreenshots {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun privacy() = shootPage("26_confidentialite", SettingsCategory.Privacy)

    @Test
    fun conversations() = shootPage("27_reglages_discussions", SettingsCategory.Conversations)

    @Test
    fun media() = compose.shoot("28_medias") {
        val context = LocalContext.current
        val viewModel = remember { settingsViewModel(context) }
        SettingsCategoryFrame(SettingsCategory.Storage, remember { NoticeHostState() }, onBack = {}) {
            MediaSettings(AppSettings(), viewModel)
        }
    }

    @Test
    fun notifications() = compose.shoot("29_notifications") {
        val context = LocalContext.current
        shadowOf(context.applicationContext as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val relay = PushDistributor("io.heckel.ntfy", "ntfy")
        val viewModel = remember {
            NotificationsViewModel(
                push = holding(
                    "getStatus" to MutableStateFlow(PushStatus.Active(relay, "https://ntfy.sh/_matrix/push/v1/notify")),
                    "getCustomGateway" to flowOf(null),
                    "distributors" to listOf(relay)
                ),
                settings = SettingsStore(context),
                reactionRule = holding()
            )
        }
        SettingsCategoryFrame(SettingsCategory.Notifications, remember { NoticeHostState() }, onBack = {}) {
            NotificationSettings(viewModel)
        }
    }

    private fun shootPage(name: String, category: SettingsCategory) {
        val viewModel = settingsViewModel(RuntimeEnvironment.getApplication())
        // The settings are read from their file, and the page is empty until they are.
        compose.shoot(name, ready = { viewModel.settings.value != null && viewModel.blocked.value != null }) {
            SettingsCategoryScreen(
                category,
                onBack = {},
                onOpenDevices = {},
                onOpenDeletedMessages = {},
                viewModel = viewModel
            )
        }
    }

    private fun settingsViewModel(context: Context): SettingsViewModel {
        if (!WorkManager.isInitialized()) WorkManager.initialize(context, Configuration.Builder().build())
        return SettingsViewModel(
            store = SettingsStore(context),
            blockedUsers = holding("getBlocked" to flowOf(emptyList<String>())),
            morning = MorningCatchUpScheduler(context),
            account = holding("getProfile" to MutableStateFlow(null), "avatar" to flowOf(null))
        )
    }

    /** A repository answering each named getter with a fixed value; a capture calls nothing else. */
    private inline fun <reified T> holding(vararg answers: Pair<String, Any?>): T {
        val values = answers.toMap()
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
            values.getValue(method.name)
        } as T
    }
}
