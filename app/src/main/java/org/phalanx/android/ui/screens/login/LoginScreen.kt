package org.phalanx.android.ui.screens.login

import android.content.ActivityNotFoundException
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.theme.Symbols

@Composable
fun LoginScreen(viewModel: LoginViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginLayout(state, remember(viewModel) { viewModel.actions() })
}

/** The welcome, then the server or the credentials step, from what [LoginScreen] collects. */
@Composable
internal fun LoginLayout(state: LoginUiState, actions: LoginActions) {
    // The welcome stays at the top and the step sits at the bottom, under the thumb and right
    // above the keyboard when it opens; a step taller than the screen scrolls.
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .screenGlow(MaterialTheme.colorScheme.primary)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 24.dp, end = 24.dp, top = 72.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Welcome()
            Spacer(Modifier.weight(1f))
            // The next step slides in from the side, the way back slides it out again.
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = state.step,
                transitionSpec = {
                    val forward = targetState == LoginStep.Credentials
                    val enter = slideInHorizontally(motion.defaultSpatialSpec()) { if (forward) it else -it } +
                        fadeIn(motion.defaultEffectsSpec())
                    enter.togetherWith(
                        slideOutHorizontally(motion.defaultSpatialSpec()) { if (forward) -it else it } +
                            fadeOut(motion.fastEffectsSpec())
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { step ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (step) {
                        LoginStep.Server -> ServerStep(state, actions)
                        LoginStep.Credentials -> CredentialsStep(state, actions)
                    }
                }
            }
            state.failure?.let {
                Text(
                    text = stringResource(it.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ServerStep(state: LoginUiState, actions: LoginActions) {
    Text(
        stringResource(R.string.login_server_label),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    LoginField(
        value = state.server,
        onValueChange = actions.onServerChange,
        icon = Symbols.Dns,
        placeholder = R.string.login_server_placeholder,
        isError = state.failure != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Go,
            autoCorrectEnabled = false
        ),
        keyboardActions = KeyboardActions(onGo = { actions.continueWithServer() })
    )
    Text(
        stringResource(R.string.login_server_supporting),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    PillButton(R.string.login_continue, state.canContinue, state.busy, actions.continueWithServer)
}

@Composable
private fun CredentialsStep(state: LoginUiState, actions: LoginActions) {
    if (state.methods.oidc) BrowserSignIn(state, actions)
    if (state.methods.password) {
        if (state.methods.oidc) OrDivider(R.string.login_or_password)
        PasswordFields(state, actions)
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PressTextButton(onClick = actions.changeServer, enabled = !state.busy) {
            Text(stringResource(R.string.login_back))
        }
    }
}

/** The server's own sign-in page (OAuth), opened in a Custom Tab so this app never sees the password. */
@Composable
private fun BrowserSignIn(state: LoginUiState, actions: LoginActions) {
    val context = LocalContext.current
    LaunchedEffect(state.browserUrl) {
        val url = state.browserUrl ?: return@LaunchedEffect
        try {
            CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, url.toUri())
            actions.onBrowserOpened()
        } catch (_: ActivityNotFoundException) {
            actions.onBrowserUnavailable()
        }
    }
    if (state.awaitingBrowser) {
        Text(
            text = stringResource(R.string.login_oidc_waiting),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PressOutlinedButton(
            onClick = actions.cancelBrowser,
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            if (state.busy) {
                LoadingIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text(stringResource(R.string.login_oidc_cancel))
            }
        }
    } else {
        PillButton(
            R.string.login_oidc_continue,
            state.canUseBrowser,
            state.busy,
            actions.signInWithBrowser,
            icon = Symbols.OpenInNew
        )
    }
}

@Composable
private fun PasswordFields(state: LoginUiState, actions: LoginActions) {
    LoginField(
        value = state.username,
        onValueChange = actions.onUsernameChange,
        icon = Symbols.AlternateEmail,
        placeholder = R.string.login_username,
        isError = state.failure != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            autoCorrectEnabled = false
        )
    )
    LoginField(
        value = state.password,
        onValueChange = actions.onPasswordChange,
        icon = Symbols.Lock,
        placeholder = R.string.login_password,
        isError = state.failure != null,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Go,
            autoCorrectEnabled = false
        ),
        keyboardActions = KeyboardActions(onGo = { actions.signIn() })
    )
    // Tonal when the browser route is offered too, so only one action reads as primary.
    PillButton(R.string.login_sign_in, state.canSignIn, state.busy, actions.signIn, tonal = state.methods.oidc)
}
