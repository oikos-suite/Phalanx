package org.phalanx.android.ui.screens.login

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.rememberMirroredFieldState
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.theme.MediumShape

private val FieldShape = MediumShape

/**
 * A 56dp filled field with rounded corners and no underline, its [icon] at the start; focused, it
 * takes a primary outline. [placeholder] names it inside, as no label floats above.
 */
@Composable
internal fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    @StringRes placeholder: Int,
    isError: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interaction = remember { MutableInteractionSource() }
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        isError = isError,
        shape = FieldShape,
        leadingIcon = { Icon(icon, contentDescription = null) },
        placeholder = { Text(stringResource(placeholder)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interaction,
        colors = loginFieldColors(),
        modifier = Modifier.loginFieldFrame(isError, interaction)
    )
}

/** As [LoginField], for a password: its characters hidden, and kept out of the keyboard's memory. */
@Composable
internal fun LoginSecretField(
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    @StringRes placeholder: Int,
    isError: Boolean,
    keyboardOptions: KeyboardOptions,
    onKeyboardAction: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    SecureTextField(
        state = rememberMirroredFieldState(value, onValueChange),
        isError = isError,
        shape = FieldShape,
        leadingIcon = { Icon(icon, contentDescription = null) },
        placeholder = { Text(stringResource(placeholder)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = { onKeyboardAction() },
        interactionSource = interaction,
        colors = loginFieldColors(),
        modifier = Modifier.loginFieldFrame(isError, interaction)
    )
}

/** The fields' container in every state, with no underline. */
@Composable
private fun loginFieldColors(): TextFieldColors {
    val colors = MaterialTheme.colorScheme
    return TextFieldDefaults.colors(
        focusedContainerColor = colors.surfaceContainer,
        unfocusedContainerColor = colors.surfaceContainer,
        errorContainerColor = colors.surfaceContainer,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent
    )
}

/** Full width and 56dp tall, outlined in error or, focused, in primary. */
@Composable
private fun Modifier.loginFieldFrame(isError: Boolean, interaction: MutableInteractionSource): Modifier {
    val colors = MaterialTheme.colorScheme
    val focused by interaction.collectIsFocusedAsState()
    val edge by animateColorAsState(
        when {
            isError -> colors.error
            focused -> colors.primary
            else -> Color.Transparent
        },
        MaterialTheme.motionScheme.fastEffectsSpec()
    )
    return fillMaxWidth().height(56.dp).border(2.dp, edge, FieldShape)
}

/** A 56dp pill: the screen's main action, or [tonal] when another one already is. */
@Composable
internal fun PillButton(
    @StringRes label: Int,
    enabled: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    tonal: Boolean = false
) {
    PressButton(
        onClick = onClick,
        enabled = enabled,
        colors = if (tonal) {
            ButtonDefaults.filledTonalButtonColors()
        } else {
            ButtonDefaults.buttonColors()
        },
        modifier = Modifier.fillMaxWidth().height(if (tonal) 52.dp else 56.dp)
    ) {
        if (busy) {
            LoadingIndicator(Modifier.size(24.dp), color = LocalContentColor.current)
        } else {
            if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                stringResource(label),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                modifier = if (icon != null) Modifier.padding(start = 8.dp) else Modifier
            )
        }
    }
}

/** "Or with a password", between two hairlines. */
@Composable
internal fun OrDivider(@StringRes text: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
    }
}

/** The greeting large and bold, and what the app is in a line. */
@Composable
internal fun Welcome() {
    val colors = MaterialTheme.colorScheme
    Text(
        text = stringResource(R.string.login_welcome),
        style = MaterialTheme.typography.displaySmallEmphasized,
        color = colors.onSurface,
        modifier = Modifier.riseIn(0L).semantics { heading() }
    )
    Text(
        text = stringResource(R.string.login_tagline),
        style = MaterialTheme.typography.bodyLarge,
        color = colors.onSurfaceVariant,
        modifier = Modifier.riseIn(STAGGER_MILLIS)
    )
}

private const val STAGGER_MILLIS = 60L
