package org.phalanx.android.ui.screens.settings

import android.content.ClipData
import android.os.PersistableBundle
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.ui.components.AskSheet
import org.phalanx.android.ui.components.SheetAnswer
import org.phalanx.android.ui.components.fieldColors
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.control

/** The recovery key, shown once: only saying that it is saved closes the sheet. */
@Composable
internal fun RecoveryKeySheet(key: String, onDismiss: () -> Unit) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    AskSheet(
        icon = Symbols.Key,
        title = stringResource(R.string.security_key_title),
        body = stringResource(R.string.security_key_body),
        closable = false,
        onDismiss = onDismiss,
        confirm = SheetAnswer(stringResource(R.string.security_key_saved), onClick = onDismiss),
        other = SheetAnswer(stringResource(R.string.account_copy)) {
            // Marked sensitive, so the clipboard preview and keyboard suggestions hide it.
            val clip = ClipData.newPlainText(null, key).apply {
                description.extras = PersistableBundle().apply {
                    putBoolean("android.content.extra.IS_SENSITIVE", true)
                }
            }
            scope.launch { clipboard.setClipEntry(ClipEntry(clip)) }
        }
    ) {
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.control,
            modifier = Modifier.fillMaxWidth()
        ) {
            SelectionContainer {
                Text(
                    text = key,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}

/** Typing the key back, on a device that can't read the encrypted history yet. */
@Composable
internal fun EnterKeySheet(busy: Boolean, rejected: Boolean, onSubmit: (String) -> Unit, onDismiss: () -> Unit) {
    var key by remember { mutableStateOf("") }
    AskSheet(
        icon = Symbols.Key,
        title = stringResource(R.string.security_enter_key),
        body = stringResource(R.string.security_enter_key_summary),
        closable = !busy,
        onDismiss = onDismiss,
        confirm = SheetAnswer(stringResource(R.string.security_unlock), key.isNotBlank(), busy) { onSubmit(key) }
    ) {
        TextField(
            value = key,
            onValueChange = { key = it },
            label = { Text(stringResource(R.string.security_key_label)) },
            shape = MediumShape,
            colors = fieldColors(),
            isError = rejected,
            supportingText = if (rejected) {
                { Text(stringResource(R.string.security_key_rejected)) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
