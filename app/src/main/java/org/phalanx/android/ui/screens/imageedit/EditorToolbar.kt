package org.phalanx.android.ui.screens.imageedit

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.hapticSelectable
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

internal enum class EditorTool { Crop, Draw, Blur }

/** Ink colours to pick from. */
internal val InkColors = listOf(
    Color.White,
    Color.Black,
    Color(0xFFE53935),
    Color(0xFFFB8C00),
    Color(0xFFFDD835),
    Color(0xFF43A047),
    Color(0xFF1E88E5),
    Color(0xFF8E24AA),
    Color(0xFFEC407A)
)

/**
 * The ink colours while drawing, then the tools in a row, each its icon on a pill over its name; the
 * tool in use warms its pill to the primary container. Rotating and flipping act at once.
 */
@Composable
internal fun EditorToolbar(
    tool: EditorTool,
    onTool: (EditorTool) -> Unit,
    color: Color,
    onColor: (Color) -> Unit,
    onRotate: () -> Unit,
    onFlip: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (tool == EditorTool.Draw) {
            LazyRow(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                items(InkColors) { swatch -> Swatch(swatch, swatch == color) { onColor(swatch) } }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
            ToolButton(Symbols.Crop, R.string.editor_crop, tool == EditorTool.Crop) { onTool(EditorTool.Crop) }
            ToolButton(Symbols.Flip, R.string.editor_flip, selected = null, onClick = onFlip)
            ToolButton(Symbols.RotateRight, R.string.editor_rotate, selected = null, onClick = onRotate)
            ToolButton(Symbols.Brush, R.string.editor_draw, tool == EditorTool.Draw) { onTool(EditorTool.Draw) }
            ToolButton(Symbols.BlurOn, R.string.editor_blur, tool == EditorTool.Blur) { onTool(EditorTool.Blur) }
        }
    }
}

/** A tool to pick, [selected] or not, or with [selected] null a one-off action such as rotating. */
@Composable
private fun ToolButton(icon: ImageVector, @StringRes label: Int, selected: Boolean?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val picked = selected == true
    val pill by animateColorAsState(
        if (picked) colors.primaryContainer else Color.Transparent,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected == null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier.hapticSelectable(selected = selected, role = Role.Tab, onClick = onClick)
                }
            )
            .padding(4.dp)
    ) {
        Box(
            Modifier.size(width = 52.dp, height = 40.dp).background(pill, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (picked) colors.onPrimaryContainer else colors.onSurface)
        }
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** A round ink; the picked one wears a ring a little apart from it and gently pulses. */
@Composable
private fun Swatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val ring = MaterialTheme.colorScheme.onSurface
    val label = stringResource(R.string.editor_colour)
    val pulse = if (selected && !LocalReducedMotion.current) {
        val value by rememberInfiniteTransition(label = "swatch").animateFloat(
            initialValue = 1f,
            targetValue = PULSE,
            animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
            label = "pulse"
        )
        value
    } else {
        1f
    }
    Box(
        Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .then(if (selected) Modifier.border(3.dp, ring, CircleShape) else Modifier)
            .padding(4.dp)
            .background(color, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clip(CircleShape)
            .hapticSelectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
    )
}

private const val PULSE = 1.15f
private const val PULSE_MILLIS = 1000
