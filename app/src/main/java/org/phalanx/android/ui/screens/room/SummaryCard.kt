package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.core.ai.SummaryPoint
import org.phalanx.android.core.ai.SummaryScope
import org.phalanx.android.ui.components.CloudNote
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.Symbols

/**
 * The summary, in the conversation rather than over it: a card at the top of the timeline that
 * writes itself as the model goes, then lists its points, each leading to the message it cites.
 * Jumping to one folds the card to its header, so the summary stays at hand while reading; it
 * leaves only when closed. [SummaryViewModel] decides what it covers.
 */
@Composable
internal fun SummaryCard(summary: SummaryViewModel, room: RoomViewModel, modifier: Modifier = Modifier) {
    val state by summary.state.collectAsStateWithLifecycle()
    val inCloud by summary.inCloud.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(true) }
    val running = state is SummaryState.Running
    // A new summary opens the card again, even if the last one was folded.
    LaunchedEffect(running) { if (running) expanded = true }
    // The last state stays drawn while the card leaves.
    var shown by remember { mutableStateOf(state) }
    if (state != SummaryState.Idle) shown = state
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = state != SummaryState.Idle,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = Elevation.Resting,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .fillMaxWidth()
                .animateContentSize(motion.defaultSpatialSpec())
        ) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardHeader(shown, expanded, onToggle = { expanded = !expanded }, onClose = summary::dismiss)
                if (expanded) {
                    CardBody(shown, inCloud) { eventId ->
                        expanded = false
                        room.jumpTo(eventId)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardHeader(state: SummaryState, expanded: Boolean, onToggle: () -> Unit, onClose: () -> Unit) {
    val turn by animateFloatAsState(if (expanded) HALF_TURN else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Symbols.Summarize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.summary_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
            val line = when (state) {
                is SummaryState.Done -> stringResource(scopeText(state.scope), state.count)
                is SummaryState.Running -> stringResource(R.string.summary_working)
                else -> null
            }
            line?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (state is SummaryState.Running) LoadingIndicator(Modifier.size(24.dp))
        IconButton(onClick = onToggle) {
            Icon(
                Symbols.KeyboardArrowDown,
                contentDescription = stringResource(if (expanded) R.string.summary_fold else R.string.summary_unfold),
                modifier = Modifier.rotate(turn)
            )
        }
        IconButton(onClick = onClose) {
            Icon(Symbols.Close, contentDescription = stringResource(R.string.summary_close))
        }
    }
}

@Composable
private fun CardBody(state: SummaryState, inCloud: Boolean, onJump: (String) -> Unit) {
    Column(
        modifier = Modifier
            .padding(end = 12.dp)
            .heightIn(max = BodyMaxHeight)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (inCloud) CloudNote()
        when (state) {
            is SummaryState.Running -> if (state.text.isNotEmpty()) {
                SelectionContainer {
                    Text(summaryMarkdown(state.text), style = MaterialTheme.typography.bodyMedium)
                }
            }
            is SummaryState.Done -> {
                state.savedAtMillis?.let { saved ->
                    Text(
                        stringResource(R.string.summary_saved, clockTime(saved)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.points.forEach { Point(it, onJump) }
                }
                Text(
                    stringResource(R.string.summary_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is SummaryState.Failed ->
                Text(stringResource(state.message), style = MaterialTheme.typography.bodyMedium)
            SummaryState.Idle -> Unit
        }
    }
}

private val BodyMaxHeight = 360.dp
private const val HALF_TURN = 180f

@StringRes
private fun scopeText(scope: SummaryScope): Int = when (scope) {
    SummaryScope.Latest -> R.string.summary_scope
    SummaryScope.Unread -> R.string.summary_scope_unread
    SummaryScope.SinceLast -> R.string.summary_scope_since_last
}

/** A point on a tonal row; one that cites a message is a button to it. */
@Composable
private fun Point(point: SummaryPoint, onJump: (String) -> Unit) {
    val eventId = point.eventId
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                summaryMarkdown(point.text),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            if (eventId != null) {
                Icon(Symbols.KeyboardArrowRight, contentDescription = stringResource(R.string.summary_point_jump))
            }
        }
    }
    val shape = RoundedCornerShape(16.dp)
    val color = MaterialTheme.colorScheme.surfaceContainerHighest
    if (eventId == null) {
        Surface(shape = shape, color = color, modifier = Modifier.fillMaxWidth(), content = content)
    } else {
        Surface(
            onClick = { onJump(eventId) },
            shape = shape,
            color = color,
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}
