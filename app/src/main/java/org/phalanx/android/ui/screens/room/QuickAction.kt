package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** One of the everyday choices at the top of a message's menu: a round icon over a short word. */
@Immutable
internal data class QuickAction(
    val icon: ImageVector,
    @StringRes val label: Int,
    /** Read out instead of [label], where the short word leaves out a state ("Remove bookmark"). */
    @StringRes val description: Int,
    val onClick: () -> Unit
)

/**
 * The menu's everyday choices side by side, where the thumb lands first, so the list under them
 * keeps only what a message needs now and then. Each one shares the width evenly.
 */
@Composable
internal fun MessageQuickBar(actions: List<QuickAction>, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        actions.forEach { action ->
            val description = stringResource(action.description)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClick = action.onClick)
                    .semantics(mergeDescendants = true) { contentDescription = description }
                    .padding(vertical = 6.dp)
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                        Icon(action.icon, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
                Text(
                    stringResource(action.label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}
