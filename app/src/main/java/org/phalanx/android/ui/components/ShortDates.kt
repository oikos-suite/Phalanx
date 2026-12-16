package org.phalanx.android.ui.components

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Dates under a row, as short as they stay unambiguous: the month abbreviated, and the year only
 * when it isn't this one, so a line of them fits beside what it describes.
 */
internal object ShortDates {
    fun date(millis: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String =
        format(at(millis, zone), locale, "dMMM")

    fun dateTime(millis: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String =
        format(at(millis, zone), locale, "dMMMjm")

    /** [millis] as it reads after [earlier] on the same line: the time alone when both fall on one day. */
    fun following(earlier: Long, millis: Long, locale: Locale, zone: ZoneId = ZoneId.systemDefault()): String {
        val moment = at(millis, zone)
        if (moment.toLocalDate() != at(earlier, zone).toLocalDate()) return format(moment, locale, "dMMMjm")
        return DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(moment)
    }

    private fun at(millis: Long, zone: ZoneId): ZonedDateTime = Instant.ofEpochMilli(millis).atZone(zone)

    private fun format(moment: ZonedDateTime, locale: Locale, skeleton: String): String {
        val full = if (moment.year == LocalDate.now(moment.zone).year) skeleton else skeleton + "yyyy"
        return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, full), locale).format(moment)
    }
}

/** The locale dates are written in: the one the screen's strings come in. */
@Composable
internal fun dateLocale(): Locale = LocalConfiguration.current.locales[0]
