package org.phalanx.android.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/*
 * The app's buttons (oikos): pills that shrink to 0.88 and square off toward 12 dp while held, on
 * the motion scheme's fast spatial spring, then settle back. Same parameters as Material's, so a
 * screen swaps `Button` for `PressButton` and nothing else.
 */

/** The corner a held button squares off toward (oikos radius-sm). */
private val PressedCorner = RoundedCornerShape(12.dp)

/** Round at rest, [PressedCorner] while held. */
@Composable
internal fun pressShapes(): ButtonShapes = ButtonDefaults.shapes(pressedShape = PressedCorner)

/** Filled, the one main action of a view. */
@Composable
internal fun PressButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes = pressShapes(),
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier.pressShrink(interaction),
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interaction,
        content = content
    )
}

/** Tonal, for the alternatives beside the main action. */
@Composable
internal fun PressTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes = pressShapes(),
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    FilledTonalButton(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier.pressShrink(interaction),
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interaction,
        content = content
    )
}

/** Outlined, for minor actions. */
@Composable
internal fun PressOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes = pressShapes(),
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier.pressShrink(interaction),
        enabled = enabled,
        colors = colors,
        border = ButtonDefaults.outlinedButtonBorder(enabled),
        contentPadding = contentPadding,
        interactionSource = interaction,
        content = content
    )
}

/** Text only, for dialogs and the least of actions. */
@Composable
internal fun PressTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ButtonShapes = pressShapes(),
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier.pressShrink(interaction),
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interaction,
        content = content
    )
}
