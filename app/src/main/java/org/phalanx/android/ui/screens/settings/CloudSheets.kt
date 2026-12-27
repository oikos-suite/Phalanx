package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import org.phalanx.android.R
import org.phalanx.android.ui.components.AskSheet
import org.phalanx.android.ui.components.SheetAnswer
import org.phalanx.android.ui.components.fieldColors
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols

/** The user's own key, typed hidden and never shown again: a kept one can only be replaced or removed. */
@Composable
internal fun CloudKeySheet(hasKey: Boolean, onSave: (String) -> Unit, onRemove: () -> Unit, onDismiss: () -> Unit) {
    val draft = remember { TextFieldState() }
    val typed = draft.text.toString()
    AskSheet(
        icon = Symbols.Key,
        title = stringResource(R.string.settings_cloud_key),
        body = stringResource(R.string.settings_cloud_key_hint),
        onDismiss = onDismiss,
        confirm = SheetAnswer(stringResource(R.string.save), typed.isNotBlank()) { onSave(typed) },
        other = if (hasKey) {
            SheetAnswer(stringResource(R.string.settings_cloud_key_remove), onClick = onRemove)
        } else {
            null
        }
    ) {
        SecureTextField(
            state = draft,
            label = { Text(stringResource(R.string.settings_cloud_key)) },
            shape = MediumShape,
            colors = fieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            onKeyboardAction = { if (typed.isNotBlank()) onSave(typed) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Messages are about to leave the phone: what goes, to whom, and at whose cost, before it is turned on. */
@Composable
internal fun CloudConfirmSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) = AskSheet(
    icon = Symbols.Cloud,
    title = stringResource(R.string.settings_cloud_confirm_title),
    body = stringResource(R.string.settings_cloud_confirm_text),
    onDismiss = onDismiss,
    confirm = SheetAnswer(stringResource(R.string.settings_cloud_confirm), onClick = onConfirm),
    other = SheetAnswer(stringResource(R.string.cancel), onClick = onDismiss)
)
