package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import org.phalanx.android.R
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Hue
import org.phalanx.android.ui.theme.bubbleOf
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control

/**
 * Two messages drawn with the theme as it stands, so a change of theme, colours or text size shows
 * on a conversation at once instead of only after leaving the settings.
 */
@Composable
internal fun ThemePreview(textSize: TextSize, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val base = MaterialTheme.typography.bodyLarge
    val style = base.copy(
        fontSize = base.fontSize * textSize.scale,
        lineHeight = if (base.lineHeight.isSpecified) base.lineHeight * textSize.scale else base.lineHeight
    )
    val description = stringResource(R.string.settings_preview)
    val chat = stringResource(R.string.settings_preview_chat)
    Surface(
        shape = CardShape,
        color = colors.card,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = description }
    ) {
        Column(
            modifier = Modifier.padding(16.dp).animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InitialAvatar(name = chat, size = 32.dp, textStyle = MaterialTheme.typography.labelLarge)
                Text(chat, style = MaterialTheme.typography.labelLarge)
            }
            Bubble(stringResource(R.string.settings_preview_incoming), style, tone = null)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                val tone = colors.bubbleOf(Hue.of(chat).seed)
                Bubble(stringResource(R.string.settings_preview_outgoing), style, tone)
            }
        }
    }
}

/** A message as the chat draws it: the user's own in the chat's colour, tails towards each side. */
@Composable
private fun Bubble(text: String, style: TextStyle, tone: Color?) {
    val colors = MaterialTheme.colorScheme
    val own = tone != null
    Surface(
        shape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (own) 20.dp else 6.dp,
            bottomEnd = if (own) 6.dp else 20.dp
        ),
        color = tone ?: colors.control,
        contentColor = if (own) Color.White else colors.onSurface,
        modifier = Modifier.widthIn(max = 240.dp)
    ) {
        Text(text, style = style, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
