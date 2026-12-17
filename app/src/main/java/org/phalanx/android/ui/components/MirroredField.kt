package org.phalanx.android.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow

/**
 * A field's state kept in step with a [value] held elsewhere, such as a view model's draft: what
 * is typed goes out through [onValueChange], and a value set from outside (a password cleared
 * after a failure) comes back in. Not saved across process death, so a secret never lands in the
 * saved instance state.
 */
@Composable
internal fun rememberMirroredFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val state = remember { TextFieldState(value) }
    val latest by rememberUpdatedState(onValueChange)
    // What this field last sent out. A value that only echoes it back, possibly behind what has
    // been typed since, must not overwrite the field.
    val sent = remember { Sent(value) }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != sent.text) {
                sent.text = text
                latest(text)
            }
        }
    }
    LaunchedEffect(value) {
        if (value != sent.text) {
            sent.text = value
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    return state
}

private class Sent(var text: String)
