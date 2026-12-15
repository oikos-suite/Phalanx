package org.phalanx.android.ui.screens.room

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.LocalUiSounds
import org.phalanx.android.ui.components.UiSound
import org.phalanx.android.ui.components.glassControlColor
import org.phalanx.android.ui.components.pressShrink
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.Symbols

private const val MAX_LINES = 6
private val ButtonSize = 52.dp
private val SendShape = RoundedCornerShape(18.dp)

/** Attach, the text, then send, which is a microphone while there is nothing to send. */
@Composable
internal fun InputRow(
    state: ComposerState,
    actions: ComposerActions,
    enterToSend: Boolean,
    parts: Int = 1,
    attaching: Boolean = false
) {
    // Replying to or editing a message means typing next: focusing the field brings the keyboard up.
    val focus = remember { FocusRequester() }
    LaunchedEffect(state.mode) {
        if (state.mode != ComposerMode.New) focus.requestFocus()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Centred on the field's single-line height, and stays at the bottom as the field grows.
        Box(Modifier.height(TextFieldHeight), contentAlignment = Alignment.Center) {
            AttachButton(attaching, enabled = state.mode !is ComposerMode.Edit, onClick = actions.onAttach)
        }
        // On the composer's glass, a control's see-through ground; on the chat, a solid pill.
        val field = if (LocalPageGlass.current != null) {
            glassControlColor()
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
        TextField(
            value = state.input,
            onValueChange = actions.onDraftChange,
            modifier = Modifier.weight(1f).focusRequester(focus).composerAnchor(LocalComposerAnchor.current),
            placeholder = { Text(stringResource(R.string.composer_hint)) },
            shape = RoundedCornerShape(26.dp),
            maxLines = MAX_LINES,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = if (enterToSend) ImeAction.Send else ImeAction.Default
            ),
            keyboardActions = KeyboardActions(onSend = { if (state.canSend) actions.onSend() }),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedContainerColor = field,
                unfocusedContainerColor = field
            )
        )
        Box(Modifier.height(TextFieldHeight), contentAlignment = Alignment.Center) {
            SendOrRecord(state, actions, parts)
        }
    }
}

@Composable
private fun SendOrRecord(state: ComposerState, actions: ComposerActions, parts: Int) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = state.showsMic,
        transitionSpec = {
            (scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec())) togetherWith
                (scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()))
        }
    ) { mic ->
        if (mic) {
            val interaction = remember { MutableInteractionSource() }
            // The chat's own colour, like the user's bubbles: speaking is sending too.
            val tint = LocalRoomTint.current.takeOrElse { MaterialTheme.colorScheme.primary }
            FilledIconButton(
                onClick = withHaptic(HapticFeedbackType.ToggleOn, actions.onRecord),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = tint, contentColor = inkOn(tint)),
                modifier = Modifier.size(ButtonSize).pressShrink(interaction),
                interactionSource = interaction
            ) {
                Icon(Symbols.Mic, contentDescription = stringResource(R.string.composer_record))
            }
        } else {
            val editing = state.mode is ComposerMode.Edit
            SendButton(
                editing = editing,
                parts = if (editing) 1 else parts,
                enabled = state.canSend,
                onSend = actions.onSend,
                // Only text can wait: attachments and edits go now.
                onLongPress = actions.onSchedule.takeIf { !editing && state.attachments.isEmpty() }
            )
        }
    }
}

/** A filled round button; a long press, where offered, opens scheduling with a haptic tick. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SendButton(
    editing: Boolean,
    parts: Int,
    enabled: Boolean,
    onSend: () -> Unit,
    onLongPress: (() -> Unit)?
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val sounds = LocalUiSounds.current
    val scheduleLabel = stringResource(R.string.schedule_action)
    val interaction = remember { MutableInteractionSource() }
    val motion = MaterialTheme.motionScheme
    // The chat's own colour, like the microphone it replaces: the button keeps its colour as typing starts.
    val tint = LocalRoomTint.current.takeOrElse { colors.primary }
    Box {
        Surface(
            shape = SendShape,
            color = if (enabled) tint else colors.onSurface.copy(alpha = DISABLED_ALPHA),
            contentColor = if (enabled) inkOn(tint) else colors.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA),
            modifier = Modifier
                .size(ButtonSize)
                .pressShrink(interaction)
                .clip(SendShape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                        sounds.play(UiSound.Sent)
                        onSend()
                    },
                    onLongClickLabel = if (onLongPress != null) scheduleLabel else null,
                    onLongClick = onLongPress?.let { open ->
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            open()
                        }
                    }
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    if (editing) Symbols.Check else Symbols.Send,
                    contentDescription = when {
                        editing -> stringResource(R.string.composer_save_edit)
                        parts > 1 -> pluralStringResource(R.plurals.composer_send_parts, parts, parts)
                        else -> stringResource(R.string.composer_send)
                    }
                )
            }
        }
        // The count of messages a split draft goes out as, on the button that sends them.
        AnimatedVisibility(
            visible = parts > 1,
            enter = scaleIn(motion.fastSpatialSpec()),
            exit = scaleOut(motion.fastSpatialSpec()),
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-4).dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Box(
                    Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp).padding(horizontal = 4.dp),
                    Alignment.Center
                ) {
                    Text(parts.toString(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private const val DISABLED_ALPHA = 0.12f
private const val DISABLED_CONTENT_ALPHA = 0.38f

// TextField's minimum height in Material 3, so the side buttons line up with a one-line field.
private val TextFieldHeight = 56.dp
