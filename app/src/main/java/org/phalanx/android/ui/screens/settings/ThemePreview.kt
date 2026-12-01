package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import org.phalanx.android.R
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.ui.components.InitialAvatar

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
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = description }
    ) {
        Column(
            modifier = Modifier.padding(16.dp).animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InitialAvatar(
                    name = stringResource(R.string.settings_preview_sender),
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    size = 32.dp,
                    container = colors.tertiaryContainer,
                    content = colors.onTertiaryContainer,
                    textStyle = MaterialTheme.typography.labelLarge
                )
                Bubble(stringResource(R.string.settings_preview_incoming), style, own = false)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Bubble(stringResource(R.string.settings_preview_outgoing), style, own = true)
            }
        }
    }
}

@Composable
private fun Bubble(text: String, style: TextStyle, own: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (own) colors.primary else colors.surfaceContainerHighest,
        contentColor = if (own) colors.onPrimary else colors.onSurface,
        modifier = Modifier.widthIn(max = 240.dp)
    ) {
        Text(text, style = style, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
    }
}
