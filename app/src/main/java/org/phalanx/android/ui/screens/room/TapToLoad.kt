package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/**
 * Stands in for a picture until the user asks for it, when media isn't loaded automatically: its
 * [blur], when the sender gave one, so the bubble already shows its colours, under a download mark.
 */
@Composable
internal fun TapToLoad(
    description: String,
    blur: Painter?,
    modifier: Modifier,
    onLoad: () -> Unit,
    onLongPress: () -> Unit
) {
    Box(modifier.combinedClickable(onClick = onLoad, onLongClick = onLongPress), contentAlignment = Alignment.Center) {
        blur?.let {
            Image(
                it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        Surface(shape = MaterialShapes.Cookie9Sided.toShape(), color = MaterialTheme.colorScheme.secondaryContainer) {
            Icon(
                Symbols.Download,
                contentDescription = stringResource(R.string.timeline_load_media, description),
                modifier = Modifier.padding(16.dp).size(28.dp)
            )
        }
    }
}
