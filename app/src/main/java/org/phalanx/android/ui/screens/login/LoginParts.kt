package org.phalanx.android.ui.screens.login

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.phalanx.android.R
import org.phalanx.android.ui.components.rememberMorphShape
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

private val FieldShape = RoundedCornerShape(16.dp)
private val BlobShiftX = (-80).dp
private val BlobShiftY = (-60).dp

/**
 * A soft blot of the primary and tertiary colours, blurred, that slowly turns and changes shape
 * behind the welcome. Blur needs Android 12; below it the blot is only faint.
 */
@Composable
internal fun LoginBackdrop() {
    val colors = MaterialTheme.colorScheme
    val turn = if (LocalReducedMotion.current) {
        0f
    } else {
        val value by rememberInfiniteTransition(label = "backdrop").animateFloat(
            initialValue = 0f,
            targetValue = BLOB_TURN,
            animationSpec = infiniteRepeatable(tween(BLOB_MILLIS, easing = LinearEasing), RepeatMode.Reverse),
            label = "turn"
        )
        value
    }
    Box(
        Modifier
            .offset(BlobShiftX, BlobShiftY)
            .size(360.dp)
            .graphicsLayer {
                rotationZ = turn
                alpha = BLOB_ALPHA
            }
            .blur(30.dp, BlurredEdgeTreatment.Unbounded)
            .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary)), rememberMorphShape())
    )
}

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
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val edge by animateColorAsState(
        when {
            isError -> colors.error
            focused -> colors.primary
            else -> Color.Transparent
        },
        MaterialTheme.motionScheme.fastEffectsSpec()
    )
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        isError = isError,
        shape = FieldShape,
        leadingIcon = { Icon(icon, contentDescription = null) },
        placeholder = { Text(stringResource(placeholder)) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interaction,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainer,
            unfocusedContainerColor = colors.surfaceContainer,
            errorContainerColor = colors.surfaceContainer,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth().height(56.dp).border(2.dp, edge, FieldShape)
    )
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
    Button(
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
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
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

/** The mark, slowly changing shape, the greeting large and bold, and what the app is in a line. */
@Composable
internal fun Welcome() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = rememberMorphShape(),
        color = colors.primary,
        contentColor = colors.onPrimary,
        modifier = Modifier.riseIn(0L, from = LOGO_FROM)
    ) {
        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Icon(Symbols.Chat, contentDescription = null, modifier = Modifier.size(34.dp))
        }
    }
    Text(
        text = stringResource(R.string.login_welcome),
        fontSize = 40.sp,
        lineHeight = 42.sp,
        fontWeight = FontWeight.ExtraBold,
        color = colors.onSurface,
        modifier = Modifier.padding(top = 10.dp).riseIn(STAGGER_MILLIS).semantics { heading() }
    )
    Text(
        text = stringResource(R.string.login_tagline),
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
        color = colors.onSurfaceVariant,
        modifier = Modifier.riseIn(STAGGER_MILLIS * 2)
    )
}

private const val LOGO_FROM = 0.6f
private const val STAGGER_MILLIS = 60L
private const val BLOB_ALPHA = 0.22f
private const val BLOB_TURN = 30f
private const val BLOB_MILLIS = 6000
