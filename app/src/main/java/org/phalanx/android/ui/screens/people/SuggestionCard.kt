package org.phalanx.android.ui.screens.people

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.LinkSuggestion
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

/**
 * Two chats that may be one person: the two faces, each over its network, lean towards each other
 * as a link pops in between them; then who it is, why it looks like one person, and the choice.
 */
@Composable
internal fun SuggestionCard(
    suggestion: LinkSuggestion,
    reason: String,
    onLink: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val reduced = LocalReducedMotion.current
    val meet = remember { Animatable(if (reduced) 1f else 0f) }
    val spring = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(Unit) { meet.animateTo(1f, spring) }
    val lean = with(LocalDensity.current) { LEAN.toPx() }
    Surface(
        shape = CardShape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Side(suggestion.first, Modifier.graphicsLayer { translationX = meet.value * lean })
                    Side(suggestion.second, Modifier.graphicsLayer { translationX = -meet.value * lean })
                }
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .size(28.dp)
                        .graphicsLayer {
                            val pop = meet.value.coerceIn(0f, 1f)
                            scaleX = pop
                            scaleY = pop
                            alpha = pop
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Symbols.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(suggestion.first.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PressButton(onClick = onLink, modifier = Modifier.height(40.dp)) {
                    Icon(Symbols.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.people_link), modifier = Modifier.padding(start = 8.dp))
                }
                PressOutlinedButton(onClick = onDismiss, modifier = Modifier.height(40.dp)) {
                    Text(stringResource(R.string.people_not_same))
                }
            }
        }
    }
}

/** One of the two: the face over the tag of the network it is on. */
@Composable
private fun Side(chat: RoomSummary, modifier: Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        MatrixAvatar(name = chat.name, media = chat.avatar, size = 60.dp)
        NetworkTag(chat)
    }
}

private val LEAN = 30.dp
