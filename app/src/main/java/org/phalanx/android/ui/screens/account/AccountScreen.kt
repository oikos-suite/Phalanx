package org.phalanx.android.ui.screens.account

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountPage
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

@Composable
fun AccountScreen(
    onBack: () -> Unit,
    onOpenDevices: () -> Unit,
    viewModel: AccountViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val avatar by viewModel.avatar.collectAsStateWithLifecycle()
    // The system photo picker: no storage permission, and the app only ever sees the one image chosen.
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setAvatar(uri)
    }
    OpenBrowser(state.browserUrl, viewModel::onBrowserOpened)
    val actions = AccountActions(
        onPickPhoto = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        onRemovePhoto = viewModel::removeAvatar,
        onEditName = viewModel::editName,
        onNameChange = viewModel::onNameChange,
        onSaveName = viewModel::saveName,
        onCancelName = viewModel::dismissName,
        onManage = viewModel::openManage,
        onSignOut = viewModel::askSignOut,
        onDeactivate = viewModel::startDeactivation
    )
    AccountLayout(state, profile, avatar, onBack, onOpenDevices, actions)
    state.deactivation?.let { draft ->
        DeactivateSheet(
            draft = draft,
            onPassword = viewModel::onDeactivationPassword,
            onErase = viewModel::onDeactivationErase,
            onConfirm = viewModel::deactivate,
            onDismiss = viewModel::dismissDeactivation
        )
    }
    if (state.confirmingSignOut) {
        SignOutSheet(state.signingOut, viewModel::signOut, viewModel::dismissSignOut)
    }
}

/** The profile, this device, and leaving, from what [AccountScreen] collects. */
@Composable
internal fun AccountLayout(
    state: AccountUiState,
    profile: AccountProfile?,
    avatar: ImageBitmap?,
    onBack: () -> Unit,
    onOpenDevices: () -> Unit,
    actions: AccountActions
) {
    val scroll = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    GlassScaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(stringResource(R.string.account_title), onBack, scrollBehavior)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(padding)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            profile?.let {
                ProfileHeader(
                    profile = it,
                    avatar = avatar,
                    state = state,
                    onPickPhoto = actions.onPickPhoto,
                    onEditName = actions.onEditName,
                    onNameChange = actions.onNameChange,
                    onSaveName = actions.onSaveName,
                    onCancelName = actions.onCancelName
                )
                ProfileSection(it, avatar, state, actions.onRemovePhoto)
            }
            state.details?.let { details ->
                SegmentedSection(stringResource(R.string.account_section_device)) {
                    // Provider-managed accounts list devices on the provider's site, below.
                    val count = if (details.managedByProvider) 2 else 3
                    CopyRow(
                        stringResource(R.string.account_server),
                        details.homeserver,
                        Symbols.Dns,
                        index = 0,
                        count = count
                    )
                    CopyRow(
                        stringResource(R.string.account_device_id),
                        details.deviceId,
                        Symbols.Key,
                        index = 1,
                        count = count
                    )
                    if (!details.managedByProvider) {
                        SegmentedRow(
                            headline = stringResource(R.string.account_devices),
                            supporting = stringResource(R.string.account_devices_summary),
                            shape = segmentedShape(2, count),
                            leading = { IconTile(Symbols.Devices) },
                            trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) },
                            interaction = Modifier.clickable(onClick = onOpenDevices)
                        )
                    }
                }
                if (details.managedByProvider) {
                    SegmentedSection(stringResource(R.string.account_section_provider)) {
                        SegmentedRow(
                            headline = stringResource(R.string.account_manage),
                            supporting = stringResource(R.string.account_manage_summary),
                            shape = segmentedShape(0, 2),
                            interaction = Modifier.clickable { actions.onManage(AccountPage.Profile) }
                        )
                        SegmentedRow(
                            headline = stringResource(R.string.account_devices),
                            supporting = stringResource(R.string.account_devices_summary),
                            shape = segmentedShape(1, 2),
                            interaction = Modifier.clickable { actions.onManage(AccountPage.Devices) }
                        )
                    }
                }
            }
            Leave(state.signingOut, onSignOut = actions.onSignOut, onDeactivate = actions.onDeactivate)
        }
    }
}

/**
 * Leaving, as the page's last group: signing out, then closing the account, both in the error
 * colour as oikos puts destructive rows. Each confirms in its own sheet.
 */
@Composable
private fun Leave(signingOut: Boolean, onSignOut: () -> Unit, onDeactivate: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    SegmentedSection(stringResource(R.string.account_section_leave)) {
        SegmentedRow(
            headline = stringResource(R.string.account_sign_out),
            supporting = stringResource(R.string.account_sign_out_summary),
            shape = segmentedShape(0, 2),
            headlineColor = colors.error,
            leading = { IconTile(Symbols.Logout, colors.errorContainer, colors.onErrorContainer) },
            interaction = Modifier.clickable(enabled = !signingOut, onClick = onSignOut)
        )
        SegmentedRow(
            headline = stringResource(R.string.account_deactivate),
            supporting = stringResource(R.string.account_deactivate_summary),
            shape = segmentedShape(1, 2),
            headlineColor = colors.error,
            leading = { IconTile(Symbols.Block, colors.errorContainer, colors.onErrorContainer) },
            interaction = Modifier.clickable(onClick = onDeactivate)
        )
    }
}
