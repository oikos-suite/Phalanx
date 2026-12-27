package org.phalanx.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.theme.raised

/**
 * A single choice as a rounded track with one pill in it: choosing slides the pill over to the
 * new option on the theme's spring, so the change reads as one motion. Read by TalkBack as radio
 * buttons.
 */
@Composable
internal fun <T> ConnectedToggleGroup(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val index = options.indexOf(selected).coerceAtLeast(0)
    val position by animateFloatAsState(index.toFloat(), MaterialTheme.motionScheme.defaultSpatialSpec())
    val pill = colors.primary
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(TrackHeight)
            .clip(CircleShape)
            .background(colors.raised)
            .padding(TrackInset)
            .drawBehind {
                val width = size.width / options.size
                drawRoundRect(
                    color = pill,
                    topLeft = Offset(width * position, 0f),
                    size = Size(width, size.height),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            }
            .selectableGroup()
    ) {
        options.forEach { option ->
            val checked = option == selected
            val content by animateColorAsState(
                if (checked) colors.onPrimary else colors.onSurface,
                MaterialTheme.motionScheme.defaultEffectsSpec()
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .hapticSelectable(selected = checked, role = Role.RadioButton, onClick = { onSelect(option) })
            ) {
                // Steps down a size before it is cut, so "Mentions only" fits beside its neighbours.
                val style = MaterialTheme.typography.labelLarge
                Text(
                    label(option),
                    style = style,
                    fontWeight = FontWeight.SemiBold,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // No smaller than the smallest label of the type scale.
                    autoSize = TextAutoSize.StepBased(MaterialTheme.typography.labelSmall.fontSize, style.fontSize),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

private val TrackHeight = 44.dp
private val TrackInset = 4.dp
