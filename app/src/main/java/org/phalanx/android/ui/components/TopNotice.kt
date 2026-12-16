package org.phalanx.android.ui.components

import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.Symbols

enum class NoticeKind { Info, Done, Scheduled, Error }

/** A short message dropped in from the top of the screen. [atMillis] adds a date and time line. */
@Immutable
data class Notice(@StringRes val text: Int, val kind: NoticeKind = NoticeKind.Info, val atMillis: Long? = null)

private const val VISIBLE_MILLIS = 4_000L
private const val DISMISS_DRAG_PX = -24f

/**
 * Shows [notice] under the status bar until it times out or is flicked up, with the theme's
 * expressive spatial spring. A new notice replaces the current one.
 */
@Composable
fun TopNoticeHost(notice: Notice?, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    // Kept while the exit animation runs, after the caller already cleared it.
    var shown by remember { mutableStateOf(notice) }
    if (notice != null) shown = notice
    LaunchedEffect(notice) {
        if (notice != null) {
            delay(VISIBLE_MILLIS)
            onDismiss()
        }
    }
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = notice != null,
        enter = slideInVertically(motion.defaultSpatialSpec()) { -it * 2 } + fadeIn(motion.defaultEffectsSpec()),
        exit = slideOutVertically(motion.fastSpatialSpec()) { -it * 2 } + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Box(Modifier.fillMaxWidth(), Alignment.TopCenter) {
            shown?.let { NoticeCard(it, onDismiss) }
        }
    }
}

@Composable
private fun NoticeCard(notice: Notice, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val date = notice.atMillis?.let {
        DateUtils.formatDateTime(
            context,
            it,
            DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_WEEKDAY
        )
    }
    NoticeSurface(stringResource(notice.text), notice.kind, onDismiss, date)
}

/**
 * One notice card: an icon in a cookie of the kind's accent, the sentence, and at most one text
 * action. Solid (a notice inside a page is not glass), error-container for failures, the oikos
 * notice radius; flicked up, it goes. Every notice spans the screen's width, so one never sits
 * half over the bar's buttons.
 */
@Composable
internal fun NoticeSurface(
    text: String,
    kind: NoticeKind,
    onDismiss: () -> Unit,
    dateLine: String? = null,
    action: Pair<String, () -> Unit>? = null
) {
    val colors = MaterialTheme.colorScheme
    val (container, content, accent) = when (kind) {
        NoticeKind.Error -> Triple(colors.errorContainer, colors.onErrorContainer, colors.error)
        NoticeKind.Scheduled -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, colors.tertiary)
        NoticeKind.Done -> Triple(colors.primaryContainer, colors.onPrimaryContainer, colors.primary)
        NoticeKind.Info -> Triple(colors.inverseSurface, colors.inverseOnSurface, colors.inversePrimary)
    }
    Surface(
        shape = NoticeShape,
        color = container,
        contentColor = content,
        shadowElevation = Elevation.Floating,
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> if (delta < DISMISS_DRAG_PX) onDismiss() }
            )
    ) {
        // A text action is 48 dp tall where the cookie is 40: less padding keeps every notice one height.
        Row(
            modifier = Modifier.padding(
                start = 8.dp,
                end = if (action == null) 20.dp else 8.dp,
                top = if (action == null) 8.dp else 4.dp,
                bottom = if (action == null) 8.dp else 4.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = MaterialShapes.Cookie9Sided.toShape(), color = accent, contentColor = container) {
                Icon(iconOf(kind), contentDescription = null, modifier = Modifier.padding(8.dp).size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                dateLine?.let { Text(text = it, style = MaterialTheme.typography.titleMedium) }
                Text(
                    text = text,
                    style = if (dateLine == null) {
                        MaterialTheme.typography.titleSmall
                    } else {
                        MaterialTheme.typography.bodyMedium
                    },
                    color = if (dateLine == null) Color.Unspecified else content.copy(alpha = 0.85f)
                )
            }
            action?.let { (label, onAction) ->
                PressTextButton(
                    onClick = onAction,
                    colors = ButtonDefaults.textButtonColors(contentColor = accent)
                ) { Text(label) }
            }
        }
    }
}

/** oikos radius-md, the notices' corner. */
private val NoticeShape = RoundedCornerShape(18.dp)

@Composable
private fun iconOf(kind: NoticeKind): ImageVector = when (kind) {
    NoticeKind.Info -> Symbols.Info
    NoticeKind.Done -> Symbols.CheckCircle
    NoticeKind.Scheduled -> Symbols.Schedule
    NoticeKind.Error -> Symbols.ErrorOutline
}
