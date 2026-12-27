package org.phalanx.android.ui.screens.details

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupScope
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.withToggleHaptic
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card

/** The two marks a conversation wears in the list, set under its face as one Expressive button group. */
@Composable
internal fun QuickButtons(
    room: RoomSummary,
    onFavourite: (Boolean) -> Unit,
    onUnread: (Boolean) -> Unit
) {
    // The group's content isn't composable: its icons are read here.
    val favourite = if (room.isFavourite) Symbols.Star else Symbols.StarOutline
    val unread = if (room.hasUnread) Symbols.MarkChatUnread else Symbols.MarkChatRead
    ButtonGroup(
        overflowIndicator = { menu -> ButtonGroupDefaults.OverflowIndicator(menu) },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quickToggle(favourite, R.string.details_favourite, room.isFavourite, onFavourite)
        quickToggle(unread, R.string.details_unread, room.hasUnread, onUnread)
    }
}

/**
 * One of the header's quick buttons, as wide as its neighbours: round at rest, squared while what it
 * toggles is on, and pressing it squeezes the buttons beside it.
 */
private fun ButtonGroupScope.quickToggle(
    icon: ImageVector,
    @StringRes label: Int,
    on: Boolean,
    onChange: (Boolean) -> Unit
) = customItem(
    buttonGroupContent = {
        val interaction = remember { MutableInteractionSource() }
        val colors = MaterialTheme.colorScheme
        ToggleButton(
            checked = on,
            onCheckedChange = withToggleHaptic(onChange),
            modifier = Modifier.weight(1f).height(QuickHeight).animateWidth(interaction),
            // On is a state, not the screen's main action: tonal, so the face above stays what is seen first.
            colors = FilledTonalToggleButtonDefaults.colors(
                containerColor = colors.card,
                contentColor = colors.onSurfaceVariant,
                checkedContainerColor = colors.secondaryContainer,
                checkedContentColor = colors.onSecondaryContainer
            ),
            contentPadding = QuickPadding,
            interactionSource = interaction
        ) { QuickFace(icon, label) }
    },
    menuContent = { menu ->
        DropdownMenuItem(
            text = { Text(stringResource(label)) },
            onClick = {
                onChange(!on)
                menu.dismiss()
            }
        )
    }
)

/** The icon over its word. */
@Composable
private fun QuickFace(icon: ImageVector, @StringRes label: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null)
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private val QuickHeight = 72.dp
private val QuickPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
