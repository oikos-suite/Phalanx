package org.phalanx.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/** One notice on screen: its sentence, its kind and the action it offers, if any. */
internal class ShownNotice(val text: String, val kind: NoticeKind, val action: String?) {
    val answer = CompletableDeferred<Boolean>()
}

/**
 * The notices a screen reports with (oikos: notices, never snackbars): what just happened, a
 * failure in error-container, or something done that can be taken back. A newer notice replaces
 * the current one, which then counts as not acted on.
 */
@Stable
internal class NoticeHostState {
    var current by mutableStateOf<ShownNotice?>(null)
        private set

    /** Shows [message] for a few seconds; [failure] draws it in the error colours. */
    suspend fun showReport(message: String, failure: Boolean = false) {
        show(ShownNotice(message, if (failure) NoticeKind.Error else NoticeKind.Info, null))
    }

    /** Says what just happened and offers [undo]; [onUndo] runs only if it was tapped in time. */
    suspend fun showUndo(message: String, undo: String, onUndo: () -> Unit) {
        if (show(ShownNotice(message, NoticeKind.Done, undo))) onUndo()
    }

    private suspend fun show(notice: ShownNotice): Boolean {
        current?.answer?.complete(false)
        current = notice
        val acted = withTimeoutOrNull(VISIBLE_MILLIS) { notice.answer.await() } ?: false
        if (current === notice) current = null
        return acted
    }

    fun answer(acted: Boolean) {
        current?.answer?.complete(acted)
        current = null
    }
}

private const val VISIBLE_MILLIS = 4_000L

/** Drops [state]'s notice in under the status bar, with the theme's expressive spatial spring. */
@Composable
internal fun NoticeHost(state: NoticeHostState, modifier: Modifier = Modifier) {
    val notice = state.current
    // Kept while the exit animation runs, after the state already cleared it.
    var shown by remember { mutableStateOf(notice) }
    if (notice != null) shown = notice
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = notice != null,
        enter = slideInVertically(motion.defaultSpatialSpec()) { -it * 2 } + fadeIn(motion.defaultEffectsSpec()),
        exit = slideOutVertically(motion.fastSpatialSpec()) { -it * 2 } + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth(), Alignment.TopCenter) {
            shown?.let { current ->
                NoticeSurface(
                    text = current.text,
                    kind = current.kind,
                    onDismiss = { state.answer(false) },
                    action = current.action?.let { it to { state.answer(true) } }
                )
            }
        }
    }
}
