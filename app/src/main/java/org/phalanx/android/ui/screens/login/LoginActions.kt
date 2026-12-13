package org.phalanx.android.ui.screens.login

import androidx.compose.runtime.Immutable

/** What the sign-in steps can ask for, named as [LoginViewModel] names them. */
@Immutable
internal class LoginActions(
    val onServerChange: (String) -> Unit,
    val continueWithServer: () -> Unit,
    val changeServer: () -> Unit,
    val onUsernameChange: (String) -> Unit,
    val onPasswordChange: (String) -> Unit,
    val signIn: () -> Unit,
    val signInWithBrowser: () -> Unit,
    val onBrowserOpened: () -> Unit,
    val onBrowserUnavailable: () -> Unit,
    val cancelBrowser: () -> Unit
)

internal fun LoginViewModel.actions() = LoginActions(
    onServerChange = ::onServerChange,
    continueWithServer = ::continueWithServer,
    changeServer = ::changeServer,
    onUsernameChange = ::onUsernameChange,
    onPasswordChange = ::onPasswordChange,
    signIn = ::signIn,
    signInWithBrowser = ::signInWithBrowser,
    onBrowserOpened = ::onBrowserOpened,
    onBrowserUnavailable = ::onBrowserUnavailable,
    cancelBrowser = ::cancelBrowser
)
