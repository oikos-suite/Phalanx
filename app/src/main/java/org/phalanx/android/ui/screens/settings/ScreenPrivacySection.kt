package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.LockTimeout
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.ConnectedToggleGroup
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.screens.lock.canLockApp

/** App lock with its delay and duress code, screenshot blocking and the incognito keyboard. */
@Composable
internal fun ScreenPrivacySection(current: AppSettings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    // App lock falls back to the phone's PIN, so a phone without one can't turn it on.
    val canLock = remember(context) { canLockApp(context) }
    val locked = current.appLock && canLock
    SettingsLabel(R.string.settings_app_lock)
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SegmentedRow(
            headline = stringResource(R.string.settings_app_lock),
            supporting = stringResource(
                if (canLock) R.string.settings_app_lock_summary else R.string.settings_app_lock_no_screen_lock
            ),
            shape = segmentedShape(0, if (locked) 2 else 1),
            interaction = Modifier.hapticToggleable(
                value = locked,
                enabled = canLock,
                role = Role.Switch,
                onValueChange = viewModel::setAppLock
            ),
            trailing = { CheckSwitch(locked, enabled = canLock) }
        )
        // The delay unfolds under the switch that it belongs to.
        val motion = MaterialTheme.motionScheme
        AnimatedVisibility(
            visible = locked,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        ) { LockDelay(current.lockTimeout, viewModel::setLockTimeout) }
    }
    SettingsLabel(R.string.settings_screen_privacy)
    SwitchGroup(
        listOf(
            SwitchSetting(
                R.string.settings_block_screenshots,
                R.string.settings_block_screenshots_summary, current.blockScreenshots,
                viewModel::setBlockScreenshots
            ),
            SwitchSetting(
                R.string.settings_incognito_keyboard,
                R.string.settings_incognito_keyboard_summary, current.incognitoKeyboard,
                viewModel::setIncognitoKeyboard
            )
        )
    )
    // The duress code is typed on the lock screen, so it only exists with app lock.
    if (locked) {
        SettingsLabel(R.string.settings_duress)
        DuressSetting()
    }
}

/**
 * How long after leaving the app it locks: one choice of four, so a connected toggle group, with
 * what the chosen delay does written under it.
 */
@Composable
internal fun LockDelay(selected: LockTimeout, onSelect: (LockTimeout) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = segmentedShape(1, 2), color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
        ) {
            Text(
                stringResource(R.string.settings_lock_timeout),
                style = MaterialTheme.typography.bodyLarge
            )
            ConnectedToggleGroup(
                options = LockTimeout.entries,
                selected = selected,
                label = { stringResource(it.labelRes()) },
                onSelect = onSelect
            )
            Text(
                stringResource(selected.consequenceRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@StringRes
private fun LockTimeout.consequenceRes(): Int = when (this) {
    LockTimeout.Immediately -> R.string.settings_lock_now_effect
    LockTimeout.OneMinute -> R.string.settings_lock_1_min_effect
    LockTimeout.FiveMinutes -> R.string.settings_lock_5_min_effect
    LockTimeout.FifteenMinutes -> R.string.settings_lock_15_min_effect
}

@StringRes
private fun LockTimeout.labelRes(): Int = when (this) {
    LockTimeout.Immediately -> R.string.settings_lock_now
    LockTimeout.OneMinute -> R.string.settings_lock_1_min
    LockTimeout.FiveMinutes -> R.string.settings_lock_5_min
    LockTimeout.FifteenMinutes -> R.string.settings_lock_15_min
}
