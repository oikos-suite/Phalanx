package org.phalanx.android.ui.screens.account

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.repository.AccountProfile
import org.phalanx.android.ui.components.IconTile
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control

/**
 * The profile's group, rows like every other group on the page: how a chat shows you to others,
 * unfolding a preview under its row (open while the name is edited, following it as it is typed),
 * and removing the photo when there is one.
 */
@Composable
internal fun ProfileSection(
    profile: AccountProfile,
    avatar: ImageBitmap?,
    state: AccountUiState,
    onRemovePhoto: () -> Unit
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val shown = open || state.nameDraft != null
    val motion = MaterialTheme.motionScheme
    val hasPhoto = profile.avatarUrl != null
    val count = 1 + (if (shown) 1 else 0) + (if (hasPhoto) 1 else 0)
    val turn by animateFloatAsState(if (shown) HALF_TURN else 0f, motion.defaultSpatialSpec())
    val toggleLabel = stringResource(if (shown) R.string.account_preview_hide else R.string.account_preview_show)
    SegmentedSection(stringResource(R.string.account_section_profile)) {
        SegmentedRow(
            headline = stringResource(R.string.account_how_others_see),
            supporting = stringResource(R.string.account_how_others_see_summary),
            shape = segmentedShape(0, count),
            leading = { IconTile(Symbols.Visibility) },
            trailing = {
                Icon(
                    Symbols.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer { rotationZ = turn }
                )
            },
            interaction = Modifier.clickable(onClickLabel = toggleLabel) { open = !open }
        )
        AnimatedVisibility(
            visible = shown,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        ) {
            Preview(
                name = state.nameDraft?.takeIf { it.isNotBlank() } ?: profile.label,
                avatar = avatar,
                shape = segmentedShape(1, count)
            )
        }
        if (hasPhoto) {
            SegmentedRow(
                headline = stringResource(R.string.account_photo_remove),
                shape = segmentedShape(count - 1, count),
                leading = { IconTile(Symbols.NoPhotography) },
                interaction = Modifier.clickable(enabled = !state.avatarBusy, onClick = onRemovePhoto)
            )
        }
    }
}

/** The name and photo as a chat shows them: a face, the name in the accent, one bubble. */
@Composable
private fun Preview(name: String, avatar: ImageBitmap?, shape: Shape) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = shape, color = colors.card, modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            InitialAvatar(name = name, size = 32.dp, image = avatar, textStyle = MaterialTheme.typography.labelLarge)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
                Surface(
                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                    color = colors.control
                ) {
                    Text(
                        stringResource(R.string.account_preview_bubble),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

private const val HALF_TURN = 180f
