package org.phalanx.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card

/**
 * One strip of a segmented list (see [segmentedShape]). [interaction] is applied inside the clip,
 * so a click or toggle ripple stays within the strip's corners. On a sheet, whose ground is lighter
 * than the page's, its [container] is a step up too.
 */
@Composable
internal fun SegmentedRow(
    headline: String,
    shape: Shape,
    modifier: Modifier = Modifier,
    interaction: Modifier = Modifier,
    supporting: String? = null,
    headlineColor: Color = Color.Unspecified,
    supportingColor: Color = Color.Unspecified,
    container: Color = MaterialTheme.colorScheme.card,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) = SegmentedRow(
    AnnotatedString(headline), shape, modifier, interaction, supporting, headlineColor, supportingColor, container,
    leading, trailing
)

/** As above, with a [headline] that marks some of its words, such as the ones searched for. */
@Composable
internal fun SegmentedRow(
    headline: AnnotatedString,
    shape: Shape,
    modifier: Modifier = Modifier,
    interaction: Modifier = Modifier,
    supporting: String? = null,
    headlineColor: Color = Color.Unspecified,
    supportingColor: Color = Color.Unspecified,
    container: Color = MaterialTheme.colorScheme.card,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    ListItem(
        supportingContent = if (supporting != null) {
            { Text(supporting, color = supportingColor) }
        } else {
            null
        },
        leadingContent = leading,
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier
            .clip(shape)
            .background(container)
            .then(interaction)
    ) { Text(headline, color = headlineColor, fontWeight = FontWeight.Medium) }
}

/** A titled run of [SegmentedRow]s, separated by the segmented list's thin gap. */
@Composable
internal fun SegmentedSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    SectionLabel(title)
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap), content = content)
}

/**
 * The one heading over a group, on every screen: label-large in the accent, 16 dp in from the
 * group's edge, 16 above and 8 below (oikos). [color] is for a quiet heading, such as one over
 * chats that need nothing.
 */
@Composable
internal fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            .semantics { heading() }
    )
}

@Composable
internal fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(Symbols.ArrowBack, contentDescription = stringResource(R.string.back))
    }
}
