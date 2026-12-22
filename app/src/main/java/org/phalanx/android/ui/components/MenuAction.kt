package org.phalanx.android.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.components.PressTonalButton
import org.phalanx.android.ui.components.withToggleHaptic

/** One choice of a long-press menu. [checked] is set for an on/off one, drawn as a toggle up front. */
@Immutable
internal data class MenuAction(
    val icon: ImageVector,
    @StringRes val label: Int,
    val onClick: () -> Unit,
    val checked: Boolean? = null,
    /** Width among the quick buttons, for the one the menu is mostly opened for. */
    val weight: Float = 1f,
    /** Filled in the primary colour: the menu's main way forward, a step above the lead accent. */
    val primary: Boolean = false
)

/**
 * A menu's few choices as big buttons in one row, where the thumb is, over its [footer]: where an
 * [InlineConfirm] goes, so nothing destructive sits next to an everyday choice.
 */
@Composable
internal fun MenuActions(actions: List<MenuAction>, footer: @Composable () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            actions.forEachIndexed { index, action -> QuickButton(action, lead = index == 0) }
        }
        footer()
    }
}

/** Icon over label, rounder at rest than pressed: the corners tighten under the finger. */
@Composable
internal fun RowScope.QuickButton(action: MenuAction, lead: Boolean, height: Dp = QUICK_HEIGHT) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraLarge
    val pressed = MaterialTheme.shapes.medium
    val modifier = Modifier.weight(action.weight).height(height)
    val padding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    val checked = action.checked
    if (checked == null) {
        PressTonalButton(
            onClick = action.onClick,
            shapes = ButtonDefaults.shapes(shape = shape, pressedShape = pressed),
            // The first choice is what the menu is opened for most; it alone takes the accent.
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = when {
                    action.primary -> colors.primary
                    lead -> colors.primaryContainer
                    else -> colors.surfaceContainerHighest
                },
                contentColor = when {
                    action.primary -> colors.onPrimary
                    lead -> colors.onPrimaryContainer
                    else -> colors.onSurface
                }
            ),
            contentPadding = padding,
            modifier = modifier
        ) { QuickContent(action) }
    } else {
        FilledTonalToggleButton(
            checked = checked,
            onCheckedChange = withToggleHaptic { action.onClick() },
            shapes = ToggleButtonShapes(
                shape = shape,
                pressedShape = pressed,
                checkedShape = MaterialTheme.shapes.large
            ),
            colors = FilledTonalToggleButtonDefaults.colors(
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.onSurface,
                checkedContainerColor = colors.secondaryContainer,
                checkedContentColor = colors.onSecondaryContainer
            ),
            contentPadding = padding,
            modifier = modifier
        ) { QuickContent(action) }
    }
}

@Composable
private fun QuickContent(action: MenuAction) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(action.icon, contentDescription = null, modifier = Modifier.size(24.dp))
        // Two lines at most, stepping down rather than cut: a longer label in another language still fits.
        val style = MaterialTheme.typography.labelMedium
        Text(
            text = stringResource(action.label),
            style = style,
            maxLines = 2,
            textAlign = TextAlign.Center,
            // No smaller than the smallest label of the type scale.
            autoSize = TextAutoSize.StepBased(MaterialTheme.typography.labelSmall.fontSize, style.fontSize)
        )
    }
}

private val QUICK_HEIGHT = 84.dp
