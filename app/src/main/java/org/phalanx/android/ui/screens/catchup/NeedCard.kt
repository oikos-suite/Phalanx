package org.phalanx.android.ui.screens.catchup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.ZonedDateTime
import org.phalanx.android.R
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressOutlinedButton
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.screens.room.TimePreset
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.faceShape

/**
 * One thing waiting on the user, as a card of its own: a tag saying what kind, the chat and what
 * it is about, and what can be done right there. Marked done, it flies off to the side.
 */
@Composable
internal fun NeedCard(
    need: Need,
    reminding: Reminding,
    onReply: () -> Unit,
    onRemind: (Reminding) -> Unit,
    onPick: (Long) -> Unit,
    onUndoReminder: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val away = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    val throwSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(leaving) {
        if (leaving) {
            away.animateTo(1f, throwSpec)
            onDone()
        }
    }
    Surface(
        shape = CardShape,
        color = colors.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = away.value * size.width
                alpha = 1f - away.value
            }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val waiting = need.kind == NeedKind.Waiting
            Surface(
                shape = CircleShape,
                // Waiting on the user takes the tonal accent; a promise stays a quiet step up.
                color = if (waiting) colors.secondaryContainer else colors.surfaceContainerHighest,
                contentColor = if (waiting) colors.onSecondaryContainer else colors.onSurfaceVariant
            ) {
                Text(
                    stringResource(if (waiting) R.string.catch_up_tag_question else R.string.catch_up_tag_promised),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MatrixAvatar(
                    name = need.card.room.name,
                    media = need.card.room.avatar,
                    size = 40.dp,
                    shape = faceShape(need.card.room.isDirect)
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        need.card.room.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(need.text, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = reminding,
                contentKey = { it::class },
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
                label = "reminding"
            ) { state ->
                when (state) {
                    Reminding.Idle -> IdleActions(
                        need.kind,
                        onReply,
                        { onRemind(Reminding.Picking) },
                        { leaving = true }
                    )
                    Reminding.Picking -> PresetChips(onPick) { onRemind(Reminding.Idle) }
                    is Reminding.Set -> ReminderSet(onUndoReminder)
                }
            }
        }
    }
}

/** The main way forward filled, "done" outlined, and the reminder a tonal button at the row's end. */
@Composable
private fun IdleActions(kind: NeedKind, onReply: () -> Unit, onRemind: () -> Unit, onDone: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // A promise has nothing to reply to, so reminding is its main way forward.
        if (kind == NeedKind.Waiting) {
            PressButton(onClick = onReply, modifier = Modifier.height(40.dp)) {
                Text(stringResource(R.string.catch_up_reply))
            }
        } else {
            PressButton(onClick = onRemind, modifier = Modifier.height(40.dp)) {
                Text(stringResource(R.string.remind_title))
            }
        }
        PressOutlinedButton(onClick = onDone, modifier = Modifier.height(40.dp)) {
            Text(stringResource(R.string.catch_up_done_short))
        }
        Spacer(Modifier.weight(1f))
        if (kind == NeedKind.Waiting) {
            // A button like its neighbours, at their height and on the card's edge, not a bare glyph.
            FilledTonalIconButton(onClick = onRemind, modifier = Modifier.size(40.dp)) {
                Icon(
                    Symbols.AlarmOn,
                    contentDescription = stringResource(R.string.remind_title),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PresetChips(onPick: (Long) -> Unit, onCancel: () -> Unit) {
    val now = ZonedDateTime.now()
    FlowRow(
        verticalArrangement = Arrangement.Center,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        TimePreset.available(now).forEachIndexed { index, preset ->
            PressButton(
                onClick = { onPick(preset.at(now)) },
                modifier = Modifier.heightIn(min = 44.dp).riseIn(stagger(index, step = CHIP_STEP))
            ) { Text(stringResource(preset.label)) }
        }
        IconButton(onClick = onCancel) {
            Icon(Symbols.Close, contentDescription = stringResource(R.string.catch_up_cancel_reminder))
        }
    }
}

@Composable
private fun ReminderSet(onUndo: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(top = 8.dp).riseIn(0L)
    ) {
        Icon(Symbols.AlarmOn, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(
            stringResource(R.string.remind_done),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        PressTextButton(onClick = onUndo) { Text(stringResource(R.string.undo)) }
    }
}

private const val CHIP_STEP = 50L
