package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.util.Locale
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressTonalButton
import org.phalanx.android.ui.theme.Symbols

/**
 * Over the composer, in a room translated automatically: "Translate into English" turns the draft
 * into the language the room's messages arrive in, then offers to go back to what was written.
 */
@Composable
internal fun DraftTranslateChip(
    target: String,
    state: DraftTranslation,
    onTranslate: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = Locale.forLanguageTag(target).displayLanguage
    val (label, action) = when (state) {
        DraftTranslation.Idle -> stringResource(R.string.composer_translate_into, language) to onTranslate
        is DraftTranslation.Working -> stringResource(R.string.assist_translating) to {}
        is DraftTranslation.Done -> stringResource(R.string.composer_translate_undo) to onUndo
        is DraftTranslation.Failed -> stringResource(state.message) to onTranslate
    }
    // An action, so a small tonal button (oikos keeps chips for filters).
    val iconModifier = Modifier.size(ButtonDefaults.SmallIconSize)
    PressTonalButton(
        onClick = action,
        colors = if (state is DraftTranslation.Failed) {
            ButtonDefaults.filledTonalButtonColors(contentColor = MaterialTheme.colorScheme.error)
        } else {
            ButtonDefaults.filledTonalButtonColors()
        },
        contentPadding = ButtonDefaults.SmallContentPadding,
        modifier = modifier.heightIn(min = ButtonDefaults.MinHeight)
    ) {
        when (state) {
            is DraftTranslation.Working -> LoadingIndicator(iconModifier)
            is DraftTranslation.Done -> Icon(Symbols.Undo, contentDescription = null, modifier = iconModifier)
            else -> Icon(Symbols.Translate, contentDescription = null, modifier = iconModifier)
        }
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(label, maxLines = 1)
    }
}
