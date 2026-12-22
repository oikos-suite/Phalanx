package org.phalanx.android.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.CheckSwitch
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.hapticToggleable
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols

/** One strip of a group, drawn in the corners its place in it gives. */
internal typealias Strip = @Composable (Shape) -> Unit

/**
 * One AI feature as a segmented group: what it does with its switch, then what it runs on, which
 * opens onto [strips], the models to choose from. The switch only comes once the feature can work.
 */
@Composable
internal fun FeatureGroup(
    icon: ImageVector,
    title: String,
    summary: String,
    models: FeatureModels,
    strips: List<Strip>,
    checked: Boolean? = null,
    onCheckedChange: (Boolean) -> Unit = {},
    openAtFirst: Boolean = false
) {
    var open by rememberSaveable { mutableStateOf(openAtFirst) }
    val switch = checked?.takeIf { models.ready }
    val motion = MaterialTheme.motionScheme
    Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
        SegmentedRow(
            headline = title,
            supporting = summary,
            shape = segmentedShape(0, 2),
            leading = { IconTile(icon) },
            interaction = if (switch == null) {
                Modifier
            } else {
                Modifier.hapticToggleable(switch, Role.Switch, onValueChange = onCheckedChange)
            },
            trailing = if (switch == null) null else ({ CheckSwitch(switch) })
        )
        ModelsRow(models, open, segmentedShape(1, if (open) 2 + strips.size else 2)) { open = !open }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(motion.defaultEffectsSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastEffectsSpec()) + fadeOut(motion.fastEffectsSpec())
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
                strips.forEachIndexed { index, strip -> strip(segmentedShape(index + 1, strips.size + 1)) }
            }
        }
    }
}

/** What the feature runs on, in the accent while it still has to be downloaded; opens the choice. */
@Composable
private fun ModelsRow(models: FeatureModels, open: Boolean, shape: Shape, onToggle: () -> Unit) {
    val turn by animateFloatAsState(if (open) HALF_TURN else 0f, MaterialTheme.motionScheme.defaultSpatialSpec())
    val state = stringResource(if (open) R.string.confirm_expanded else R.string.confirm_collapsed)
    val colors = MaterialTheme.colorScheme
    SegmentedRow(
        headline = stringResource(models.title),
        supporting = models.label,
        supportingColor = if (models.ready) colors.onSurfaceVariant else colors.primary,
        shape = shape,
        leading = { StripMark() },
        interaction = Modifier
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { stateDescription = state },
        trailing = { Icon(Symbols.KeyboardArrowDown, contentDescription = null, modifier = Modifier.rotate(turn)) }
    )
}

/** Holds the width of the group's icon tile, so every strip's words start on one line; [icon] sits in it. */
@Composable
internal fun StripMark(icon: ImageVector? = null) {
    if (icon == null) {
        Spacer(Modifier.size(MarkWidth))
    } else {
        Icon(icon, contentDescription = null, modifier = Modifier.padding(8.dp).size(24.dp))
    }
}

private val MarkWidth = 40.dp
private const val HALF_TURN = 180f
