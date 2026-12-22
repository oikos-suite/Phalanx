package org.phalanx.android.ui.screens.settings

import android.net.Uri
import org.phalanx.android.core.ai.KnownModel

/** What a feature's models can be asked for, from their view model. */
internal class ModelActions(
    val onDownload: (KnownModel) -> Unit,
    val onImport: (Uri) -> Unit,
    val onCancel: () -> Unit,
    val onRemove: () -> Unit
)
