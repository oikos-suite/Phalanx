package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import java.util.Locale
import org.phalanx.android.R
import org.phalanx.android.ui.theme.ChipShape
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
    val iconModifier = Modifier.size(AssistChipDefaults.IconSize)
    AssistChip(
        onClick = action,
        label = { Text(label, maxLines = 1) },
        leadingIcon = {
            when (state) {
                is DraftTranslation.Working -> LoadingIndicator(iconModifier)
                is DraftTranslation.Done -> Icon(Symbols.Undo, contentDescription = null, modifier = iconModifier)
                else -> Icon(Symbols.Translate, contentDescription = null, modifier = iconModifier)
            }
        },
        shape = ChipShape,
        colors = if (state is DraftTranslation.Failed) {
            AssistChipDefaults.assistChipColors(labelColor = MaterialTheme.colorScheme.error)
        } else {
            AssistChipDefaults.assistChipColors()
        },
        modifier = modifier
    )
}
