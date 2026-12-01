package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/** How far the dock's search pill sits above the navigation bar, centre to edge, for the search reveal. */
internal val DockCentreFromBottom = 46.dp

/**
 * The room list's floating dock, as in Wanda: a wide search pill under the thumb and a round
 * button for the reminders, over a fade so rows scrolling under it do not clash with it.
 */
@Composable
internal fun HomeDock(reminders: Int, onSearch: () -> Unit, onOpenReminders: () -> Unit) {
    val surface = MaterialTheme.colorScheme.surface
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, surface, surface)))
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            SearchPill(onSearch, Modifier.weight(1f))
            RemindersButton(reminders, onOpenReminders)
        }
    }
}

@Composable
private fun SearchPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surfaceContainerHighest,
        contentColor = colors.onSurfaceVariant,
        shadowElevation = 6.dp,
        interactionSource = interaction,
        modifier = modifier.height(DockHeight).pressSink(interaction)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Icon(Symbols.Search, contentDescription = null, tint = colors.onSurface)
            Text(stringResource(R.string.roomlist_dock_search), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun RemindersButton(count: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val title = stringResource(R.string.reminders_title)
    val description = if (count > 0) {
        title + ", " + pluralStringResource(R.plurals.roomlist_dock_reminders, count, count)
    } else {
        title
    }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surfaceContainerHighest,
        contentColor = colors.onSurface,
        shadowElevation = 6.dp,
        interactionSource = interaction,
        modifier = Modifier
            .size(DockHeight)
            .pressSink(interaction)
            .semantics { contentDescription = description }
    ) {
        Box(contentAlignment = Alignment.Center) {
            BadgedBox(badge = { if (count > 0) Badge { Text(count.toString()) } }) {
                Icon(Symbols.AlarmOn, contentDescription = null)
            }
        }
    }
}

private val DockHeight = 60.dp
