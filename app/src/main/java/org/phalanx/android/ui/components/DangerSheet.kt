package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.phalanx.android.R

/**
 * An [AskSheet] for an action that can't be taken back: what it is, what it costs, any [fields] it
 * needs, then its button in error-container above Cancel. It cannot be swiped away while [busy].
 */
@Composable
internal fun DangerSheet(
    icon: ImageVector,
    title: String,
    body: String,
    confirm: String,
    busyLabel: String,
    busy: Boolean,
    canConfirm: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    fields: @Composable ColumnScope.() -> Unit = {}
) = AskSheet(
    icon = icon,
    title = title,
    onDismiss = onDismiss,
    confirm = SheetAnswer(if (busy) busyLabel else confirm, enabled = canConfirm, busy = busy, onClick = onConfirm),
    other = SheetAnswer(stringResource(R.string.cancel), enabled = !busy, onClick = onDismiss),
    body = body,
    danger = true,
    closable = !busy,
    fields = fields
)
