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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.data.model.LockTimeout
import org.phalanx.android.ui.components.ConnectedToggleGroup
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.screens.lock.canLockApp
import org.phalanx.android.ui.theme.card

/**
 * What guards the app on this phone, as one card: app lock, with its delay and duress code unfolding
 * under it, then screenshot blocking and the incognito keyboard.
 */
@Composable
internal fun ScreenPrivacySection(current: AppSettings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    // App lock falls back to the phone's PIN, so a phone without one can't turn it on.
    val canLock = remember(context) { canLockApp(context) }
    val locked = current.appLock && canLock
    SegmentedSection(stringResource(R.string.settings_this_phone)) {
        SwitchRow(
            SwitchSetting(
                R.string.settings_app_lock,
                if (canLock) R.string.settings_app_lock_summary else R.string.settings_app_lock_no_screen_lock,
                locked,
                viewModel::setAppLock,
                enabled = canLock
            ),
            segmentedShape(0, ROWS)
        )
        // What belongs to the lock unfolds under its switch; the duress code is typed on the lock
        // screen, so it only exists with it.
        val motion = MaterialTheme.motionScheme
        AnimatedVisibility(
            visible = locked,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
                LockDelay(current.lockTimeout, viewModel::setLockTimeout)
                DuressSetting(segmentedShape(1, ROWS))
            }
        }
        SwitchRow(
            SwitchSetting(
                R.string.settings_block_screenshots,
                R.string.settings_block_screenshots_summary, current.blockScreenshots,
                viewModel::setBlockScreenshots
            ),
            segmentedShape(1, ROWS)
        )
        SwitchRow(
            SwitchSetting(
                R.string.settings_incognito_keyboard,
                R.string.settings_incognito_keyboard_summary, current.incognitoKeyboard,
                viewModel::setIncognitoKeyboard
            ),
            segmentedShape(ROWS - 1, ROWS)
        )
    }
}

// The rows that are always there: they alone give the card its round first and last corners.
private const val ROWS = 3

/**
 * How long after leaving the app it locks: one choice of four, so a connected toggle group, with
 * what the chosen delay does written under it.
 */
@Composable
internal fun LockDelay(selected: LockTimeout, onSelect: (LockTimeout) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = segmentedShape(1, ROWS), color = colors.card, modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
        ) {
            Text(
                stringResource(R.string.settings_lock_timeout),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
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
