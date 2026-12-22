package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape

internal class SwitchSetting(
    @StringRes val title: Int,
    @StringRes val summary: Int,
    val checked: Boolean,
    val onChange: (Boolean) -> Unit,
    /** Off while the setting exists but can't apply right now; the summary then says why. */
    val enabled: Boolean = true
)

/** A run of switch rows drawn as one segmented card. */
@Composable
internal fun SwitchGroup(items: List<SwitchSetting>) {
    items.forEachIndexed { index, item -> SwitchRow(item, segmentedShape(index, items.size)) }
}

/**
 * One switch as a strip of a group. The whole row toggles; the switch itself only shows the state,
 * so TalkBack reads one control.
 */
@Composable
internal fun SwitchRow(item: SwitchSetting, shape: Shape) = SegmentedRow(
    headline = stringResource(item.title),
    supporting = stringResource(item.summary),
    shape = shape,
    interaction = Modifier.hapticToggleable(
        value = item.checked,
        enabled = item.enabled,
        role = Role.Switch,
        onValueChange = item.onChange
    ),
    trailing = { CheckSwitch(item.checked, enabled = item.enabled) }
)
