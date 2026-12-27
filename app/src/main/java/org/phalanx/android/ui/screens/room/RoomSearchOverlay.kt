package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.SearchField
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.backPreview
import org.phalanx.android.ui.components.itemMotion
import org.phalanx.android.ui.components.rememberBackPreview
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.screens.search.HitRow
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.page

/**
 * Search inside the open conversation, over the whole screen: a field at the top and this
 * conversation's matching messages under it. Picking one closes the search and scrolls the
 * conversation to it.
 */
@Composable
internal fun RoomSearchOverlay(
    visible: Boolean,
    roomIds: Set<String>,
    search: RoomSearchViewModel,
    onPick: (eventId: String) -> Unit,
    onClose: () -> Unit
) {
    LaunchedEffect(visible, roomIds) { if (visible) search.start(roomIds) else search.stop() }
    val back = rememberBackPreview(visible, onClose)
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motion.defaultEffectsSpec()) + slideInVertically(motion.defaultSpatialSpec()) { -it / RISE },
        exit = fadeOut(motion.fastEffectsSpec()) + slideOutVertically(motion.fastSpatialSpec()) { -it / RISE }
    ) {
        Surface(Modifier.fillMaxSize().backPreview(back), color = MaterialTheme.colorScheme.page) {
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
                val query by search.query.collectAsStateWithLifecycle()
                SearchField(
                    query,
                    search::onQueryChange,
                    R.string.room_search_hint,
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    onBack = onClose
                )
                Results(search, onPick = {
                    onPick(it)
                    onClose()
                })
            }
        }
    }
}

@Composable
private fun Results(search: RoomSearchViewModel, onPick: (String) -> Unit) {
    val query by search.query.collectAsStateWithLifecycle()
    val results by search.results.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(SegmentGap),
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            query.isBlank() -> note(R.string.room_search_title, R.string.room_search_scope)
            results.failed -> note(R.string.search_failed, failed = true)
            results.hits.isEmpty() && results.endReached && !results.loading ->
                note(R.string.room_search_none, R.string.search_scope)
            else -> itemsIndexed(results.hits, key = { _, hit -> hit.eventId }) { index, hit ->
                HitRow(hit, null, query, segmentedShape(index, results.hits.size), itemMotion()) { onPick(hit.eventId) }
            }
        }
        if (query.isNotBlank() && results.loading) {
            item(key = "loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { LoadingIndicator() }
            }
        }
    }
}

private fun LazyListScope.note(@StringRes title: Int, @StringRes hint: Int? = null, failed: Boolean = false) =
    item(key = "note") {
        EmptyState(
            if (failed) Symbols.ErrorOutline else Symbols.Search,
            stringResource(title),
            hint = hint?.let { stringResource(it) }
        )
    }

private const val RISE = 8
