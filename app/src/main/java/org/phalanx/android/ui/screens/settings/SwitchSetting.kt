package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape

internal class SwitchSetting(
    @StringRes val title: Int,
    @StringRes val summary: Int,
    val checked: Boolean,
    val onChange: (Boolean) -> Unit
)

/** A run of switch rows drawn as one segmented card. */
@Composable
internal fun SwitchGroup(items: List<SwitchSetting>) {
    items.forEachIndexed { index, item ->
        SegmentedRow(
            headline = stringResource(item.title),
            supporting = stringResource(item.summary),
            shape = segmentedShape(index, items.size),
            // The whole row toggles; the switch itself only shows the state, so TalkBack reads one control.
            interaction = Modifier.hapticToggleable(
                value = item.checked,
                role = Role.Switch,
                onValueChange = item.onChange
            ),
            trailing = {
                Switch(checked = item.checked, onCheckedChange = null)
            }
        )
    }
}
