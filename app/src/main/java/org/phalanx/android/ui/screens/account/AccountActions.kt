package org.phalanx.android.ui.screens.account

import androidx.compose.runtime.Immutable
import org.phalanx.android.data.repository.AccountPage

/** What the account page can ask for, handed down from [AccountScreen] to [AccountLayout]. */
@Immutable
internal class AccountActions(
    val onPickPhoto: () -> Unit,
    val onRemovePhoto: () -> Unit,
    val onEditName: () -> Unit,
    val onNameChange: (String) -> Unit,
    val onSaveName: () -> Unit,
    val onCancelName: () -> Unit,
    /** Opens a page of the provider's own site, for accounts it manages. */
    val onManage: (AccountPage) -> Unit,
    val onSignOut: () -> Unit,
    val onDeactivate: () -> Unit
)
