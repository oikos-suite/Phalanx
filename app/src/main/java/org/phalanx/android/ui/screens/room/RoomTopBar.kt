package org.phalanx.android.ui.screens.room

import android.icu.text.ListFormatter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.BackButton
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.glass
import org.phalanx.android.ui.components.glassEdgeColor
import org.phalanx.android.ui.components.screenGlow
import org.phalanx.android.ui.navigation.sharedFace
import org.phalanx.android.ui.screens.people.sourceOf
import org.phalanx.android.ui.screens.roomlist.label
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

/** The room's avatar and name; both come from the room list, so they show before the timeline. */
@Composable
internal fun RoomTopBar(
    header: RoomSummary?,
    fallbackTitle: String?,
    onBack: () -> Unit,
    onOpenDetails: () -> Unit,
    /** Null hides the button: summaries are off in settings. */
    onSummarize: (() -> Unit)?,
    onSearch: () -> Unit,
    /** A person's thread over several networks: named under the title, so it is clear it is one. */
    thread: PersonThread? = null,
    /** "Léa is typing…" while someone is, in the chat's colour, in place of the subtitle. */
    typing: String? = null
) {
    val title = header?.name ?: fallbackTitle.orEmpty()
    // The bar paints the page's own ground and wash over its height: at rest it can't be told from
    // the page, and messages scrolling up pass under it instead of through the title.
    // With glass on, messages show through it blurred, the wash laid over the blur.
    val wash = LocalRoomTint.current.takeOrElse { MaterialTheme.colorScheme.primary }
    val glass = LocalPageGlass.current
    val edge = if (glass != null) glassEdgeColor() else Color.Transparent
    TopAppBar(
        modifier = Modifier
            .glass(glass, MaterialTheme.colorScheme.surfaceContainerHigh)
            .screenGlow(wash, opaque = glass == null)
            .drawBehind { drawRect(edge, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx())) },
        title = {
            // The whole title opens the conversation's details, as in other messengers.
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClickLabel = stringResource(R.string.room_action_details), onClick = onOpenDetails)
                    .padding(end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (title.isNotEmpty()) {
                    MatrixAvatar(
                        title,
                        header?.avatar,
                        42.dp,
                        modifier = header?.let { Modifier.sharedFace(it.id) } ?: Modifier,
                        shape = faceShape(header?.isDirect != false)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitle = typing ?: subtitleOf(header, thread)
                    if (subtitle != null) {
                        val tint = LocalRoomTint.current.takeOrElse { MaterialTheme.colorScheme.primary }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (typing != null) FontWeight.SemiBold else null,
                            color = if (typing != null) tint else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        navigationIcon = { BackButton(onBack) },
        actions = {
            if (onSummarize != null) {
                IconButton(onClick = onSummarize) {
                    Icon(Symbols.Summarize, contentDescription = stringResource(R.string.summary_action))
                }
            }
            IconButton(onClick = onSearch) {
                Icon(Symbols.Search, contentDescription = stringResource(R.string.room_search_hint))
            }
            IconButton(onClick = onOpenDetails) {
                Icon(Symbols.MoreVert, contentDescription = stringResource(R.string.room_action_details))
            }
        },
        // Clear over the ground painted above, so the wash runs on unbroken into the page.
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

/**
 * Under the name: the networks of a person's thread; else how many are in a group and where it
 * is ("4 members · WhatsApp"); else, for a one-to-one chat, its network when it is bridged.
 */
@Composable
private fun subtitleOf(room: RoomSummary?, thread: PersonThread?): String? = when {
    thread != null && thread.chats.size > 1 -> {
        val networks = thread.chats.map { stringResource(sourceOf(it).label) }
        stringResource(R.string.room_thread_subtitle, ListFormatter.getInstance().format(networks))
    }
    room == null -> null
    room.isDirect -> room.bridge?.let { stringResource(it.label) }
    else -> {
        val count = room.memberCount.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val members = pluralStringResource(R.plurals.details_members, count, count)
        val dot = stringResource(R.string.dot_separator)
        listOfNotNull(members, room.bridge?.let { stringResource(it.label) }).joinToString(" $dot ")
    }
}
