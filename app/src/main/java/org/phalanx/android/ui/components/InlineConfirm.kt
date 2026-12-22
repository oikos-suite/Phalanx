package org.phalanx.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.theme.TileShape

/**
 * A choice that asks in place instead of in a dialog: the row's label turns into the question and
 * the consequence and the two buttons open beneath it, so the answer is where the finger already
 * is and nothing covers what is being acted on. At rest it is one more row of its group, in the
 * error's ink; the red ground comes only while it asks.
 */
@Composable
internal fun InlineConfirm(
    icon: ImageVector,
    label: String,
    question: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = DangerShape,
    /** Plain: straight on the sheet, as one more row of a menu, without a ground of its own. */
    plain: Boolean = false,
    /** Whether it takes something away for good; clearing what comes back by itself doesn't. */
    danger: Boolean = true
) {
    var asking by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val alarmed = asking && danger && !plain
    val ink by animateColorAsState(
        when {
            alarmed -> colors.onErrorContainer
            danger -> colors.error
            else -> colors.onSurface
        },
        effects
    )
    val ground by animateColorAsState(if (alarmed) colors.errorContainer else colors.surfaceContainer, effects)
    val inset = if (plain) PlainInset else 16.dp
    val iconSize = if (plain) PlainIcon else 24.dp
    // Beside a list item, its words start where the list item's do.
    val gap = if (plain) 16.dp else 12.dp
    val motion = MaterialTheme.motionScheme
    val state = stringResource(if (asking) R.string.confirm_expanded else R.string.confirm_collapsed)
    Column(modifier.fillMaxWidth().clip(shape).background(if (plain) Color.Transparent else ground)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (plain) PlainHeight else 56.dp)
                .clickable(role = Role.Button) { asking = !asking }
                .semantics { stateDescription = state }
                .padding(horizontal = inset)
        ) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(iconSize))
            Text(
                text = if (asking) question else label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        AnimatedVisibility(
            visible = asking,
            enter = expandVertically(motion.defaultEffectsSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastEffectsSpec()) + fadeOut(motion.fastEffectsSpec())
        ) {
            Column {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (alarmed) ink else colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = inset + iconSize + gap, end = 16.dp, bottom = 12.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                ) {
                    PressTextButton(
                        onClick = { asking = false },
                        colors = ButtonDefaults.textButtonColors(contentColor = ink)
                    ) { Text(stringResource(R.string.cancel)) }
                    PressButton(
                        onClick = { asking = false; onConfirm() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (danger) colors.error else colors.primary,
                            contentColor = if (danger) colors.onError else colors.onPrimary
                        )
                    ) { Text(confirmLabel) }
                }
            }
        }
    }
}

/** The danger block's corners: a little tighter than a card, the same as a segmented group's ends. */
internal val DangerShape = TileShape

// Plain, it is one more [PlainMenuItem]: the same height, edge and icon, so a menu reads as one column.
private val PlainHeight = 48.dp
private val PlainInset = 24.dp
private val PlainIcon = 22.dp
