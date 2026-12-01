package org.phalanx.android.ui.screens.devices

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.Device
import org.phalanx.android.ui.theme.AvatarShape
import org.phalanx.android.ui.theme.LocalReducedMotion
import org.phalanx.android.ui.theme.Symbols

/** The phone in hand, on the accent colour so it reads apart from the sessions that can be ended. */
@Composable
internal fun CurrentDevice(device: Device, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = AvatarShape, color = colors.primary, contentColor = colors.onPrimary) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Icon(Symbols.PhonelinkLock, contentDescription = null, modifier = Modifier.size(26.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = device.name?.takeIf { it.isNotBlank() } ?: device.id,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    deviceSummary(device),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimaryContainer.copy(alpha = SOFT)
                )
            }
            LiveDot()
        }
    }
}

/** Beats softly beside the phone in hand: this session is the live one. */
@Composable
private fun LiveDot() {
    val tertiary = MaterialTheme.colorScheme.tertiary
    val reduced = LocalReducedMotion.current
    val beat by rememberInfiniteTransition(label = "live").animateFloat(
        initialValue = 0f,
        targetValue = if (reduced) 0f else 1f,
        animationSpec = infiniteRepeatable(tween(LIVE_MILLIS)),
        label = "ring"
    )
    Canvas(Modifier.size(28.dp)) {
        val dot = 6.dp.toPx()
        drawCircle(tertiary.copy(alpha = RING_ALPHA * (1f - beat)), radius = dot + 8.dp.toPx() * beat)
        drawCircle(tertiary, radius = dot)
    }
}

/** A 40dp rounded square holding a device's icon. */
@Composable
internal fun IconTile(icon: ImageVector) {
    Surface(shape = AvatarShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null) }
    }
}

private const val SOFT = 0.85f
private const val RING_ALPHA = 0.6f
private const val LIVE_MILLIS = 2000
