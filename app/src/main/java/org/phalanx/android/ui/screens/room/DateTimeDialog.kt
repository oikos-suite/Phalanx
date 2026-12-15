package org.phalanx.android.ui.screens.room

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressTextButton

/** A date, then a time; only future days can be chosen. */
@Composable
internal fun DateTimeDialog(onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val today = LocalDate.now()
    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isBefore(today)
        }
    )
    var date by remember { mutableStateOf<LocalDate?>(null) }
    val chosen = date
    if (chosen == null) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                PressTextButton(onClick = {
                    date = dateState.selectedDateMillis?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                }) { Text(stringResource(R.string.schedule_next)) }
            },
            dismissButton = { PressTextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
        ) { DatePicker(dateState) }
        return
    }
    val next = LocalTime.now().plusHours(1)
    val timeState = rememberTimePickerState(initialHour = next.hour, initialMinute = 0)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.schedule_pick)) },
        text = { TimePicker(timeState) },
        confirmButton = {
            PressTextButton(onClick = {
                val at = chosen.atTime(timeState.hour, timeState.minute).atZone(ZoneId.systemDefault())
                // A time already past today means the user wants it now rather than never.
                onPick(maxOf(at.millis(), System.currentTimeMillis()))
                onDismiss()
            }) { Text(stringResource(R.string.schedule_action)) }
        },
        dismissButton = { PressTextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

private fun ZonedDateTime.millis(): Long = toInstant().toEpochMilli()
