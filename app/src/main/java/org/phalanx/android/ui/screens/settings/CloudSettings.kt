package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/**
 * Writing with Claude in place of the model on this phone: the switch, then the user's own API key
 * once there is one. Turning it on sends messages out of the phone, so it asks for the key it
 * needs, then for a yes.
 */
@Composable
internal fun CloudSettings(enabled: Boolean, onEnabled: (Boolean) -> Unit, ai: AiSettingsViewModel) {
    val hasKey by ai.cloudKey.collectAsStateWithLifecycle()
    var askKey by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    val strips = if (hasKey) 2 else 1
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SegmentedRow(
            headline = stringResource(R.string.settings_cloud_title),
            supporting = stringResource(R.string.settings_cloud_summary),
            shape = segmentedShape(0, strips),
            leading = { IconTile(Symbols.Cloud) },
            interaction = Modifier.hapticToggleable(value = enabled, role = Role.Switch) { on ->
                when {
                    !on -> onEnabled(false)
                    hasKey -> confirm = true
                    else -> askKey = true
                }
            },
            trailing = { CheckSwitch(enabled) }
        )
        if (hasKey) {
            SegmentedRow(
                headline = stringResource(R.string.settings_cloud_key),
                supporting = stringResource(R.string.settings_cloud_key_added),
                shape = segmentedShape(1, strips),
                leading = { StripMark(Symbols.Key) },
                interaction = Modifier.clickable(role = Role.Button) { askKey = true }
            )
        }
    }
    if (askKey) {
        CloudKeySheet(
            hasKey = hasKey,
            onSave = {
                ai.setCloudKey(it)
                askKey = false
                // The key was asked for on the way to turning it on: carry on there.
                if (!hasKey) confirm = true
            },
            onRemove = {
                // Without a key nothing can be written in the cloud, so the switch goes off with it.
                onEnabled(false)
                ai.removeCloudKey()
                askKey = false
            },
            onDismiss = { askKey = false }
        )
    }
    if (confirm) {
        CloudConfirmSheet(
            onConfirm = {
                onEnabled(true)
                confirm = false
            },
            onDismiss = { confirm = false }
        )
    }
}
