package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.theme.control

/**
 * One shape for everything the app asks (oikos: a sheet, never a centred dialog): the subject's
 * mark, the question, what it means, any [fields] it needs, then full-width answers, [confirm] over
 * the [other] way out. [danger] turns the mark and the button red for what can't be taken back. While not
 * [closable], only an answer closes it.
 */
@Composable
internal fun AskSheet(
    icon: ImageVector,
    title: String,
    onDismiss: () -> Unit,
    confirm: SheetAnswer? = null,
    other: SheetAnswer? = null,
    body: String? = null,
    danger: Boolean = false,
    closable: Boolean = true,
    fields: @Composable ColumnScope.() -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val held by rememberUpdatedState(!closable)
    val sheet = rememberFullSheetState(confirmValueChange = { it != SheetValue.Hidden || !held })
    ModalSheet(onDismissRequest = { if (closable) onDismiss() }, sheetState = sheet) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            Surface(
                shape = MarkShape,
                color = if (danger) colors.errorContainer else colors.primaryContainer,
                contentColor = if (danger) colors.onErrorContainer else colors.onPrimaryContainer
            ) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null) }
            }
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            body?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant) }
            fields()
            confirm?.let { ConfirmButton(it, danger) }
            other?.let {
                PressTonalButton(
                    onClick = it.onClick,
                    enabled = it.enabled,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = colors.control),
                    modifier = Modifier.fillMaxWidth().height(AnswerHeight)
                ) { Text(it.label) }
            }
        }
    }
}

@Composable
private fun ConfirmButton(answer: SheetAnswer, danger: Boolean) {
    val colors = MaterialTheme.colorScheme
    PressButton(
        onClick = answer.onClick,
        enabled = answer.enabled && !answer.busy,
        colors = if (danger) {
            ButtonDefaults.buttonColors(containerColor = colors.errorContainer, contentColor = colors.onErrorContainer)
        } else {
            ButtonDefaults.buttonColors()
        },
        modifier = Modifier.fillMaxWidth().height(AnswerHeight)
    ) {
        if (answer.busy) {
            LoadingIndicator(Modifier.size(24.dp), color = if (danger) colors.onErrorContainer else colors.onPrimary)
        }
        Text(answer.label, modifier = Modifier.padding(start = if (answer.busy) 8.dp else 0.dp))
    }
}

private val AnswerHeight = 56.dp
private val MarkShape = RoundedCornerShape(18.dp)
