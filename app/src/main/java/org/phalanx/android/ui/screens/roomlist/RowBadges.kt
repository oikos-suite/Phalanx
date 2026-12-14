package org.phalanx.android.ui.screens.roomlist

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.phalanx.android.R
import org.phalanx.android.ui.theme.tabular

@Composable
internal fun UnreadDot() {
    val description = stringResource(R.string.roomlist_marked_unread)
    Box(
        Modifier
            .size(12.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .semantics { contentDescription = description }
    )
}

@Composable
internal fun UnreadBadge(count: Long, mention: Boolean, muted: Boolean) {
    val quantity = count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val description = pluralStringResource(R.plurals.roomlist_unread, quantity, count)
    Surface(
        shape = CircleShape,
        // A quiet room still counts its messages, quietly; a mention that reaches the user stands out.
        color = when {
            mention -> MaterialTheme.colorScheme.error
            muted -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.primary
        },
        contentColor = when {
            mention -> MaterialTheme.colorScheme.onError
            muted -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onPrimary
        },
        modifier = Modifier
            .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
            .semantics { contentDescription = description }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            // A new message rolls the count up, like an odometer.
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    (slideInVertically(motion.fastSpatialSpec()) { it } + fadeIn(motion.fastEffectsSpec())) togetherWith
                        (slideOutVertically(motion.fastSpatialSpec()) { -it } + fadeOut(motion.fastEffectsSpec()))
                }
            ) { shown ->
                Text(
                    text = if (shown > MAX_BADGE) "$MAX_BADGE+" else shown.toString(),
                    style = MaterialTheme.typography.labelSmall.tabular()
                )
            }
        }
    }
}

private const val MAX_BADGE = 99L

/**
 * How long ago, the way people say it: the time today, "Yesterday", the short weekday within the
 * week, then the day and month, with the year only once it is another year.
 */
internal fun formatActivity(context: Context, millis: Long): String {
    val zone = ZoneId.systemDefault()
    val moment = Instant.ofEpochMilli(millis).atZone(zone)
    val day = moment.toLocalDate()
    val today = LocalDate.now(zone)
    val locale = context.resources.configuration.locales[0]
    val dated = { skeleton: String ->
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(day)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    }
    return when {
        day == today -> DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(moment)
        day == today.minusDays(1) -> context.getString(R.string.timeline_yesterday)
        day.isAfter(today.minusDays(WEEK_DAYS)) -> dated("EEE")
        day.year == today.year -> dated("dMMM")
        else -> dated("dMMMyyyy")
    }
}

private const val WEEK_DAYS = 7L
