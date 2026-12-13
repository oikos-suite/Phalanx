package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.screens.settings.SettingsLayout
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = RobolectricDeviceQualifiers.Pixel7)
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
}
