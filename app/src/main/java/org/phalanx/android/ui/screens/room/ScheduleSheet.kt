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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.ui.components.ModalSheet
import org.phalanx.android.ui.theme.Symbols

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
    ModalSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
            preview?.let {
                Text(
                    stringResource(R.string.transcript_quoted, it),
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TimePreset.available(now).forEach { preset ->
                    Choice(Symbols.Schedule, stringResource(preset.label), selected = preset == chosen) {
                        if (chosen == null) chosen = preset
                    }
                }
                Choice(Symbols.EditCalendar, stringResource(R.string.schedule_pick), selected = false) {
                    picking = true
                }
            }
            ExactTimingRow(exact)
        }
    }
    if (picking) DateTimeDialog(onDismiss = { picking = false }, onPick = onPick)
}

/** A 48dp outlined choice; picked, it fills with the primary container and a tick slides in. */
@Composable
private fun Choice(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val container by animateColorAsState(
        if (selected) colors.primaryContainer else Color.Transparent,
        motion.defaultEffectsSpec()
    )
    val ink by animateColorAsState(
        if (selected) colors.onPrimaryContainer else colors.onSurface,
        motion.defaultEffectsSpec()
    )
    val edge by animateColorAsState(
        if (selected) colors.primaryContainer else colors.outlineVariant,
        motion.defaultEffectsSpec()
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = ink,
        border = BorderStroke(1.dp, edge),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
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
                    tint = if (ticked) ink else colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp))
        }
    }
}

/**
 * Whether the system lets the message leave on the minute. Android only grants exact alarms from
 * its own settings, so the switch opens that page; before Android 12 they are always allowed.
 */
@Composable
private fun ExactTimingRow(exact: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val context = LocalContext.current
    fun open() {
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .toggleable(value = exact, role = Role.Switch, onValueChange = { open() })
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                stringResource(R.string.schedule_exact),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
            )
            if (!exact) {
                Text(
                    stringResource(R.string.schedule_exact_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = exact, onCheckedChange = null)
    }
}

// Long enough to see the choice light up and tick before the sheet goes.
private const val SEEN_MILLIS = 280L
