package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.core.security.CodeHash
import org.phalanx.android.ui.components.AskSheet
import org.phalanx.android.ui.components.DangerSheet
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SheetAnswer
import org.phalanx.android.ui.components.fieldColors
import org.phalanx.android.ui.components.rememberMirroredFieldState
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols

/** The duress code's row, under app lock, which it needs; its sheet sets, changes or removes the code. */
@Composable
internal fun DuressSetting(shape: Shape, viewModel: DuressViewModel = hiltViewModel()) {
    val isSet by viewModel.isSet.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    SegmentedRow(
        headline = stringResource(R.string.settings_duress),
        supporting = stringResource(if (isSet) R.string.settings_duress_on else R.string.settings_duress_off),
        shape = shape,
        interaction = Modifier.clickable(role = Role.Button) { editing = true },
        trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) }
    )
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

/** Sets or changes the code, typed twice; removing it is the other way out. */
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
    AskSheet(
        icon = Symbols.Password,
        title = stringResource(R.string.settings_duress),
        body = stringResource(R.string.duress_body),
        onDismiss = onDismiss,
        confirm = SheetAnswer(
            stringResource(R.string.save),
            enabled = CodeHash.isValid(code) && again == code
        ) { onSave(code) },
        other = if (isSet) SheetAnswer(stringResource(R.string.duress_remove), onClick = onRemove) else null
    ) {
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
    }
}

@Composable
private fun CodeField(value: String, @StringRes label: Int, isError: Boolean = false, onChange: (String) -> Unit) {
    SecureTextField(
        state = rememberMirroredFieldState(value, onChange),
        label = { Text(stringResource(label)) },
        shape = MediumShape,
        colors = fieldColors(),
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
