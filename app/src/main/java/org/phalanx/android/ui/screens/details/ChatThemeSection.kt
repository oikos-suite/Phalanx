package org.phalanx.android.ui.screens.details

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.edgeFade
import org.phalanx.android.ui.components.hapticSelectable
import org.phalanx.android.ui.screens.room.ChatTheme
import org.phalanx.android.ui.screens.room.ChatThemeViewModel
import org.phalanx.android.ui.screens.room.inkOn
import org.phalanx.android.ui.theme.Symbols

/**
 * The chat's theme, picked from a row of round swatches as on Instagram: the avatar's own colour
 * first, then each preset's gradient. The page around it takes the new colour at once.
 */
@Composable
internal fun ChatThemeSection(avatarTint: Color, viewModel: ChatThemeViewModel = hiltViewModel()) {
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    DetailsSectionTitle(R.string.chat_theme_title)
    val list = rememberLazyListState()
    LazyRow(
        state = list,
        modifier = Modifier.edgeFade(list),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        item(key = "auto") {
            Swatch(
                Brush.linearGradient(listOf(avatarTint, avatarTint)),
                avatarTint,
                stringResource(R.string.chat_theme_auto),
                selected = theme == null
            ) { viewModel.pick(null) }
        }
        items(ChatTheme.entries, key = { it.key }) {
            Swatch(it.bubble, it.tint, stringResource(it.label), selected = it == theme) { viewModel.pick(it) }
        }
    }
    if (failed) {
        Text(
            stringResource(R.string.chat_theme_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp)
        )
    }
}

/** One theme: its gradient on a disc that swells and wears a ring and a check once picked. */
@Composable
private fun Swatch(fill: Brush, tint: Color, label: String, selected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1f else RESTING, MaterialTheme.motionScheme.fastSpatialSpec())
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .width(68.dp)
            .clip(MaterialTheme.shapes.medium)
            .hapticSelectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(60.dp)
                .then(
                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier
                )
                .padding(4.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(fill, CircleShape)
        ) {
            if (selected) Icon(Symbols.Check, contentDescription = null, tint = inkOn(tint))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private const val RESTING = 0.9f
