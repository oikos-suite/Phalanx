package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.PressTonalButton
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.raised

private const val COLUMNS = 3

/** How many photos and videos show here: three rows of the grid. The rest open in the gallery. */
private const val MEDIA_CAP = 9

/** How many files show here, newest first. */
private const val FILES_CAP = 5

/** The room's media split for the two sections, newest first. */
internal class SharedMedia(val visual: List<TimelineEntry.Message>, val files: List<TimelineEntry.Message>)

internal fun sharedMediaOf(media: List<TimelineEntry.Message>?) = SharedMedia(
    visual = media.orEmpty().filter { it.body is MessageBody.Image || it.body is MessageBody.Video },
    files = media.orEmpty().filter { it.body is MessageBody.File || it.body is MessageBody.Audio }
)

/**
 * The newest of what the gallery has loaded, [media] null while it opens. Nothing pages from here:
 * "Show all" opens the gallery screen, which loads older pages as it is scrolled. A kind the chat
 * has none of takes no room at all; one whose older half is still unread ([hasMore]) is a row that
 * opens the gallery on it.
 */
internal fun LazyListScope.mediaSections(
    media: List<TimelineEntry.Message>?,
    hasMore: Boolean,
    onShowAll: (files: Boolean) -> Unit,
    onOpen: (TimelineEntry.Message) -> Unit
) {
    if (media == null) {
        item(key = "media-title") { DetailsSectionTitle(R.string.details_media) }
        item(key = "media-placeholder") { GridPlaceholder() }
        return
    }
    val shared = sharedMediaOf(media)
    if (shared.visual.isNotEmpty()) {
        val newest = shared.visual.take(MEDIA_CAP)
        item(key = "media-title") { DetailsSectionTitle(R.string.details_media) }
        item(key = "media-mosaic") { MediaMosaic(newest.map { it.body }) { onOpen(newest[it]) } }
        if (shared.visual.size > MEDIA_CAP || hasMore) {
            item(key = "media-all") { ShowAllButton { onShowAll(false) } }
        }
    }
    if (shared.files.isNotEmpty()) {
        val files = shared.files.take(FILES_CAP)
        item(key = "files-title") { DetailsSectionTitle(R.string.details_files) }
        itemsIndexed(files, key = { _, message -> "file-${message.id}" }) { index, message ->
            FileRow(message, segmentedShape(index, files.size)) { onOpen(message) }
            Spacer(Modifier.height(SegmentGap))
        }
        if (shared.files.size > FILES_CAP || hasMore) {
            item(key = "files-all") { ShowAllButton { onShowAll(true) } }
        }
    }
    val older = if (hasMore) {
        listOfNotNull(false.takeIf { shared.visual.isEmpty() }, true.takeIf { shared.files.isEmpty() })
    } else {
        emptyList()
    }
    if (older.isNotEmpty()) item(key = "media-older") { OlderMedia(older, onShowAll) }
}

/** What the recent messages have none of, each kind a door to the gallery, which reads further back. */
@Composable
private fun OlderMedia(kinds: List<Boolean>, onShowAll: (files: Boolean) -> Unit) {
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        kinds.forEachIndexed { index, files ->
            SegmentedRow(
                headline = stringResource(if (files) R.string.details_files else R.string.details_media),
                supporting = stringResource(R.string.details_none_recent),
                shape = segmentedShape(index, kinds.size),
                interaction = Modifier.clickable(role = Role.Button) { onShowAll(files) },
                leading = { Icon(if (files) Symbols.InsertDriveFile else Symbols.Image, contentDescription = null) },
                trailing = { Icon(Symbols.KeyboardArrowRight, contentDescription = null) }
            )
        }
    }
}

@Composable
private fun ShowAllButton(onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), Alignment.Center) {
        PressTonalButton(onClick = onClick) { Text(stringResource(R.string.details_show_all)) }
    }
}

/** Tiles in the grid's shape, so the section doesn't jump when the thumbnails arrive. */
@Composable
private fun GridPlaceholder() {
    val description = stringResource(R.string.loading)
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(COLUMNS) {
            Surface(
                shape = MediumShape,
                color = MaterialTheme.colorScheme.raised,
                modifier = Modifier.weight(1f).aspectRatio(1f)
            ) {}
        }
    }
}
