package org.phalanx.android.ui.screens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.repository.MessageHit
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.SectionLabel
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.screens.details.FileTile
import org.phalanx.android.ui.screens.details.MosaicRow
import org.phalanx.android.ui.screens.room.summaryOf
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceIcon
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

private const val PREVIEW_COUNT = 4
private const val COLUMNS = 3

@Suppress("LongParameterList")
@Composable
internal fun SearchResultsList(
    query: String,
    category: SearchCategory,
    results: SearchResults,
    onOpenRoom: (String) -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    onOpenFile: (MessageHit) -> Unit,
    onShowCategory: (SearchCategory) -> Unit,
    onLoadMore: () -> Unit
) {
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    val found = results.messages.size + results.media.size + results.files.size
    LaunchedEffect(nearEnd, found, results.endReached) {
        if (nearEnd && !results.endReached && query.isNotBlank()) onLoadMore()
    }
    val all = category == SearchCategory.All
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
        modifier = Modifier.fillMaxSize().imePadding().navigationBarsPadding()
    ) {
        if (query.isBlank()) {
            item(key = "intro") {
                val hint = stringResource(R.string.search_intro)
                EmptyState(Symbols.Search, stringResource(R.string.search_intro_title), rowMotion(), hint)
            }
            return@LazyColumn
        }
        if (all || category == SearchCategory.Chats) {
            val more = { onShowCategory(SearchCategory.Chats) }
            section(R.string.search_chats, results.chats, all, more, { "c-${it.id}" }) { chat, shape ->
                SegmentedRow(
                    headline = highlight(chat.name, query),
                    shape = shape,
                    interaction = Modifier.clickable { onOpenRoom(chat.id) },
                    leading = { MatrixAvatar(chat.name, chat.avatar, 40.dp, shape = faceShape(chat.isDirect)) },
                    trailing = chat.bridge?.let { bridge -> { SourceIcon(RoomSource.Network(bridge), 20.dp) } }
                )
            }
        }
        if (all || category == SearchCategory.Messages) {
            val more = { onShowCategory(SearchCategory.Messages) }
            section(R.string.search_messages, results.messages, all, more, { "m-${it.eventId}" }) { hit, shape ->
                HitRow(hit, results.roomNames[hit.roomId], query, shape) { onOpenMessage(hit.roomId, hit.eventId) }
            }
        }
        if (all || category == SearchCategory.Media) {
            val shown = if (all) results.media.take(COLUMNS) else results.media
            if (shown.isNotEmpty()) {
                item(key = "media-title") {
                    val more = all && results.media.size > COLUMNS
                    Title(R.string.search_media, more, rowMotion()) { onShowCategory(SearchCategory.Media) }
                }
                val rows = shown.chunked(COLUMNS)
                itemsIndexed(rows, key = { _, row -> "media-${row.first().eventId}" }) { index, row ->
                    Box(rowMotion()) {
                        MosaicRow(row.map { it.body }, first = index == 0, last = index == rows.lastIndex) { at ->
                            onOpenMessage(row[at].roomId, row[at].eventId)
                        }
                    }
                }
            }
        }
        if (all || category == SearchCategory.Files) {
            val more = { onShowCategory(SearchCategory.Files) }
            section(R.string.search_files, results.files, all, more, { "f-${it.eventId}" }) { hit, shape ->
                SegmentedRow(
                    headline = highlight(summaryOf(hit.body), query),
                    shape = shape,
                    interaction = Modifier.clickable { onOpenFile(hit) },
                    supporting = origin(hit.senderName, results.roomNames[hit.roomId]),
                    leading = { FileTile(hit.body) }
                )
            }
        }
        item(key = "footer") {
            val motion = rowMotion()
            when {
                results.loading -> Box(motion.fillMaxWidth().padding(24.dp), Alignment.Center) {
                    LoadingIndicator(Modifier.size(40.dp))
                }
                results.chats.isEmpty() && found == 0 ->
                    EmptyState(
                        Symbols.Search,
                        stringResource(R.string.search_none),
                        motion,
                        hint = stringResource(R.string.search_scope)
                    )
                else -> Note(stringResource(R.string.search_scope), motion)
            }
        }
    }
}

/** Up to [PREVIEW_COUNT] rows under "All", everything in the kind's own tab, as one card cut into strips. */
@Suppress("LongParameterList")
private fun <T> LazyListScope.section(
    title: Int,
    rows: List<T>,
    preview: Boolean,
    onMore: () -> Unit,
    key: (T) -> String,
    row: @Composable (T, Shape) -> Unit
) {
    if (rows.isEmpty()) return
    val shown = if (preview) rows.take(PREVIEW_COUNT) else rows
    item(key = "title-$title") { Title(title, preview && rows.size > PREVIEW_COUNT, rowMotion(), onMore) }
    itemsIndexed(shown, key = { _, item -> key(item) }) { index, item ->
        Box(rowMotion()) { row(item, segmentedShape(index, shown.size)) }
    }
}

/** Results fade in and slide into place as they arrive or the query narrows them, instead of jumping. */
@Composable
private fun LazyItemScope.rowMotion(): Modifier {
    val motion = MaterialTheme.motionScheme
    return Modifier.animateItem(
        fadeInSpec = motion.defaultEffectsSpec(),
        placementSpec = motion.defaultSpatialSpec(),
        fadeOutSpec = motion.fastEffectsSpec()
    )
}

@Composable
private fun Title(title: Int, more: Boolean, modifier: Modifier, onMore: () -> Unit) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionLabel(stringResource(title), Modifier.weight(1f))
        if (more) PressTextButton(onClick = onMore) { Text(stringResource(R.string.details_show_all)) }
    }
}

@Composable
private fun Note(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
    )
}
