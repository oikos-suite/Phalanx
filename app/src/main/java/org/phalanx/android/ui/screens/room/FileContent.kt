package org.phalanx.android.ui.screens.room

import android.text.format.Formatter
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.ui.theme.Symbols

/** A document: its name and weight beside a disc; a tap opens it. */
@Composable
internal fun FileContent(
    body: MessageBody.File,
    onOpen: (MediaRef, String, String?) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .combinedClickable(onLongClick = onLongPress) { onOpen(body.media, body.filename, body.mimeType) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
            Icon(
                Symbols.InsertDriveFile,
                contentDescription = null,
                modifier = Modifier.padding(8.dp)
            )
        }
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = body.filename,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            body.sizeBytes?.let {
                Text(Formatter.formatShortFileSize(context, it), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Opens the user's maps app on the shared point. */
@Composable
internal fun LocationContent(body: MessageBody.Location, onLongPress: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val accent = LocalBubbleAccent.current.takeOrElse { LocalContentColor.current }
    Row(
        modifier = modifier
            .combinedClickable(onLongClick = onLongPress) { uriHandler.openUri(body.geoUri) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Symbols.LocationOn, contentDescription = null, tint = accent)
        Text(
            text = body.description ?: stringResource(R.string.timeline_kind_location),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
