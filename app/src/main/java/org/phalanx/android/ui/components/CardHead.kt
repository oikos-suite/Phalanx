package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.ui.theme.faceShape

/**
 * The head of every card about a chat or a message: the face it is about, its [name], and under it
 * [meta], a few words on where or when, in [metaColor] when they matter most. One layout for all of
 * them, so a reminder, a saved message and what waits for an answer read the same way.
 */
@Composable
internal fun CardHead(
    name: String,
    modifier: Modifier = Modifier,
    /** Whose initials stand in for a missing [avatar], when not the [name]'s. */
    face: String = name,
    avatar: MediaRef? = null,
    /** A person rather than a group: their face is round. */
    person: Boolean = true,
    meta: String? = null,
    metaColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    /** Before [meta]; [ringing] shakes it, for a reminder about to go off. */
    metaIcon: ImageVector? = null,
    ringing: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        MatrixAvatar(name = face, media = avatar, size = 40.dp, shape = faceShape(person))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            meta?.let {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    metaIcon?.let { icon ->
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = metaColor,
                            modifier = Modifier.size(16.dp).ringing(ringing)
                        )
                    }
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = metaColor)
                }
            }
        }
        trailing?.invoke()
    }
}
