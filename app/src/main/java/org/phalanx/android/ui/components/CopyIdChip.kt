package org.phalanx.android.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/**
 * A Matrix ID on a pill that copies itself when tapped: the pill warms to the primary container and
 * the copy icon pops into a check for a moment, so the tap is answered where it was made.
 */
@Composable
internal fun CopyIdChip(
    id: String,
    copyLabel: String,
    modifier: Modifier = Modifier,
    outlined: Boolean = false
) {
    val state = rememberCopyState()
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val ground by animateColorAsState(
        when {
            state.copied -> colors.primaryContainer
            outlined -> colors.surface
            else -> colors.surfaceContainer
        },
        motion.defaultEffectsSpec()
    )
    val copiedText = stringResource(R.string.copied)
    Surface(
        onClick = { state.copy(copyLabel, id) },
        shape = CircleShape,
        color = ground,
        border = if (outlined) BorderStroke(1.dp, colors.outlineVariant) else null,
        modifier = modifier
            .heightIn(min = 36.dp)
            .semantics { if (state.copied) stateDescription = copiedText }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = id,
                style = MaterialTheme.typography.bodyMedium,
                color = if (state.copied) colors.onPrimaryContainer else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 260.dp)
            )
            AnimatedContent(
                targetState = state.copied,
                transitionSpec = {
                    (fadeIn(motion.fastEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), initialScale = 0.5f))
                        .togetherWith(fadeOut(motion.fastEffectsSpec()))
                },
                label = "copied"
            ) { copied ->
                Icon(
                    imageVector = if (copied) Symbols.Check else Symbols.ContentCopy,
                    contentDescription = if (copied) null else copyLabel,
                    tint = if (copied) colors.onPrimaryContainer else colors.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
