package org.phalanx.android.ui.screens.details

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.components.withToggleHaptic
import org.phalanx.android.ui.theme.Symbols

/**
 * The quick buttons under a conversation's face, as one Expressive button group: favourite, unread,
 * the pinned messages and, once a language pair is downloaded, translation.
 */
@Composable
internal fun QuickButtons(
    room: RoomSummary,
    translating: Boolean?,
    onFavourite: (Boolean) -> Unit,
    onUnread: (Boolean) -> Unit,
    onPinned: () -> Unit,
    onTranslate: (Boolean) -> Unit
) {
    // The group's content isn't composable: its icons are read here.
    val favourite = if (room.isFavourite) Symbols.Star else Symbols.StarOutline
    val unread = if (room.hasUnread) Symbols.MarkChatUnread else Symbols.MarkChatRead
    val pinned = Symbols.PushPin
    val translate = Symbols.Translate
    ButtonGroup(
        overflowIndicator = { menu -> ButtonGroupDefaults.OverflowIndicator(menu) },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        quickToggle(favourite, R.string.details_favourite, room.isFavourite, onFavourite)
        quickToggle(unread, R.string.details_unread, room.hasUnread, onUnread)
        quickAction(pinned, R.string.details_pinned_tile, onPinned)
        // Null when no language pair is downloaded: there is nothing to translate with yet.
        translating?.let { on -> quickToggle(translate, R.string.action_translate, on, onTranslate) }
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
                containerColor = colors.surfaceContainer,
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

/** A quick button that goes somewhere instead of toggling: the same ground as a toggle at rest. */
private fun ButtonGroupScope.quickAction(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit) = customItem(
    buttonGroupContent = {
        val interaction = remember { MutableInteractionSource() }
        val colors = MaterialTheme.colorScheme
        Button(
            onClick = withHaptic(HapticFeedbackType.ContextClick, onClick),
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.weight(1f).height(QuickHeight).animateWidth(interaction),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surfaceContainer,
                contentColor = colors.onSurfaceVariant
            ),
            contentPadding = QuickPadding,
            interactionSource = interaction
        ) { QuickFace(icon, label) }
    },
    menuContent = { menu ->
        DropdownMenuItem(
            text = { Text(stringResource(label)) },
            onClick = {
                onClick()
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
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private val QuickHeight = 72.dp
private val QuickPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
