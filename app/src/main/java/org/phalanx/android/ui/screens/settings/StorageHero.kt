package org.phalanx.android.ui.screens.settings

import android.text.format.Formatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.data.model.StorageUsage
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

/**
 * The total at the top of the storage page, on a card washed in the page's colour from the top
 * down, like a conversation's header: the number counts up to its size, the bar sweeps in under
 * it, and what clearing would free sits beneath. Null [usage] is the first measure, still running.
 */
@Composable
internal fun StorageHero(usage: StorageUsage?) {
    val colors = MaterialTheme.colorScheme
    val tone = toneOf(SettingsCategory.Storage)
    val wash = Brush.verticalGradient(listOf(lerp(colors.surfaceContainer, tone, WASH), colors.surfaceContainer))
    Column(
        modifier = Modifier.fillMaxWidth().clip(CardShape).background(wash).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(tone),
                contentAlignment = Alignment.Center
            ) {
                Icon(Symbols.Database, contentDescription = null, tint = AvatarInk)
            }
            Column(Modifier.weight(1f)) {
                if (usage == null) {
                    Text(stringResource(R.string.storage_measuring), style = MaterialTheme.typography.titleLarge)
                } else {
                    CountingTotal(usage.total)
                    Text(
                        stringResource(R.string.storage_used),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            if (usage == null) LoadingIndicator(Modifier.size(40.dp))
        }
        if (usage != null) StorageBar(usage)
        val motion = MaterialTheme.motionScheme
        AnimatedVisibility(
            visible = usage != null && usage.clearable > 0,
            enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.defaultEffectsSpec())
        ) {
            Text(
                stringResource(R.string.storage_clearable, sizeText(usage?.clearable ?: 0L)),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary
            )
        }
    }
}

/** The total in the largest type, counting from where it was to [bytes]. */
@Composable
private fun CountingTotal(bytes: Long) {
    val reduced = LocalReducedMotion.current
    val shown = remember { Animatable(if (reduced) bytes.toFloat() else 0f) }
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    LaunchedEffect(bytes) {
        if (reduced) shown.snapTo(bytes.toFloat()) else shown.animateTo(bytes.toFloat(), spec)
    }
    Text(
        sizeText(shown.value.toLong()),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold
    )
}

/** A size as the phone's own settings write it, in the user's language. */
@Composable
internal fun sizeText(bytes: Long): String = Formatter.formatShortFileSize(LocalContext.current, bytes)

private const val WASH = 0.35f
