package org.phalanx.android.ui.screens.lock

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.core.security.CodeHash
import org.phalanx.android.ui.components.LocalUiSounds
import org.phalanx.android.ui.components.UiSound
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.page

private val KeySize = 72.dp
private val PressedCorner = 22.dp
private val DotSize = 16.dp
private const val SLOTS = 4
private const val POP = 1.15f
private val ShakeReach = 16.dp
private const val SHAKES = 4
private const val KEYS_PER_ROW = 3
private val DIGITS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9")

/**
 * A code typed on the app's own keypad, never the system keyboard, so no keyboard can learn or
 * suggest it. It reads like any app code; see [LockViewModel]. Each digit fills a ring; a wrong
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
    val haptics = LocalHapticFeedback.current
    val sounds = LocalUiSounds.current
    LaunchedEffect(wrong) {
        if (!wrong) return@LaunchedEffect
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        sounds.play(UiSound.Wrong)
        code = ""
        if (reducedMotion) return@LaunchedEffect
        repeat(SHAKES) { step -> shake.animateTo(if (step % 2 == 0) reach else -reach, fast) }
        shake.animateTo(0f, fast)
    }
    fun type(next: String) {
        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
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
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Empty rings wait for the digits; each one typed fills the next ring with a pop.
            repeat(maxOf(SLOTS, code.length)) { Dot(filled = it < code.length) }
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
private fun Dot(filled: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    val motion = MaterialTheme.motionScheme
    val fill by animateColorAsState(if (filled) primary else Color.Transparent, motion.fastEffectsSpec())
    val pop = remember { Animatable(1f) }
    LaunchedEffect(filled) {
        if (filled) {
            pop.snapTo(POP)
            pop.animateTo(1f, motion.fastSpatialSpec())
        }
    }
    Surface(
        shape = CircleShape,
        color = fill,
        border = BorderStroke(2.dp, primary),
        modifier = Modifier.size(DotSize).graphicsLayer {
            scaleX = pop.value
            scaleY = pop.value
        }
    ) {}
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
            Key(onClick = onErase, tonal = false) { KeyIcon(Symbols.Backspace, R.string.lock_code_erase) }
            Key(onClick = { onDigit("0") }) { KeyText("0") }
            Key(onClick = onSubmit, enabled = canSubmit, accent = true) {
                KeyIcon(Symbols.Check, R.string.lock_code_submit)
            }
        }
    }
}

/** A round key that squares off and warms while held, the Expressive cue that the press landed. */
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
    // A held key also warms to the primary container.
    val ground by animateColorAsState(
        when {
            accent -> colors.primary
            pressed -> colors.primaryContainer
            tonal -> colors.card
            else -> colors.page
        },
        MaterialTheme.motionScheme.fastEffectsSpec()
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        color = ground,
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
    Text(
        digit,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun KeyIcon(icon: ImageVector, @StringRes label: Int) {
    Icon(icon, contentDescription = stringResource(label))
}
