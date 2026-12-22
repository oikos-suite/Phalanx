package org.phalanx.android.ui.screens.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.Bookmark
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.GlassScaffold
import org.phalanx.android.ui.components.SavedMessageCard
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.ShortDates
import org.phalanx.android.ui.components.dateLocale
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.theme.Symbols

/** Every saved message, newest first: one opens in its room, or is removed. */
@Composable
fun BookmarksScreen(
    onBack: () -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    viewModel: BookmarksViewModel = hiltViewModel()
) {
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    BookmarksLayout(bookmarks, chats, failed, onBack, onOpenMessage, onRemove = viewModel::remove)
}

/** The saved messages from what [BookmarksScreen] collects; [failed] when they could not sync. */
@Composable
internal fun BookmarksLayout(
    bookmarks: List<Bookmark>,
    /** By room ID, for the faces. */
    chats: Map<String, RoomSummary>,
    failed: Boolean,
    onBack: () -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    onRemove: (eventId: String) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motion = MaterialTheme.motionScheme
    val intro = rememberIntro()
    GlassScaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.bookmarks_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (failed) {
                item(key = "failed") {
                    Text(
                        text = stringResource(R.string.bookmarks_sync_failed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            if (bookmarks.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        Symbols.Bookmark,
                        stringResource(R.string.bookmarks_empty),
                        hint = stringResource(R.string.bookmarks_empty_hint)
                    )
                }
            }
            itemsIndexed(bookmarks, key = { _, bookmark -> bookmark.eventId }) { index, bookmark ->
                SavedMessageCard(
                    face = bookmark.roomName.ifBlank { bookmark.senderName },
                    place = bookmark.roomName.ifBlank { stringResource(R.string.bookmarks_title) },
                    text = bookmark.preview.ifBlank { stringResource(R.string.bookmarks_other_device) },
                    chat = chats[bookmark.roomId],
                    meta = listOf(bookmark.senderName, savedAt(bookmark)).filter { it.isNotBlank() }
                        .joinToString(" ${stringResource(R.string.dot_separator)} "),
                    action = {
                        IconButton(onClick = { onRemove(bookmark.eventId) }) {
                            Icon(
                                Symbols.BookmarkFilled,
                                contentDescription = stringResource(R.string.bookmarks_remove),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    onClick = { onOpenMessage(bookmark.roomId, bookmark.eventId) },
                    // A removed message folds away and the rest close the gap.
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = motion.defaultEffectsSpec(),
                            placementSpec = motion.defaultSpatialSpec(),
                            fadeOutSpec = motion.fastEffectsSpec()
                        )
                        .listEntrance(index, intro)
                )
            }
        }
    }
}

@Composable
private fun savedAt(bookmark: Bookmark): String = ShortDates.date(bookmark.savedAtMillis, dateLocale())
