package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.phalanx.android.data.model.TextSize

/** A section's name over its settings, in the primary colour. */
@Composable
internal fun SettingsLabel(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp).semantics { heading() }
    )
}

/** The message text size on a slider of three stops, each named under its place on the track. */
@Composable
internal fun TextSizeSlider(size: TextSize, onChange: (TextSize) -> Unit, label: @Composable (TextSize) -> String) {
    val sizes = TextSize.entries
    val current = label(size)
    Column(Modifier.padding(horizontal = 8.dp)) {
        Slider(
            value = sizes.indexOf(size).toFloat(),
            onValueChange = { onChange(sizes[it.roundToInt().coerceIn(sizes.indices)]) },
            valueRange = 0f..sizes.lastIndex.toFloat(),
            // The stops between the two ends.
            steps = sizes.size - 2,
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
