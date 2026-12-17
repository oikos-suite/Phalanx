package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.core.security.CodeHash
import org.phalanx.android.ui.components.DangerSheet
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.rememberFullSheetState
import org.phalanx.android.ui.components.rememberMirroredFieldState
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

/** The duress code card, shown under app lock, which it needs; its sheet sets or removes the code. */
@Composable
internal fun DuressSetting(viewModel: DuressViewModel = hiltViewModel()) {
    val isSet by viewModel.isSet.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    // An outlined card that says what the code does, with the one button that sets or changes it.
    Surface(
        shape = CardShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(if (isSet) R.string.settings_duress_on else R.string.settings_duress_off),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PressOutlinedButton(onClick = { editing = true }) {
                Icon(Symbols.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    stringResource(if (isSet) R.string.duress_change else R.string.duress_set),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
    var removing by remember { mutableStateOf(false) }
    if (editing) {
        val close = {
            editing = false
            viewModel.dismissed()
        }
        DuressSheet(
            isSet = isSet,
            failed = failed,
            onSave = { viewModel.save(it, close) },
            onRemove = {
                close()
                removing = true
            },
            onDismiss = close
        )
    }
    if (removing) {
        DuressRemoveSheet(
            onConfirm = {
                viewModel.remove()
                removing = false
            },
            onDismiss = { removing = false }
        )
    }
}

/** Removing the code can't be taken back unnoticed, so it confirms in its own danger sheet. */
@Composable
internal fun DuressRemoveSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DangerSheet(
        icon = Symbols.Password,
        title = stringResource(R.string.duress_remove_title),
        body = stringResource(R.string.duress_remove_body),
        confirm = stringResource(R.string.duress_remove),
        busyLabel = stringResource(R.string.duress_remove),
        busy = false,
        canConfirm = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

/** Sets or changes the code in a sheet (oikos: no centred dialogs); removing it is the last row. */
@Composable
internal fun DuressSheet(
    isSet: Boolean,
    failed: Boolean,
    onSave: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    val mismatch = again.isNotEmpty() && again != code
    val colors = MaterialTheme.colorScheme
    ModalSheet(onDismissRequest = onDismiss, sheetState = rememberFullSheetState()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            Icon(Symbols.Password, contentDescription = null, tint = colors.primary)
            Text(
                stringResource(R.string.duress_title),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(stringResource(R.string.duress_body), color = colors.onSurfaceVariant)
            CodeField(code, R.string.duress_code) { code = it }
            CodeField(again, R.string.duress_code_again, isError = mismatch) { again = it }
            val note = when {
                failed -> R.string.duress_save_failed
                mismatch -> R.string.duress_mismatch
                else -> R.string.duress_rules
            }
            Text(
                text = stringResource(note),
                style = MaterialTheme.typography.bodySmall,
                color = if (failed || mismatch) colors.error else colors.onSurfaceVariant
            )
            PressButton(
                onClick = { onSave(code) },
                enabled = CodeHash.isValid(code) && again == code,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(stringResource(R.string.save)) }
            if (isSet) {
                PressTextButton(
                    onClick = onRemove,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.duress_remove)) }
            }
        }
    }
}

@Composable
private fun CodeField(value: String, @StringRes label: Int, isError: Boolean = false, onChange: (String) -> Unit) {
    OutlinedSecureTextField(
        state = rememberMirroredFieldState(value, onChange),
        label = { Text(stringResource(label)) },
        isError = isError,
        inputTransformation = DigitsOnly,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
    )
}

/** Digits only, at most the code's length: anything else typed or pasted is refused. */
private val DigitsOnly = InputTransformation.maxLength(CodeHash.MAX_LENGTH).then {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}
