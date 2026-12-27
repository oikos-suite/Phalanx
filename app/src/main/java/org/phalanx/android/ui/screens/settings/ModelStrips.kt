package org.phalanx.android.ui.screens.settings

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.core.ai.KnownModel
import org.phalanx.android.core.ai.ModelTransfer
import org.phalanx.android.ui.components.FillBar
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control

/**
 * The models one feature accepts, a strip each, then the transfer under way or, for a phone
 * offline, importing a downloaded file.
 */
@Composable
internal fun modelStrips(
    models: List<KnownModel>,
    installed: String?,
    transfer: ModelTransfer,
    @StringRes rejected: Int,
    actions: ModelActions
): List<Strip> {
    // The files have no registered type, so the picker cannot filter on it.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) actions.onImport(uri)
    }
    val busy = transfer is ModelTransfer.Copying
    return models.map { modelStrip(it, installed == it.name, busy, actions) } +
        transferStrip(transfer, rejected, actions.onCancel) { picker.launch(arrayOf("*/*")) }
}

private fun modelStrip(model: KnownModel, installed: Boolean, busy: Boolean, actions: ModelActions): Strip = { shape ->
    ModelStrip(
        title = stringResource(model.role),
        bytes = model.maxBytes,
        installed = installed,
        busy = busy,
        shape = shape,
        onDownload = { actions.onDownload(model) },
        onRemove = actions.onRemove
    )
}

/**
 * One downloadable model, or language pair: what it is for, how big it is, and the one thing to do
 * with it. Its file name means nothing to most people, so it stays out.
 */
@Composable
internal fun ModelStrip(
    title: String,
    bytes: Long,
    installed: Boolean,
    busy: Boolean,
    shape: Shape,
    onDownload: () -> Unit,
    onRemove: () -> Unit
) {
    val size = Formatter.formatShortFileSize(LocalContext.current, bytes)
    SegmentedRow(
        headline = title,
        supporting = if (installed) stringResource(R.string.settings_ai_model_installed, size) else size,
        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = shape,
        leading = { StripMark(if (installed) Symbols.Check else null) },
        trailing = {
            IconButton(onClick = if (installed) onRemove else onDownload, enabled = !busy) {
                Icon(
                    if (installed) Symbols.Delete else Symbols.Download,
                    contentDescription = stringResource(
                        if (installed) R.string.settings_ai_model_remove else R.string.settings_ai_download
                    )
                )
            }
        }
    )
}

/** The transfer under way with its way out; otherwise importing a file, which says how the last one failed. */
internal fun transferStrip(
    transfer: ModelTransfer,
    @StringRes rejected: Int,
    onCancel: () -> Unit,
    onImport: () -> Unit
): Strip = { shape ->
    if (transfer is ModelTransfer.Copying) {
        TransferProgress(transfer.progress, shape, onCancel)
    } else {
        val problem = when (transfer) {
            ModelTransfer.Rejected -> rejected
            ModelTransfer.Failed -> R.string.settings_ai_model_failed
            else -> null
        }
        SegmentedRow(
            headline = stringResource(R.string.settings_ai_model_from_file),
            supporting = problem?.let { stringResource(it) },
            supportingColor = MaterialTheme.colorScheme.error,
            shape = shape,
            leading = { StripMark(Symbols.InsertDriveFile) },
            interaction = Modifier.clickable(role = Role.Button, onClick = onImport)
        )
    }
}

@Composable
private fun TransferProgress(progress: Float, shape: Shape, onCancel: () -> Unit) {
    val shown by animateFloatAsState(progress, MaterialTheme.motionScheme.slowEffectsSpec())
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.card)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
    ) {
        StripMark(Symbols.Download)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.settings_ai_model_checking),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            FillBar(shown, 6.dp, track = MaterialTheme.colorScheme.control)
        }
        IconButton(onClick = onCancel) {
            Icon(Symbols.Close, contentDescription = stringResource(R.string.settings_ai_model_cancel))
        }
    }
}
