package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.StoragePart
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.data.model.ThemeMode
import org.phalanx.android.data.repository.AccountDetails
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.screens.account.AccountActions
import org.phalanx.android.ui.screens.account.AccountLayout
import org.phalanx.android.ui.screens.account.AccountUiState
import org.phalanx.android.ui.screens.settings.AboutSettings
import org.phalanx.android.ui.screens.settings.AppearanceEditor
import org.phalanx.android.ui.screens.settings.AppearanceSettings
import org.phalanx.android.ui.screens.settings.SettingsCategory
import org.phalanx.android.ui.screens.settings.SettingsCategoryFrame
import org.phalanx.android.ui.screens.settings.SettingsLayout
import org.phalanx.android.ui.screens.settings.StorageHero
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class SettingsScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val profile = AccountProfile("@k:exemple.org", "K", null)

    @Test
    fun settings() = compose.shoot("20_parametres") {
        SettingsLayout(profile, null, onBack = {}, onOpenAccount = {}, onOpenBridges = {}, onOpenCategory = {})
    }

    @Test
    fun settingsLight() = compose.shoot("20_parametres_clair", dark = false) {
        SettingsLayout(profile, null, onBack = {}, onOpenAccount = {}, onOpenBridges = {}, onOpenCategory = {})
    }

    @Test
    fun about() = compose.shoot("21_a_propos") {
        SettingsCategoryFrame(SettingsCategory.About, remember { NoticeHostState() }, onBack = {}) { AboutSettings() }
    }

    /** The storage total: the large number counts up in the display style. */
    @Test
    fun storage() = compose.shoot("23_stockage") {
        val usage = StorageUsage(
            listOf(
                StoragePart.Messages to 182_000_000L,
                StoragePart.Media to 412_000_000L,
                StoragePart.Keys to 3_000_000L,
                StoragePart.App to 96_000_000L
            )
        )
        SettingsCategoryFrame(SettingsCategory.Storage, remember { NoticeHostState() }, onBack = {}) {
            StorageHero(usage)
        }
    }

    @Test
    fun account() = compose.shoot("22_compte") {
        val details = AccountDetails("PHALANXPIXEL", "exemple.org", managedByProvider = false, canDeactivate = true)
        val actions = AccountActions({}, {}, {}, {}, {}, {}, {}, {}, {})
        AccountLayout(AccountUiState(details), profile, null, onBack = {}, onOpenDevices = {}, actions = actions)
    }

    /** Appearance, from the theme preview down to the switches for colours, motion and feedback. */
    @Test
    fun appearance() = compose.shoot("25_apparence") { Appearance() }

    @Test
    fun appearanceEnd() {
        Locale.setDefault(Locale.FRANCE)
        compose.setContent { Themed { Appearance() } }
        compose.onAllNodes(hasScrollAction()).onFirst().performTouchInput { swipeUp() }
        compose.onRoot().captureRoboImage("$OUTPUT/25_apparence_bas.png")
    }

    @Composable
    private fun Appearance() {
        SettingsCategoryFrame(SettingsCategory.Appearance, remember { NoticeHostState() }, onBack = {}) {
            AppearanceSettings(AppSettings(dynamicColor = false), NoEdits)
        }
    }

    /** The page's switches flip nothing in a capture. */
    private object NoEdits : AppearanceEditor {
        override fun setThemeMode(mode: ThemeMode) = Unit

        override fun setMessageTextSize(size: TextSize) = Unit

        override fun setDynamicColor(enabled: Boolean) = Unit

        override fun setFrostedGlass(enabled: Boolean) = Unit

        override fun setAmoledBlack(enabled: Boolean) = Unit

        override fun setReduceMotion(enabled: Boolean) = Unit

        override fun setHaptics(enabled: Boolean) = Unit

        override fun setSounds(enabled: Boolean) = Unit
    }
}
