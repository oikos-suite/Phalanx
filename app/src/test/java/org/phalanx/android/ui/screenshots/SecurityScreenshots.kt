package org.phalanx.android.ui.screenshots

import android.app.Application
import android.app.KeyguardManager
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.core.security.DuressCode
import org.phalanx.android.core.security.SecretBox
import org.phalanx.android.data.repository.RecoveryStatus
import org.phalanx.android.data.repository.SecurityStatus
import org.phalanx.android.data.repository.VerificationStep
import org.phalanx.android.ui.screens.settings.DuressSheet
import org.phalanx.android.ui.screens.settings.DuressViewModel
import org.phalanx.android.ui.screens.settings.EnterKeySheet
import org.phalanx.android.ui.screens.settings.RecoveryKeySheet
import org.phalanx.android.ui.screens.settings.SecurityViewModel
import org.phalanx.android.ui.screens.settings.SettingsCategory
import org.phalanx.android.ui.screens.settings.SettingsCategoryScreen
import org.phalanx.android.ui.screens.settings.VerificationSheet
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The security page, and each window it opens. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class SecurityScreenshots {
    @get:Rule(order = 0)
    val phone = NoHiltPhone()

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<NoHiltActivity>()

    @Test
    @Config(qualifiers = TALL)
    fun verified() = shootPage("53_securite", SecurityStatus(verified = true, recovery = RecoveryStatus.On))

    @Test
    @Config(qualifiers = TALL)
    fun unverified() =
        shootPage("53_securite_a_verifier", SecurityStatus(verified = false, recovery = RecoveryStatus.Incomplete))

    /** Before the SDK has said anything. */
    @Test
    fun loading() = shootPage("53_securite_chargement", null)

    @Test
    fun recoveryKey() = compose.shootWindows("54_cle_recuperation") {
        RecoveryKeySheet("EsTj 3hBv 9kQw Lm2P xR7d VcNz 5aGf 8uYe HtKs 4oWp Qb6J 1nXm") {}
    }

    @Test
    fun enterKey() = compose.shootFocused("54_cle_saisir") {
        EnterKeySheet(busy = false, rejected = true, onSubmit = {}, onDismiss = {})
    }

    @Test
    fun compareEmoji() = compose.shootWindows("54_verifier_appareil") {
        val emoji = listOf(
            "🐶" to "Chien", "🚀" to "Fusée", "🌵" to "Cactus", "🎸" to "Guitare",
            "⚓" to "Ancre", "🍓" to "Fraise", "🔑" to "Clé"
        )
        VerificationSheet(VerificationStep.CompareEmoji(emoji), onMatch = {}, onNoMatch = {}, onClose = {})
    }

    @Test
    fun verificationDone() = compose.shootWindows("54_verifier_termine") {
        VerificationSheet(VerificationStep.Done, onMatch = {}, onNoMatch = {}, onClose = {})
    }

    @Test
    fun duress() = compose.shootFocused("54_contrainte_code") {
        DuressSheet(isSet = true, failed = false, onSave = {}, onRemove = {}, onDismiss = {})
    }

    private fun shootPage(name: String, status: SecurityStatus?) {
        val context = RuntimeEnvironment.getApplication()
        shadowOf(context.getSystemService(KeyguardManager::class.java)).setIsDeviceSecure(true)
        val store = SettingsStore(context)
        runBlocking { store.setAppLock(true) }
        val settings = settingsViewModel(context, store)
        val security = SecurityViewModel(
            holding(
                "getStatus" to MutableStateFlow(status),
                "getVerification" to MutableStateFlow(VerificationStep.Idle)
            )
        )
        val duress = DuressViewModel(DuressCode(context, SecretBox(), CoroutineScope(Dispatchers.Unconfined)))
        compose.shoot(name, ready = { settings.settings.value?.appLock == true }) {
            WithModels(security, duress) {
                SettingsCategoryScreen(
                    SettingsCategory.Security,
                    onBack = {},
                    onOpenDevices = {},
                    onOpenDeletedMessages = {},
                    viewModel = settings
                )
            }
        }
    }
}
