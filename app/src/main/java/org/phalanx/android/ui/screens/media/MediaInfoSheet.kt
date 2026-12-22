package org.phalanx.android.ui.screens.media

import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.PlainMenuItem
import org.phalanx.android.ui.components.SheetTitle
import org.phalanx.android.ui.theme.Symbols

/**
 * What the viewer's info button shows of a photo or video: what is known about the file, then
 * other ways to use it. [onJumpTo] is null while the message is still sending.
 */
@Composable
internal fun MediaInfoSheet(
    entry: TimelineEntry.Message,
    onDismiss: () -> Unit,
    onOpenWith: () -> Unit,
    onForward: (() -> Unit)?,
    onJumpTo: (() -> Unit)?
) {
    ModalSheet(onDismissRequest = onDismiss) {
        SheetTitle(stringResource(R.string.media_info))
        // What is known, the name of each on the left and its value on the right.
        detailsOf(entry).forEach { (label, value) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        PlainMenuItem(Symbols.OpenInNew, stringResource(R.string.media_open_with), onOpenWith)
        onForward?.let { PlainMenuItem(Symbols.Forward, stringResource(R.string.action_forward), it) }
        onJumpTo?.let { PlainMenuItem(Symbols.Chat, stringResource(R.string.media_jump_to_message), it) }
        Spacer(Modifier.height(16.dp))
    }
}

/** Only what the message says; nothing is shown for what its sender left out. */
@Composable
private fun detailsOf(entry: TimelineEntry.Message): List<Pair<Int, String>> {
    val context = LocalContext.current
    val body = entry.body
    val file = body.fileOf() ?: return emptyList()
    val (width, height) = when (body) {
        is MessageBody.Image -> body.width to body.height
        is MessageBody.Video -> body.width to body.height
        else -> null to null
    }
    val size = when (body) {
        is MessageBody.Image -> body.sizeBytes
        is MessageBody.Video -> body.sizeBytes
        else -> null
    }
    val duration = (body as? MessageBody.Video)?.durationMillis
    val date = DateUtils.formatDateTime(
        context,
        entry.timestampMillis,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_YEAR
    )
    return listOfNotNull(
        R.string.media_info_name to file.filename,
        file.mimeType?.let { R.string.media_info_type to formatOf(it) },
        size?.let { R.string.media_info_size to Formatter.formatShortFileSize(context, it) },
        if (width != null && height != null) {
            R.string.media_info_dimensions to stringResource(R.string.media_info_dimensions_value, width, height)
        } else {
            null
        },
        duration?.let { R.string.media_info_duration to DateUtils.formatElapsedTime(it / MILLIS_PER_SECOND) },
        R.string.media_info_sender to entry.senderName,
        R.string.media_info_date to date
    )
}

/** The format as people name it: "JPEG" for image/jpeg. */
private fun formatOf(mimeType: String): String =
    mimeType.substringAfter('/').removePrefix("x-").substringBefore('+').uppercase()

private const val MILLIS_PER_SECOND = 1000L
