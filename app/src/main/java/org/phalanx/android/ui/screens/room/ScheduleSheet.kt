package org.phalanx.android.ui.screens.room

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SheetTitle
import org.phalanx.android.ui.components.rememberFullSheetState
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.raised

/**
 * A time in the future: a few one-tap choices, or any date and time. When to send the message
 * being typed, or when to be reminded of one, as [title] says; [preview] quotes what it is about.
 * A tapped choice lights up and ticks before the sheet goes, so the pick is seen to land.
 */
@Composable
internal fun ScheduleSheet(
    exact: Boolean,
    onDismiss: () -> Unit,
    onPick: (Long) -> Unit,
    @StringRes title: Int = R.string.schedule_title,
    preview: String? = null
) {
    val zone = ZoneId.systemDefault()
    val now = ZonedDateTime.now(zone)
    var picking by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<TimePreset?>(null) }
    LaunchedEffect(chosen) {
        chosen?.let {
            delay(SEEN_MILLIS)
            onPick(it.at(now))
        }
    }
    ModalSheet(onDismissRequest = onDismiss, sheetState = rememberFullSheetState()) {
        SheetTitle(stringResource(title))
        preview?.let {
            Text(
                stringResource(R.string.transcript_quoted, it),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
            )
        }
        val presets = TimePreset.available(now)
        val choices = presets.size + 1
        Column(
            verticalArrangement = Arrangement.spacedBy(SegmentGap),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            presets.forEachIndexed { index, preset ->
                Choice(
                    Symbols.Schedule,
                    stringResource(preset.label),
                    selected = preset == chosen,
                    shape = segmentedShape(index, choices)
                ) { if (chosen == null) chosen = preset }
            }
            Choice(
                Symbols.EditCalendar,
                stringResource(R.string.schedule_pick),
                selected = false,
                shape = segmentedShape(choices - 1, choices)
            ) { picking = true }
        }
        ExactTimingRow(exact, Modifier.padding(16.dp))
    }
    if (picking) DateTimeDialog(onDismiss = { picking = false }, onPick = onPick)
}

/** One time to pick; picked, it fills with the primary container and its icon turns into a tick. */
@Composable
private fun Choice(icon: ImageVector, label: String, selected: Boolean, shape: Shape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val container by animateColorAsState(
        if (selected) colors.primaryContainer else colors.raised,
        motion.defaultEffectsSpec()
    )
    val ink by animateColorAsState(
        if (selected) colors.onPrimaryContainer else colors.onSurface,
        motion.defaultEffectsSpec()
    )
    SegmentedRow(
        headline = label,
        shape = shape,
        headlineColor = ink,
        container = container,
        interaction = Modifier.clickable(role = Role.Button, onClick = onClick),
        leading = {
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    (scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()))
                        .togetherWith(fadeOut(motion.fastEffectsSpec()))
                }
            ) { ticked ->
                Icon(
                    if (ticked) Symbols.Check else icon,
                    contentDescription = null,
                    tint = if (ticked) ink else colors.onSurfaceVariant
                )
            }
        }
    )
}

/**
 * Whether the system lets the message leave on the minute. Android only grants exact alarms from
 * its own settings, so the switch opens that page; before Android 12 they are always allowed.
 */
@Composable
private fun ExactTimingRow(exact: Boolean, modifier: Modifier) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val context = LocalContext.current
    fun open() {
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
        )
    }
    SegmentedRow(
        headline = stringResource(R.string.schedule_exact),
        supporting = if (exact) null else stringResource(R.string.schedule_exact_summary),
        shape = segmentedShape(0, 1),
        container = MaterialTheme.colorScheme.raised,
        modifier = modifier,
        interaction = Modifier.toggleable(value = exact, role = Role.Switch, onValueChange = { open() }),
        trailing = { CheckSwitch(exact) }
    )
}

// Long enough to see the choice light up and tick before the sheet goes.
private const val SEEN_MILLIS = 280L
