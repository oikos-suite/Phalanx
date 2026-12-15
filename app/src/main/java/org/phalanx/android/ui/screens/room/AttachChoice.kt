package org.phalanx.android.ui.screens.room

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.rememberBackPreview
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.sheetBackPreview
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.Symbols

/** One way to add something to a message: its icon, its word, its tone and what it opens. */
internal class AttachChoice(val icon: ImageVector, @StringRes val label: Int, val tone: Color, val onClick: () -> Unit)

/**
 * The composer's "+", opened in place: the composer grows a tray of choices, three to a row, each
 * on a tone of its own, popping in one after another. Each choice hands over to the system picker,
 * the camera or the scheduler; the "+" (turned into a cross) or back closes it.
 */
@Composable
internal fun AttachTray(visible: Boolean, choices: List<AttachChoice>, onDismiss: () -> Unit) {
    val back = rememberBackPreview(visible, onDismiss)
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .sheetBackPreview(back)
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
        ) {
            choices.chunked(PER_ROW).forEachIndexed { row, three ->
                Row(Modifier.fillMaxWidth()) {
                    three.forEachIndexed { column, choice ->
                        Choice(choice, row * PER_ROW + column, Modifier.weight(1f))
                    }
                    repeat(PER_ROW - three.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun Choice(choice: AttachChoice, order: Int, modifier: Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.riseIn(stagger(order, first = CHOICE_DELAY), rise = 20.dp, from = POP_FROM)
    ) {
        Surface(
            onClick = choice.onClick,
            shape = TileShape,
            color = choice.tone,
            contentColor = AvatarInk,
            modifier = Modifier.size(TileSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(choice.icon, contentDescription = null, modifier = Modifier.size(26.dp))
            }
        }
        Text(
            stringResource(choice.label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private const val PER_ROW = 3
private const val CHOICE_DELAY = 60L
private const val POP_FROM = 0.5f
private val TileSize = 62.dp
private val TileShape = RoundedCornerShape(24.dp)

// The tray's tones, one per choice, in its order.
private val PhotoTone = Color(0xFFF2A679)
private val VideoTone = Color(0xFFE8A0B4)
private val GalleryTone = Color(0xFF9FD3C7)
private val StickerTone = Color(0xFFE6C77A)
private val FileTone = Color(0xFF8EC5E8)
private val LaterTone = Color(0xFFB39DDB)

/** The tray's choices in the mockup's order, each with its tone; no sticker without a [sticker]. */
@Composable
internal fun attachChoices(
    photo: () -> Unit,
    video: () -> Unit,
    gallery: () -> Unit,
    sticker: (() -> Unit)?,
    file: () -> Unit,
    later: () -> Unit
): List<AttachChoice> = listOfNotNull(
    AttachChoice(Symbols.PhotoCamera, R.string.composer_attach_camera, PhotoTone, photo),
    AttachChoice(Symbols.Videocam, R.string.composer_attach_video, VideoTone, video),
    AttachChoice(Symbols.PhotoLibrary, R.string.composer_attach_gallery, GalleryTone, gallery),
    sticker?.let { AttachChoice(Symbols.Sticker, R.string.composer_attach_sticker, StickerTone, it) },
    AttachChoice(Symbols.InsertDriveFile, R.string.composer_attach_file, FileTone, file),
    AttachChoice(Symbols.Schedule, R.string.schedule_action, LaterTone, later)
)
