package org.phalanx.android.ui.screens.lock

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.core.security.CodeHash
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

private val KeySize = 72.dp
private val PressedCorner = 22.dp
private val DotSize = 14.dp
private val ShakeReach = 16.dp
private const val SHAKES = 4
private const val KEYS_PER_ROW = 3
private val DIGITS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9")

/**
 * A code typed on the app's own keypad, never the system keyboard, so no keyboard can learn or
 * suggest it. It reads like any app code; see [LockViewModel]. Each digit lands as a dot; a wrong
 * code shakes them and clears.
 */
@Composable
internal fun CodeEntry(check: CodeCheck, onSubmit: (String) -> Unit, onEdited: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    val checking = check == CodeCheck.Checking
    val wrong = check == CodeCheck.Wrong
    val shake = remember { Animatable(0f) }
    val reach = with(LocalDensity.current) { ShakeReach.toPx() }
    val reducedMotion = LocalReducedMotion.current
    val fast = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(wrong) {
        if (!wrong) return@LaunchedEffect
        code = ""
        if (reducedMotion) return@LaunchedEffect
        repeat(SHAKES) { step -> shake.animateTo(if (step % 2 == 0) reach else -reach, fast) }
        shake.animateTo(0f, fast)
    }
    fun type(next: String) {
        code = next
        onEdited()
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        val described = stringResource(R.string.lock_code_label)
        Row(
            modifier = Modifier
                .height(24.dp)
                .graphicsLayer { translationX = shake.value }
                .semantics { contentDescription = described },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (code.isEmpty()) {
                Text(
                    described,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            repeat(code.length) { Dot(Modifier.riseIn(0L, rise = 0.dp, from = 0.4f)) }
        }
        if (wrong) {
            Text(
                stringResource(R.string.lock_code_wrong),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        if (checking) {
            LoadingIndicator()
            return@Column
        }
        Keypad(
            onDigit = { if (code.length < CodeHash.MAX_LENGTH) type(code + it) },
            onErase = { type(code.dropLast(1)) },
            onSubmit = { onSubmit(code) },
            canSubmit = code.isNotEmpty()
        )
    }
}

@Composable
private fun Dot(modifier: Modifier) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = modifier.size(DotSize)) {}
}

@Composable
private fun Keypad(onDigit: (String) -> Unit, onErase: () -> Unit, onSubmit: () -> Unit, canSubmit: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DIGITS.chunked(KEYS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { digit -> Key(onClick = { onDigit(digit) }) { KeyText(digit) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Key(onClick = onErase, tonal = false) { KeyIcon(Symbols.ArrowBack, R.string.lock_code_erase) }
            Key(onClick = { onDigit("0") }) { KeyText("0") }
            Key(onClick = onSubmit, enabled = canSubmit, accent = true) {
                KeyIcon(Symbols.Check, R.string.lock_code_submit)
            }
        }
    }
}

/** A round key that squares off while held, the Expressive cue that the press landed. */
@Composable
private fun Key(
    onClick: () -> Unit,
    enabled: Boolean = true,
    tonal: Boolean = true,
    accent: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        if (pressed) PressedCorner else KeySize / 2,
        MaterialTheme.motionScheme.fastSpatialSpec()
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        color = when {
            accent -> colors.primary
            tonal -> colors.surfaceContainerHigh
            else -> colors.surface
        },
        contentColor = if (accent) colors.onPrimary else colors.onSurface,
        interactionSource = interaction,
        modifier = Modifier.size(KeySize).graphicsLayer { alpha = if (enabled) 1f else DISABLED_ALPHA }
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

private const val DISABLED_ALPHA = 0.38f

@Composable
private fun KeyText(digit: String) {
    Text(digit, style = MaterialTheme.typography.headlineMedium)
}

@Composable
private fun KeyIcon(icon: ImageVector, @StringRes label: Int) {
    Icon(icon, contentDescription = stringResource(label))
}
