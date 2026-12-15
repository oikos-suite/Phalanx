package org.phalanx.android.ui.screens.settings

import android.icu.text.NumberFormat
import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.ui.components.InlineConfirm
import org.phalanx.android.ui.components.NoticeHostState
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.components.SegmentGap
import org.phalanx.android.ui.components.SegmentedRow
import org.phalanx.android.ui.components.SegmentedSection
import org.phalanx.android.ui.components.riseIn
import org.phalanx.android.ui.components.segmentedShape
import org.phalanx.android.ui.components.stagger
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.Symbols

/**
 * The storage page: the total and its bar, each part with its size and share, and clearing the
 * cache. Measured again each time the page opens, so it is never out of date.
 */
@Composable
internal fun StorageSettings(snackbar: NoticeHostState, viewModel: StorageViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    LaunchedEffect(notice) {
        val shown = notice ?: return@LaunchedEffect
        val text = when (shown) {
            is StorageNotice.Freed -> resources.getString(
                R.string.storage_cleared,
                Formatter.formatShortFileSize(context, shown.bytes)
            )
            StorageNotice.ClearFailed -> resources.getString(R.string.storage_clear_failed)
        }
        viewModel.noticeShown()
        snackbar.showReport(text)
    }
    val usage = state.usage
    StorageHero(usage)
    if (state.failed && !state.measuring) MeasureFailed(viewModel::measure)
    if (usage == null) return
    SegmentedSection(stringResource(R.string.storage_breakdown)) {
        Column(verticalArrangement = Arrangement.spacedBy(SegmentGap)) {
            usage.parts.forEachIndexed { index, (part, bytes) ->
                SegmentedRow(
                    headline = stringResource(part.label()),
                    supporting = stringResource(part.summary()),
                    shape = segmentedShape(index, usage.parts.size),
                    modifier = Modifier.riseIn(stagger(index, step = ROW_STAGGER)),
                    leading = { PartTile(part.tone(), part.icon) },
                    trailing = { PartSize(bytes, usage) }
                )
            }
        }
    }
    SegmentedSection(stringResource(R.string.storage_free_up)) {
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedContent(
            targetState = state.clearing,
            transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) },
            label = "clearing"
        ) { clearing ->
            if (clearing) {
                Clearing()
            } else {
                InlineConfirm(
                    icon = Symbols.CleaningServices,
                    label = stringResource(R.string.storage_clear),
                    question = stringResource(R.string.storage_clear_question),
                    body = stringResource(R.string.storage_clear_body),
                    confirmLabel = stringResource(R.string.storage_clear_confirm),
                    onConfirm = viewModel::clearCache
                )
            }
        }
    }
}

/** The part's pastel on a rounded square, its icon in the avatar ink, like the settings tiles. */
@Composable
private fun PartTile(tone: Color, icon: ImageVector) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(percent = TILE_ROUND)).background(tone),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = AvatarInk, modifier = Modifier.size(20.dp))
    }
}

/** The part's size, with its share of the total under it. */
@Composable
private fun PartSize(bytes: Long, usage: StorageUsage) {
    val share = bytes.toDouble() / usage.total.coerceAtLeast(1)
    Column(horizontalAlignment = Alignment.End) {
        Text(sizeText(bytes), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
            NumberFormat.getPercentInstance().format(share),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Clearing() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(segmentedShape(0, 1))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LoadingIndicator(Modifier.size(32.dp))
        Text(stringResource(R.string.storage_clearing), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun MeasureFailed(onRetry: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    SegmentedRow(
        headline = stringResource(R.string.storage_measure_failed),
        shape = segmentedShape(0, 1),
        headlineColor = MaterialTheme.colorScheme.error,
        leading = { Icon(Symbols.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        trailing = { PressTextButton(onClick = onRetry) { Text(stringResource(R.string.storage_retry)) } }
    )
}

private const val ROW_STAGGER = 40L
private const val TILE_ROUND = 40
