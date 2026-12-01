package org.phalanx.android.ui.screens.room

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import org.phalanx.android.R
import org.phalanx.android.data.model.OutgoingMedia
import org.phalanx.android.ui.screens.imageedit.ImageEditor

/** The editor for attached picture [id]; closes by itself when that attachment is gone. */
@Composable
internal fun AttachmentEditor(id: String, composer: ComposerState, viewModel: RoomViewModel, onClose: () -> Unit) {
    val image = composer.attachments.firstOrNull { it.id == id }?.media as? OutgoingMedia.Image
    if (image == null) {
        LaunchedEffect(id) { onClose() }
        return
    }
    ImageEditor(
        file = image.file,
        onDone = {
            viewModel.composer.editAttachment(id, it)
            onClose()
        },
        onFailed = {
            onClose()
            viewModel.notify(R.string.editor_failed)
        },
        onDismiss = onClose
    )
}
