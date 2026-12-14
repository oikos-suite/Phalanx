package org.phalanx.android.ui.screens.room

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.repository.MessageHit
import org.phalanx.android.ui.components.BackButton
import org.phalanx.android.ui.components.backPreview
import org.phalanx.android.ui.components.rememberBackPreview
import org.phalanx.android.ui.screens.search.highlight
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols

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
        Surface(Modifier.fillMaxSize().backPreview(back), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
                SearchField(search, onClose)
                Results(search, onPick = {
                    onPick(it)
                    onClose()
                })
            }
        }
    }
}

@Composable
private fun SearchField(search: RoomSearchViewModel, onClose: () -> Unit) {
    val query by search.query.collectAsStateWithLifecycle()
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackButton(onClose)
        TextField(
            value = query,
            onValueChange = search::onQueryChange,
            singleLine = true,
            shape = CircleShape,
            placeholder = { Text(stringResource(R.string.room_search_hint)) },
            leadingIcon = { Icon(Symbols.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { search.onQueryChange("") }) {
                        Icon(Symbols.Close, contentDescription = stringResource(R.string.room_search_clear))
                    }
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.weight(1f).height(52.dp).focusRequester(focus)
        )
    }
}

@Composable
private fun Results(search: RoomSearchViewModel, onPick: (String) -> Unit) {
    val query by search.query.collectAsStateWithLifecycle()
    val results by search.results.collectAsStateWithLifecycle()
    val note = when {
        query.isBlank() -> R.string.room_search_scope
        results.failed -> R.string.search_failed
        results.hits.isEmpty() && results.endReached && !results.loading -> R.string.room_search_none
        else -> null
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        note?.let { item(key = "note") { Note(stringResource(it)) } }
        if (query.isNotBlank()) {
            items(results.hits, key = { it.eventId }) { hit ->
                HitCard(hit, query, Modifier.animateItem()) { onPick(hit.eventId) }
            }
        }
        if (query.isNotBlank() && results.loading) {
            item(key = "loading") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { LoadingIndicator() }
            }
        }
    }
}

/** One match: who said it and when, then the message with the words found marked. */
@Composable
private fun HitCard(hit: MessageHit, query: String, modifier: Modifier, onClick: () -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Surface(shape = CardShape, color = colors.surfaceContainer, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    hit.senderName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    DateUtils.getRelativeTimeSpanString(context, hit.timestampMillis).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
            Text(
                highlight(summaryOf(hit.body), query),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp)
    )
}

private const val RISE = 8
