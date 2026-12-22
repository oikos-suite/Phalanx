package org.phalanx.android.ui.components

/** One way out of an [AskSheet]: what its button says and does; [busy] turns it into a wait. */
internal class SheetAnswer(
    val label: String,
    val enabled: Boolean = true,
    val busy: Boolean = false,
    val onClick: () -> Unit
)
