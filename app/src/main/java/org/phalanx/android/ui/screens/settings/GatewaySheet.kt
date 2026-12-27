package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import org.phalanx.android.R
import org.phalanx.android.ui.components.AskSheet
import org.phalanx.android.ui.components.SheetAnswer
import org.phalanx.android.ui.components.fieldColors
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols

/** Edits the push gateway; saving an empty field goes back to automatic. */
@Composable
internal fun GatewaySheet(current: String, invalid: Boolean, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(current) }
    AskSheet(
        icon = Symbols.Hub,
        title = stringResource(R.string.push_gateway),
        body = stringResource(R.string.push_gateway_body),
        onDismiss = onDismiss,
        confirm = SheetAnswer(stringResource(R.string.save)) { onSave(text) },
        other = if (current.isEmpty()) {
            null
        } else {
            SheetAnswer(stringResource(R.string.push_gateway_use_automatic)) { onSave("") }
        }
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(stringResource(R.string.push_gateway_label)) },
            shape = MediumShape,
            colors = fieldColors(),
            placeholder = { Text(stringResource(R.string.push_gateway_automatic)) },
            isError = invalid,
            supportingText = {
                Text(
                    if (invalid) {
                        stringResource(R.string.push_gateway_invalid)
                    } else {
                        stringResource(R.string.push_gateway_empty, PUBLIC_GATEWAY_HOST)
                    }
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private const val PUBLIC_GATEWAY_HOST = "matrix.gateway.unifiedpush.org"
