package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.core.emoji.EmojiGroup
import org.phalanx.android.core.emoji.NamedEmoji
import org.phalanx.android.core.emoji.matching
import org.phalanx.android.ui.components.EmptyState
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.SearchField
import org.phalanx.android.ui.components.SectionLabel
import org.phalanx.android.ui.components.SheetTitle
import org.phalanx.android.ui.components.rememberFullSheetState
import org.phalanx.android.ui.theme.Symbols

/**
 * Reacts with any emoji, not just the quick ones: all of them by group, a bar to jump between groups
 * and a field that finds one by name. An emoji typed in that field is taken as it is, which is how a
 * skin tone is reached. [groups] is null while they are read.
 */
@Composable
internal fun EmojiPickerSheet(
    groups: Map<EmojiGroup, List<NamedEmoji>>?,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val found = remember(groups, query) { groups?.matching(query).orEmpty() }
    ModalSheet(onDismissRequest = onDismiss, sheetState = rememberFullSheetState()) {
        // One height whatever is found, so the sheet doesn't jump under the finger while typing.
        Column(Modifier.fillMaxHeight(HEIGHT)) {
            SheetTitle(stringResource(R.string.reaction_pick_title))
            SearchField(
                query,
                { typed -> if (typed.isSingleEmoji()) onPick(typed) else query = typed },
                R.string.reaction_pick_search,
                Modifier.padding(horizontal = 16.dp)
            )
            when {
                groups == null -> Box(Modifier.fillMaxSize(), Alignment.Center) { LoadingIndicator() }
                query.isBlank() -> AllEmoji(groups, onPick)
                found.isEmpty() -> EmptyState(Symbols.Search, stringResource(R.string.reaction_pick_none))
                else -> EmojiGrid(rememberLazyGridState()) {
                    items(found, key = { it.emoji }) { EmojiButton(it.emoji) { onPick(it.emoji) } }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.AllEmoji(groups: Map<EmojiGroup, List<NamedEmoji>>, onPick: (String) -> Unit) {
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    // Where each group's title sits in the grid: after every earlier group and its title.
    val starts = remember(groups) {
        groups.values.runningFold(0) { at, emoji -> at + emoji.size + 1 }.dropLast(1)
    }
    val shown by remember(starts) {
        derivedStateOf { starts.indexOfLast { it <= grid.firstVisibleItemIndex }.coerceAtLeast(0) }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        groups.entries.forEachIndexed { index, (group, emoji) ->
            GroupButton(emoji.first().emoji, group, selected = index == shown, Modifier.weight(1f)) {
                scope.launch { grid.scrollToItem(starts[index]) }
            }
        }
    }
    EmojiGrid(grid, Modifier.weight(1f)) {
        groups.forEach { (group, emoji) ->
            item(key = group, span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(group.label)) }
            items(emoji, key = { it.emoji }) { EmojiButton(it.emoji) { onPick(it.emoji) } }
        }
    }
}

@Composable
private fun EmojiGrid(state: LazyGridState, modifier: Modifier = Modifier, content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(CELL),
        state = state,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        modifier = modifier.fillMaxWidth().imePadding().navigationBarsPadding(),
        content = content
    )
}

@Composable
private fun EmojiButton(emoji: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(CELL).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
    ) { Text(emoji, style = MaterialTheme.typography.headlineSmall) }
}

/** A group's first emoji stands for it; the one being read sits on the accent. */
@Composable
private fun GroupButton(
    emoji: String,
    group: EmojiGroup,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ground by animateColorAsState(
        if (selected) colors.secondaryContainer else Color.Transparent,
        MaterialTheme.motionScheme.fastEffectsSpec()
    )
    val name = stringResource(group.label)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(ground)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = name
                this.selected = selected
                role = Role.Tab
                onClick {
                    onClick()
                    true
                }
            }
    ) { Text(emoji, style = MaterialTheme.typography.titleMedium) }
}

@get:StringRes
private val EmojiGroup.label: Int
    get() = when (this) {
        EmojiGroup.Smileys -> R.string.emoji_smileys
        EmojiGroup.People -> R.string.emoji_people
        EmojiGroup.Nature -> R.string.emoji_nature
        EmojiGroup.Food -> R.string.emoji_food
        EmojiGroup.Travel -> R.string.emoji_travel
        EmojiGroup.Activities -> R.string.emoji_activities
        EmojiGroup.Objects -> R.string.emoji_objects
        EmojiGroup.Symbols -> R.string.emoji_symbols
        EmojiGroup.Flags -> R.string.emoji_flags
    }

private val CELL = 48.dp
private const val HEIGHT = 0.8f
