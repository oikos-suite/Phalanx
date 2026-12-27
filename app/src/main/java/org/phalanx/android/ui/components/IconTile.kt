package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.theme.Tone
import org.phalanx.android.ui.theme.control

/**
 * A row's icon in its circle, the one leading mark of every settings-like row in the app; tinted
 * as [container] says: quiet unless it carries a meaning, such as error for what can't be taken back.
 */
@Composable
internal fun IconTile(
    icon: ImageVector,
    container: Color = MaterialTheme.colorScheme.control,
    content: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
        }
    }
}

/** The same mark in a page's own [tone]. */
@Composable
internal fun IconTile(icon: ImageVector, tone: Tone) = IconTile(icon, tone.container, tone.content)
