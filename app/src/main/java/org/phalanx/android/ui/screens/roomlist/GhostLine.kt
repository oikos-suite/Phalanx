package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.theme.Symbols

/** Under the title while ghost mode is on, so it is never forgotten; a tap turns it off. */
@Composable
internal fun GhostLine(viewModel: GhostModeViewModel = hiltViewModel()) {
    val on by viewModel.on.collectAsStateWithLifecycle()
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = on,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
    ) {
        val color = MaterialTheme.colorScheme.tertiary
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.ghost_mode_turn_off)
            ) { viewModel.set(false) }
        ) {
            Icon(Symbols.Incognito, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(
                text = stringResource(R.string.ghost_mode_on),
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}
