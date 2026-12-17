package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.phalanx.android.data.model.TextSize
import org.phalanx.android.ui.components.SectionLabel

/** A section's name over its settings, in the primary colour. */
@Composable
internal fun SettingsLabel(@StringRes text: Int) {
    SectionLabel(stringResource(text))
}

/** The message text size on a slider of three stops, each named under its place on the track. */
@Composable
internal fun TextSizeSlider(size: TextSize, onChange: (TextSize) -> Unit, label: @Composable (TextSize) -> String) {
    val sizes = TextSize.entries
    val current = label(size)
    // The stops between the two ends.
    val track = remember { SliderState(0f, sizes.size - 2, 0f..sizes.lastIndex.toFloat()) }
    track.value = sizes.indexOf(size).toFloat()
    Column(Modifier.padding(horizontal = 8.dp)) {
        Slider(
            state = track,
            onValueChange = { onChange(sizes[it.roundToInt().coerceIn(sizes.indices)]) },
            modifier = Modifier.semantics { stateDescription = current }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            sizes.forEach {
                Text(
                    label(it),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
