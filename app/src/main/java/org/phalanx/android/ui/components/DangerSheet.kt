package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R

/**
 * One shape for every action that can't be taken back (oikos: destructive actions confirm in a
 * sheet, never a centred dialog): what it is, what it costs, any [fields] it needs, then a
 * full-width button in error-container above Cancel. It cannot be swiped away while [busy].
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
) {
    val colors = MaterialTheme.colorScheme
    val working by rememberUpdatedState(busy)
    val sheet = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden || !working }
    )
    ModalSheet(onDismissRequest = { if (!busy) onDismiss() }, sheetState = sheet) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer
            ) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null) }
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
            fields()
            PressButton(
                onClick = onConfirm,
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.errorContainer,
                    contentColor = colors.onErrorContainer
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (busy) {
                    LoadingIndicator(Modifier.size(24.dp), color = colors.onErrorContainer)
                    Text(busyLabel, modifier = Modifier.padding(start = 8.dp))
                } else {
                    Text(confirm)
                }
            }
            PressTonalButton(
                onClick = onDismiss,
                enabled = !busy,
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = colors.surfaceContainerHighest),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text(stringResource(R.string.account_cancel)) }
        }
    }
}
