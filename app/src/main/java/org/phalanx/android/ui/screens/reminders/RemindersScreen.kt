package org.phalanx.android.ui.screens.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch
import org.phalanx.android.R
import org.phalanx.android.data.model.Reminder
import org.phalanx.android.ui.components.CardTag
import org.phalanx.android.ui.components.PhalanxSnackbarHost
import org.phalanx.android.ui.components.SavedMessageCard
import org.phalanx.android.ui.components.ScreenContainer
import org.phalanx.android.ui.components.ScreenTopBar
import org.phalanx.android.ui.components.listEntrance
import org.phalanx.android.ui.components.rememberIntro
import org.phalanx.android.ui.components.screenGround
import org.phalanx.android.ui.components.showUndo
import org.phalanx.android.ui.theme.Symbols

/** Every reminder still to come, soonest first: one opens its message, or is cancelled. */
@Composable
fun RemindersScreen(
    onBack: () -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val cancelled = stringResource(R.string.reminders_cancelled)
    val undo = stringResource(R.string.undo)
    RemindersLayout(reminders, snackbar, onBack, onOpenMessage) { reminder ->
        // Cancelling can be taken back for as long as the note shows.
        viewModel.cancel(reminder.id)
        scope.launch { snackbar.showUndo(cancelled, undo) { viewModel.restore(reminder) } }
    }
}

/** The reminders, grouped by day, from what [RemindersScreen] collects. */
@Composable
internal fun RemindersLayout(
    reminders: List<Reminder>,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    cancel: (Reminder) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val motion = MaterialTheme.motionScheme
    val intro = rememberIntro()
    Scaffold(
        modifier = Modifier.screenGround(scrollBehavior),
        containerColor = ScreenContainer,
        snackbarHost = { PhalanxSnackbarHost(snackbar) },
        topBar = {
            ScreenTopBar(
                title = stringResource(R.string.reminders_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (reminders.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.reminders_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
            // Grouped by day, today first, each day under its name.
            var index = 0
            reminders.groupBy { dayOf(it.remindAtMillis) }.forEach { (day, due) ->
                item(key = "day $day", contentType = "day") { DayLabel(day) }
                due.forEach { reminder ->
                    val order = index++
                    item(key = reminder.id) {
                        SavedMessageCard(
                            face = reminder.roomName,
                            place = reminder.roomName,
                            text = reminder.preview,
                            tag = {
                                CardTag(
                                    Symbols.Schedule,
                                    timeOf(reminder),
                                    ringing = reminder.remindAtMillis - System.currentTimeMillis() < SOON_MILLIS
                                )
                            },
                            action = {
                                IconButton(onClick = { cancel(reminder) }) {
                                    Icon(
                                        Symbols.Close,
                                        contentDescription = stringResource(R.string.reminders_cancel),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = { onOpenMessage(reminder.roomId, reminder.eventId) },
                            // A cancelled reminder folds away and the rest close the gap.
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = motion.defaultEffectsSpec(),
                                    placementSpec = motion.defaultSpatialSpec(),
                                    fadeOutSpec = motion.fastEffectsSpec()
                                )
                                .listEntrance(order, intro)
                        )
                    }
                }
            }
        }
    }
}

/** Today, tomorrow, or the date, as the section a reminder falls under. */
@Composable
private fun DayLabel(day: LocalDate) {
    val today = LocalDate.now()
    Text(
        text = when (day) {
            today -> stringResource(R.string.reminders_today)
            today.plusDays(1) -> stringResource(R.string.reminders_tomorrow)
            else -> DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).format(day)
        },
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

private fun dayOf(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

// Due within the hour: its clock rings.
private const val SOON_MILLIS = 3_600_000L

private fun timeOf(reminder: Reminder): String {
    val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    return formatter.format(Instant.ofEpochMilli(reminder.remindAtMillis).atZone(ZoneId.systemDefault()))
}
