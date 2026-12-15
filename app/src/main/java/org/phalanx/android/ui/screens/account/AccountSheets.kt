package org.phalanx.android.ui.screens.account

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.DangerSheet
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.theme.Symbols

/** Signing out deletes this device's keys, so the sheet says what that costs before it happens. */
@Composable
internal fun SignOutSheet(signingOut: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DangerSheet(
        icon = Symbols.Logout,
        title = stringResource(R.string.account_sign_out_title),
        body = stringResource(R.string.account_sign_out_body),
        confirm = stringResource(R.string.account_sign_out),
        busyLabel = stringResource(R.string.account_signing_out),
        busy = signingOut,
        canConfirm = !signingOut,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

/**
 * The one irreversible action in the app, so it asks for the password (the server requires it
 * anyway) and spells out the consequences instead of a bare "Are you sure?".
 */
@Composable
internal fun DeactivateSheet(
    draft: DeactivationDraft,
    onPassword: (String) -> Unit,
    onErase: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    DangerSheet(
        icon = Symbols.Delete,
        title = stringResource(R.string.account_deactivate_title),
        body = stringResource(R.string.account_deactivate_body),
        confirm = stringResource(R.string.account_deactivate_confirm),
        busyLabel = stringResource(R.string.account_deactivating),
        busy = draft.busy,
        canConfirm = draft.canConfirm,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = draft.password,
            onValueChange = onPassword,
            label = { Text(stringResource(R.string.login_password)) },
            singleLine = true,
            enabled = !draft.busy,
            isError = draft.wrongPassword || draft.failed,
            supportingText = when {
                draft.wrongPassword -> {
                    { Text(stringResource(R.string.account_wrong_password)) }
                }
                draft.failed -> {
                    { Text(stringResource(R.string.account_deactivate_failed)) }
                }
                else -> null
            },
            shape = RoundedCornerShape(16.dp),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .hapticToggleable(
                    value = draft.erase,
                    enabled = !draft.busy,
                    role = Role.Checkbox,
                    onValueChange = onErase
                )
        ) {
            Checkbox(checked = draft.erase, onCheckedChange = null, enabled = !draft.busy)
            Text(stringResource(R.string.account_deactivate_erase), modifier = Modifier.padding(start = 12.dp))
        }
    }
}
