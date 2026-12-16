package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.model.UserTrust
import org.phalanx.android.ui.components.CopyIdChip
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.navigation.sharedFace
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

/**
 * The conversation's face: its avatar large, the name, who is in it and whether it is encrypted on
 * one line, whether the person is verified, their Matrix ID to copy, then its quick buttons.
 */
@Composable
internal fun DetailsHeader(
    room: RoomSummary,
    trust: UserTrust?,
    translating: Boolean?,
    onFavourite: (Boolean) -> Unit,
    onUnread: (Boolean) -> Unit,
    onPinned: () -> Unit,
    onTranslate: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val person = room.isDirect
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MatrixAvatar(
            name = room.name,
            media = room.avatar,
            size = 112.dp,
            modifier = Modifier.sharedFace(room.id),
            shape = faceShape(room.isDirect),
            textStyle = MaterialTheme.typography.displaySmall
        )
        Text(
            text = room.name,
            style = MaterialTheme.typography.headlineMediumEmphasized,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, start = 24.dp, end = 24.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val line = MaterialTheme.typography.bodyMedium
            if (!person) {
                val count = room.memberCount
                Text(
                    pluralStringResource(R.plurals.details_members, count.toInt(), count),
                    style = line,
                    color = colors.onSurfaceVariant
                )
                if (room.isEncrypted) {
                    Text(stringResource(R.string.dot_separator), style = line, color = colors.onSurfaceVariant)
                }
            }
            if (room.isEncrypted) {
                Icon(
                    Symbols.Lock,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(stringResource(R.string.details_encrypted), style = line, color = colors.onSurfaceVariant)
            }
        }
        trust?.let { TrustChip(it) }
        room.dmUserId?.let { CopyIdChip(it, stringResource(R.string.profile_copy_their_id), outlined = true) }
        room.topic?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 4,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
        QuickButtons(room, translating, onFavourite, onUnread, onPinned, onTranslate)
    }
}

/** Verified in the primary container, a changed identity in the error one. */
@Composable
private fun TrustChip(trust: UserTrust) {
    val colors = MaterialTheme.colorScheme
    when (trust) {
        UserTrust.Verified ->
            InfoChip(
                Symbols.VerifiedUser,
                stringResource(R.string.trust_verified),
                colors.primaryContainer,
                colors.onPrimaryContainer
            )
        UserTrust.Unverified -> InfoChip(Symbols.Shield, stringResource(R.string.trust_unverified))
        UserTrust.Changed ->
            InfoChip(
                Symbols.GppMaybe,
                stringResource(R.string.trust_changed_short),
                colors.errorContainer,
                colors.onErrorContainer
            )
    }
}

@Composable
private fun InfoChip(
    icon: ImageVector,
    label: String,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(shape = CircleShape, color = container, contentColor = content, modifier = Modifier.heightIn(min = 28.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
