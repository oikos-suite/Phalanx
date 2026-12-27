package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.LoginMethods
import org.phalanx.android.ui.screens.lock.CodeCheck
import org.phalanx.android.ui.screens.lock.LockLayout
import org.phalanx.android.ui.screens.login.LoginActions
import org.phalanx.android.ui.screens.login.LoginLayout
import org.phalanx.android.ui.screens.login.LoginStep
import org.phalanx.android.ui.screens.login.LoginUiState
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The screens before the app: signing in and unlocking. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class EntryScreenshots {
    @get:Rule
    val compose = createComposeRule()

    private val actions = LoginActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {})

    @Test
    fun loginServer() = compose.shoot("30_connexion") {
        LoginLayout(LoginUiState(server = "exemple.org"), actions)
    }

    @Test
    fun loginCredentials() = compose.shoot("31_connexion_identifiants") {
        val state = LoginUiState(
            step = LoginStep.Credentials,
            server = "exemple.org",
            methods = LoginMethods(password = true, oidc = true),
            username = "k"
        )
        LoginLayout(state, actions)
    }

    @Test
    fun lock() = compose.shoot("32_verrouillage") {
        LockLayout(offersCode = true, check = CodeCheck.Idle, onUnlock = {}, onSubmit = {}, onEdited = {})
    }

    /** Without a code of its own: the phone's lock alone opens the app. */
    @Test
    fun lockWithoutCode() = compose.shoot("32_verrouillage_sans_code") {
        LockLayout(offersCode = false, check = CodeCheck.Idle, onUnlock = {}, onSubmit = {}, onEdited = {})
    }
}
