package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.GlassSurface
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.Symbols

/**
 * The home screen's search, one floating pill at thumb height. Frosted glass over the chats like
 * the bar at the top, solid with its shadow when glass is off.
 */
@Composable
internal fun HomeSearch(onSearch: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    GlassSurface(
        state = LocalPageGlass.current,
        shape = CircleShape,
        color = colors.surfaceContainerHigh,
        shadowElevation = Elevation.Floating,
        modifier = modifier
    ) {
        Surface(
            onClick = withHaptic(HapticFeedbackType.ContextClick, onSearch),
            shape = CircleShape,
            // The surface around it draws the ground, glass or solid.
            color = Color.Transparent,
            contentColor = colors.onSurface
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                modifier = Modifier.height(SearchHeight).widthIn(min = SearchWidth).padding(horizontal = 24.dp)
            ) {
                Icon(Symbols.Search, contentDescription = null)
                Text(stringResource(R.string.search_open), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** What the foot of the list leaves clear, so the last chat scrolls out from behind the search. */
internal val HomeSearchClearance = 80.dp

private val SearchWidth = 200.dp
private val SearchHeight = 56.dp
