package org.phalanx.android.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.phalanx.android.R
import org.phalanx.android.data.model.AppSettings
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/**
 * The morning catch-up: a switch, then, once on, the time it comes at. Shown under summaries,
 * which it needs: the catch-up it opens is written by the same model.
 */
@Composable
internal fun MorningCatchUpSetting(current: AppSettings, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) { MorningRows(current, viewModel) }
}

@Composable
private fun MorningRows(current: AppSettings, viewModel: SettingsViewModel) {
    val on = current.morningCatchUp
    val rows = if (on) 2 else 1
    SegmentedRow(
        headline = stringResource(R.string.settings_morning),
        supporting = stringResource(R.string.settings_morning_summary),
        shape = segmentedShape(0, rows),
        leading = { Icon(Symbols.WbSunny, contentDescription = null) },
        interaction = Modifier.hapticToggleable(
            value = on,
            role = Role.Switch,
            onValueChange = viewModel::setMorningCatchUp
        ),
        trailing = { CheckSwitch(on) }
    )
    if (!on) return
    var picking by rememberSaveable { mutableStateOf(false) }
    val minutes = current.morningCatchUpMinutes
    val time = LocalTime.of(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR)
    val formatter = remember { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT) }
    SegmentedRow(
        headline = stringResource(R.string.settings_morning_time),
        supporting = time.format(formatter),
        shape = segmentedShape(1, rows),
        leading = { Icon(Symbols.Schedule, contentDescription = null) },
        interaction = Modifier.clickable { picking = true }
    )
    if (picking) {
        MorningTimeDialog(time, onDismiss = { picking = false }) {
            viewModel.setMorningCatchUpMinutes(it.hour * MINUTES_PER_HOUR + it.minute)
        }
    }
}

@Composable
private fun MorningTimeDialog(initial: LocalTime, onDismiss: () -> Unit, onPick: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_morning_time)) },
        text = { TimePicker(state) },
        confirmButton = {
            PressTextButton(onClick = {
                onPick(LocalTime.of(state.hour, state.minute))
                onDismiss()
            }) { Text(stringResource(R.string.settings_morning_set)) }
        },
        dismissButton = {
            PressTextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

private const val MINUTES_PER_HOUR = 60
