package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.time.LocalTime
import org.phalanx.android.R

/**
 * The room list's headline: a greeting for the time of day, as Wanda opens. Read once when the
 * list is composed; it does not tick while the screen stays open.
 */
@StringRes
@Composable
internal fun rememberGreeting(): Int = remember { greetingFor(LocalTime.now().hour) }

@StringRes
internal fun greetingFor(hour: Int): Int = when (hour) {
    in MORNING_FROM until AFTERNOON_FROM -> R.string.roomlist_greeting_morning
    in AFTERNOON_FROM until EVENING_FROM -> R.string.roomlist_greeting_afternoon
    in EVENING_FROM until NIGHT_FROM -> R.string.roomlist_greeting_evening
    else -> R.string.roomlist_greeting_night
}

private const val MORNING_FROM = 5
private const val AFTERNOON_FROM = 12
private const val EVENING_FROM = 18
private const val NIGHT_FROM = 23
