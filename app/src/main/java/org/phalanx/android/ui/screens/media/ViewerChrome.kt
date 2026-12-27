package org.phalanx.android.ui.screens.media

import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.MatrixAvatar
import org.phalanx.android.ui.screens.room.ChatPickerSheet
import org.phalanx.android.ui.theme.Symbols

/**
 * Over the picture while it is tapped on: who sent it and when at the top, on a shade that fades
 * into it, and four round see-through buttons at the foot to share, save, find it in the chat or
 * read its details.
 */
@Composable
internal fun ViewerChrome(
    entry: TimelineEntry.Message,
    viewModel: MediaViewerViewModel,
    onClose: () -> Unit,
    onJumpTo: (() -> Unit)?
) {
    val context = LocalContext.current
    var info by rememberSaveable { mutableStateOf(false) }
    var forwarding by rememberSaveable { mutableStateOf(false) }
    if (info) {
        MediaInfoSheet(
            entry = entry,
            onDismiss = { info = false },
            onOpenWith = {
                info = false
                viewModel.openWith(entry)
            },
            onForward = entry.eventId?.let {
                {
                    info = false
                    forwarding = true
                }
            },
            onJumpTo = onJumpTo
        )
    }
    if (forwarding) {
        val rooms by viewModel.rooms.collectAsStateWithLifecycle()
        ChatPickerSheet(
            R.string.forward_title,
            rooms?.filter { it.id != viewModel.roomId },
            onPick = {
                forwarding = false
                viewModel.forward(entry, it.id)
            },
            onDismiss = { forwarding = false }
        )
    }
    val saveAs = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        if (uri != null) viewModel.saveTo(entry, uri)
    }
    Box(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = SHADE), Color.Transparent)))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + Horizontal))
                .padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Symbols.Close,
                    contentDescription = stringResource(R.string.media_viewer_close),
                    tint = Color.White
                )
            }
            MatrixAvatar(name = entry.senderName, media = entry.senderAvatar, size = 36.dp)
            Column {
                Text(
                    entry.senderName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = DateUtils.formatDateTime(
                        context,
                        entry.timestampMillis,
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = SOFT)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = FOOT_SHADE))))
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + Horizontal))
                .padding(top = 20.dp, bottom = 32.dp)
        ) {
            RoundButton(Symbols.Share, R.string.media_share) { viewModel.share(entry) }
            RoundButton(Symbols.Download, R.string.media_save) {
                if (viewModel.savesThroughPicker) {
                    entry.body.fileOf()?.let { saveAs.launch(it.filename) }
                } else {
                    viewModel.saveToGallery(entry)
                }
            }
            onJumpTo?.let { RoundButton(Symbols.Chat, R.string.media_jump_to_message, onClick = it) }
            RoundButton(Symbols.Info, R.string.media_info) { info = true }
        }
    }
}

/** 52dp, white on a see-through white disc, so it reads over any picture. */
@Composable
private fun RoundButton(icon: ImageVector, @StringRes label: Int, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = GLASS),
        contentColor = Color.White,
        modifier = Modifier.size(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = stringResource(label)) }
    }
}

private val Horizontal = WindowInsetsSides.Horizontal
private const val SHADE = 0.6f
private const val FOOT_SHADE = 0.7f
private const val SOFT = 0.85f
private const val GLASS = 0.12f
