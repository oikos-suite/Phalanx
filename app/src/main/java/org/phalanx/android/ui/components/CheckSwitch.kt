package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.phalanx.android.ui.theme.Symbols

/**
 * The Material 3 switch as oikos draws it: a check in the thumb when on. It only shows the state:
 * its row toggles (`hapticToggleable`, role Switch), so TalkBack reads one control.
 */
@Composable
internal fun CheckSwitch(checked: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Switch(
        checked = checked,
        onCheckedChange = null,
        modifier = modifier,
        enabled = enabled,
        thumbContent = if (checked) {
            { Icon(Symbols.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
        } else {
            null
        }
    )
}
