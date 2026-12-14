package org.phalanx.android.ui.components

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role

/*
 * The app's touch vocabulary, one short, clear effect per event and never a buzz: a switch ticks on
 * and off, a choice among segments ticks, a key ticks like a key, an action that went through
 * confirms and one that didn't is rejected. Everything reads LocalHapticFeedback, which the theme
 * swaps for [org.phalanx.android.ui.theme.NoHaptics] when the user turns touch feedback off, so one
 * setting silences it all.
 */

/** [toggleable] that ticks on or off as it flips. */
@Composable
internal fun Modifier.hapticToggleable(
    value: Boolean,
    role: Role,
    enabled: Boolean = true,
    onValueChange: (Boolean) -> Unit
): Modifier {
    val haptics = LocalHapticFeedback.current
    return toggleable(value = value, enabled = enabled, role = role) { on ->
        haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        onValueChange(on)
    }
}

/** [selectable] that ticks when it becomes the choice; picking the current one again stays quiet. */
@Composable
internal fun Modifier.hapticSelectable(selected: Boolean, role: Role, onClick: () -> Unit): Modifier {
    val haptics = LocalHapticFeedback.current
    return selectable(selected = selected, role = role) {
        if (!selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onClick()
    }
}

/** [onClick] with [type] felt first. */
@Composable
internal fun withHaptic(type: HapticFeedbackType, onClick: () -> Unit): () -> Unit {
    val haptics = LocalHapticFeedback.current
    return {
        haptics.performHapticFeedback(type)
        onClick()
    }
}

/** [onChange] with the on or off tick felt first, for a Switch or toggle button's own callback. */
@Composable
internal fun withToggleHaptic(onChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val haptics = LocalHapticFeedback.current
    return { on ->
        haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        onChange(on)
    }
}
