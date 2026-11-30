package org.phalanx.android.ui.screens.details

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.NotifyMode
import org.phalanx.android.ui.components.ConnectedToggleGroup
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.choiceLabel
import org.phalanx.android.ui.components.explanation

/**
 * The room's three notification modes side by side, the chosen one spelled out beneath, so it
 * is plain whether a mention still gets through and whether the room counts in catch-up.
 */
@Composable
internal fun DetailsNotifySection(mode: NotifyMode, onSelect: (NotifyMode) -> Unit) {
    SegmentedSection(stringResource(R.string.notify_section)) {
        ConnectedToggleGroup(
            options = NotifyMode.entries,
            selected = mode,
            label = { stringResource(it.choiceLabel) },
            onSelect = onSelect
        )
        val fade = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        AnimatedContent(mode, transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) }) { shown ->
            Text(
                text = stringResource(shown.explanation),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}
