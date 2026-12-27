package org.phalanx.android.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.PressButton
import org.phalanx.android.ui.components.PressTextButton
import org.phalanx.android.ui.theme.CardShape
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.card
import org.phalanx.android.ui.theme.control

/**
 * Whether this session is verified: a plain card with its shield when it is; on the error
 * container when it isn't, saying why it matters and offering both ways to fix it. Until the SDK
 * has answered it is neither, so it stays neutral rather than raise a false alarm.
 */
@Composable
internal fun SessionCard(verified: Boolean?, onVerify: () -> Unit, onEnterKey: () -> Unit) {
    val look = lookOf(verified)
    Surface(shape = CardShape, color = look.ground, contentColor = look.ink, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = look.mark,
                    contentColor = look.onMark,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(look.icon, contentDescription = null, modifier = Modifier.size(26.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(look.title), style = MaterialTheme.typography.titleMedium)
                    look.summary?.let {
                        Text(
                            stringResource(it),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalContentColor.current.copy(alpha = SOFT)
                        )
                    }
                }
            }
            if (verified == false) FixIt(onVerify, onEnterKey)
        }
    }
}

/** Stacked: side by side, the second label wraps over several lines on a phone. */
@Composable
private fun FixIt(onVerify: () -> Unit, onEnterKey: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PressButton(
            onClick = onVerify,
            colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Symbols.PhonelinkLock, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.security_verify_device), modifier = Modifier.padding(start = 8.dp))
        }
        PressTextButton(
            onClick = onEnterKey,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.onErrorContainer),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text(stringResource(R.string.security_use_key)) }
    }
}

private class Look(
    val ground: Color,
    val ink: Color,
    val mark: Color,
    val onMark: Color,
    val icon: ImageVector,
    @StringRes val title: Int,
    @StringRes val summary: Int? = null
)

@Composable
private fun lookOf(verified: Boolean?): Look {
    val colors = MaterialTheme.colorScheme
    return when (verified) {
        null -> Look(
            colors.card, colors.onSurface, colors.control, colors.onSurfaceVariant,
            Symbols.Shield, R.string.loading
        )
        true -> Look(
            colors.card, colors.onSurface, colors.primaryContainer, colors.onPrimaryContainer,
            Symbols.VerifiedUser, R.string.security_verified, R.string.security_verified_summary
        )
        false -> Look(
            colors.errorContainer, colors.onErrorContainer, colors.error, colors.onError,
            Symbols.GppMaybe, R.string.security_unverified, R.string.security_unverified_summary
        )
    }
}

private const val SOFT = 0.85f
