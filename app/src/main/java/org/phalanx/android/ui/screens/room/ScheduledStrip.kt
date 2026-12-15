package org.phalanx.android.ui.screens.room

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.ScheduledMessage
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.theme.Symbols

/** This room's messages waiting to be sent, above the composer, each with "send now" and cancel. */
@Composable
internal fun ScheduledStrip(
    messages: List<ScheduledMessage>,
    onSendNow: (String) -> Unit,
    onCancel: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        messages.forEach { message -> ScheduledRow(message, onSendNow, onCancel) }
    }
}

@Composable
private fun ScheduledRow(message: ScheduledMessage, onSendNow: (String) -> Unit, onCancel: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val failed = message.failed
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (failed) colors.errorContainer else colors.surfaceContainer,
        contentColor = if (failed) colors.onErrorContainer else colors.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (failed) Symbols.ErrorOutline else Symbols.Schedule,
                contentDescription = null,
                tint = if (failed) colors.onErrorContainer else colors.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(Modifier.weight(1f)) {
                val time = DateUtils.formatDateTime(
                    context,
                    message.sendAtMillis,
                    DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_ALL
                )
                Text(
                    text = if (failed) {
                        stringResource(R.string.schedule_failed)
                    } else {
                        stringResource(R.string.schedule_at, time)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = if (failed) colors.onErrorContainer else colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PressOutlinedButton(
                onClick = { onSendNow(message.id) },
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Text(stringResource(R.string.schedule_send_now), style = MaterialTheme.typography.labelLarge)
            }
            IconButton(onClick = { onCancel(message.id) }) {
                Icon(Symbols.Close, contentDescription = stringResource(R.string.schedule_cancel))
            }
        }
    }
}
