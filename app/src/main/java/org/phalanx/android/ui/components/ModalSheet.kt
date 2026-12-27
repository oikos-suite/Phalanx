package org.phalanx.android.ui.components

import android.view.WindowManager
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import org.phalanx.android.ui.theme.sheet

/**
 * A [ModalBottomSheet] that lets go of the screen as soon as it starts to hide. The sheet is its
 * own window, which otherwise keeps every touch until its exit animation ends, so a quick tap after
 * back or a scrim tap would land on the closing sheet instead of what is under it.
 *
 * Drawn as oikos sheets are: surface-container-low with 36 dp top corners, never glass (the scrim
 * already separates it). It opens to its whole height at once, so its last row is never cut in half.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModalSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberFullSheetState(),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.sheet
    ) {
        ReleaseTouchesWhileHiding(sheetState)
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReleaseTouchesWhileHiding(state: SheetState) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    // Hidden is also where the sheet starts, before its entry animation: only after it showed.
    var shown by remember { mutableStateOf(false) }
    if (state.currentValue != SheetValue.Hidden) shown = true
    val hiding = shown && state.targetValue == SheetValue.Hidden
    LaunchedEffect(window, hiding) {
        if (hiding) {
            window.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        }
    }
}

/** oikos radius-xl, on the top corners only. */
private val SheetShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)

/** The state of a sheet that opens straight to its full height, never half way. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun rememberFullSheetState(confirmValueChange: (SheetValue) -> Boolean = { true }): SheetState =
    rememberBottomSheetState(
        SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        confirmValueChange = confirmValueChange
    )
