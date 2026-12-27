package org.phalanx.android.ui.screens.room

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.ReplyPreview
import org.phalanx.android.data.model.ScheduledMessage
import org.phalanx.android.ui.theme.MediumShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.page
import org.phalanx.android.ui.theme.raised

/** Sits in the Scaffold's bottom bar, so it owns the keyboard and navigation-bar insets itself. */
@Composable
internal fun Composer(
    state: ComposerState,
    actions: ComposerActions,
    enterToSend: Boolean,
    scheduled: List<ScheduledMessage>,
    /** A speech model is there, so a recording can become text. */
    canDictate: Boolean,
    /** A recording is being written out into the draft. */
    dictating: Boolean,
    modifier: Modifier = Modifier,
    /** How many messages the draft goes out as, when a network splits it. */
    parts: Int = 1,
    /** The "+" is open: the composer rises into a panel holding [tray]. */
    attaching: Boolean = false,
    tray: @Composable () -> Unit = {}
) {
    val motion = MaterialTheme.motionScheme
    ComposerPanel(attaching, modifier) {
        val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        Column(Modifier.windowInsetsPadding(insets)) {
            tray()
            AnimatedVisibility(
                visible = scheduled.isNotEmpty(),
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
            ) {
                ScheduledStrip(scheduled, actions.onSendScheduledNow, actions.onCancelScheduled)
            }
            ModeBanner(state.mode, actions.onCancelMode)
            AnimatedVisibility(
                visible = state.suggestions.isNotEmpty(),
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
            ) {
                MentionSuggestions(state.suggestions, actions.onPickSuggestion)
            }
            AnimatedVisibility(
                visible = state.emoteSuggestions.isNotEmpty(),
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
            ) {
                EmoteSuggestions(state.emoteSuggestions, actions.onPickEmote)
            }
            AnimatedVisibility(
                visible = state.attachments.isNotEmpty(),
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
            ) {
                AttachmentStrip(state.attachments, actions.onRemoveAttachment, actions.onEditAttachment)
            }
            if (state.attachments.isEmpty() && state.mode !is ComposerMode.Edit) {
                KitchenSuggestions(state.draft, actions.onSendMix)
            }
            AnimatedVisibility(
                visible = dictating,
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
            ) {
                DictatingRow()
            }
            val fade = motion.defaultEffectsSpec<Float>()
            AnimatedContent(
                targetState = state.recording != null,
                transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) }
            ) { recording ->
                if (recording) {
                    RecordingRow(
                        levels = state.recording.orEmpty(),
                        onCancel = actions.onCancelRecording,
                        onSend = actions.onSendRecording,
                        onDictate = actions.onDictateRecording.takeIf { canDictate }
                    )
                } else {
                    InputRow(state, actions, enterToSend, parts, attaching)
                }
            }
        }
    }
}

/**
 * The composer's ground: none of its own, only the page rising out of the messages behind it, so
 * the field floats at the foot of the chat. The "+" ([attaching]) lifts it into a card that holds
 * the tray.
 */
@Composable
internal fun ComposerPanel(attaching: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val page = colors.page
    val fade = remember(page) { Brush.verticalGradient(0f to page.copy(alpha = 0f), FADE_FULL to page) }
    val panel by animateColorAsState(
        colors.card.copy(alpha = if (attaching) 1f else 0f),
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    Surface(
        color = panel,
        contentColor = colors.onSurface,
        shape = PanelShape,
        modifier = modifier.background(fade),
        content = content
    )
}

/** While a recording turns into text, a tag over the field: the words land in the draft as written. */
@Composable
private fun DictatingRow() {
    Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.raised) {
            Row(
                modifier = Modifier.height(32.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoadingIndicator(Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.composer_dictating),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/** Kept on screen through the collapse animation with the last target, so it doesn't blank out. */
@Composable
private fun ModeBanner(mode: ComposerMode, onCancel: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    var shown by remember { mutableStateOf(mode) }
    if (mode != ComposerMode.New) shown = mode
    AnimatedVisibility(
        visible = mode != ComposerMode.New,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
    ) {
        val (preview, cancel) = when (val target = shown) {
            ComposerMode.New -> return@AnimatedVisibility
            is ComposerMode.Reply -> ReplyPreview(
                stringResource(R.string.composer_replying_to, target.message.senderName),
                target.message.body
            ) to R.string.composer_reply_cancel
            is ComposerMode.Edit -> ReplyPreview(
                stringResource(R.string.composer_editing),
                target.message.body
            ) to R.string.composer_edit_cancel
        }
        // A card of its own over the chat, as the composer has none.
        Surface(
            shape = MediumShape,
            color = MaterialTheme.colorScheme.card,
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp)
        ) {
            Row(Modifier.padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                ReplyQuote(preview, Modifier.weight(1f))
                IconButton(onClick = onCancel) {
                    Icon(Symbols.Close, contentDescription = stringResource(cancel))
                }
            }
        }
    }
}

private val PanelShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

// The messages are gone behind the lower two thirds, where the field is.
private const val FADE_FULL = 0.35f
