package org.phalanx.android.ui.screens.room

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import java.util.Collections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MediaRequest
import org.phalanx.android.ui.theme.avatarTone

// Colours already read from avatars, so reopening a chat tints at once instead of fading in again.
private val tintCache: MutableMap<MediaRef, Int> = Collections.synchronizedMap(
    object : LinkedHashMap<MediaRef, Int>(TINT_CACHE_SIZE, LOAD_FACTOR, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<MediaRef, Int>?) = size > TINT_CACHE_SIZE
    }
)

/**
 * The room's own colour, read from its avatar as Wanda reads a cover: a tiny thumbnail through the
 * app's image loader (the same fetcher and cache as the avatar itself), then [dominantColor] off
 * the main thread. The tone of the room's face ([avatarTone] of its [name]) while that runs, and for
 * rooms without an avatar, so the chat wears the colour its face shows in the list.
 */
@Composable
internal fun rememberRoomTint(avatar: MediaRef?, name: String): Color {
    val context = LocalContext.current
    var read by remember(avatar) { mutableStateOf(avatar?.let { tintCache[it] }) }
    LaunchedEffect(avatar) {
        if (avatar == null || read != null) return@LaunchedEffect
        val request = ImageRequest.Builder(context)
            .data(MediaRequest(avatar, SAMPLE_PX))
            .size(SAMPLE_PX)
            .allowHardware(false)
            .build()
        val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult ?: return@LaunchedEffect
        val found = withContext(Dispatchers.Default) {
            val bitmap = result.image.toBitmap()
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            dominantColor(pixels)
        } ?: return@LaunchedEffect
        tintCache[avatar] = found
        read = found
    }
    val target = read?.let { Color(it) } ?: avatarTone(name)
    val tint by animateColorAsState(target, MaterialTheme.motionScheme.slowEffectsSpec())
    return tint
}

/**
 * A soft wash of [tint] spilling down from the top corner, behind everything else, so a chat
 * carries its avatar's colour the way a playlist carries its cover's. Drawn once per frame the
 * screen is drawn anyway; nothing animates on its own.
 */
internal fun Modifier.roomTint(tint: Color): Modifier = drawBehind {
    drawRect(
        Brush.radialGradient(
            colors = listOf(tint.copy(alpha = WASH_ALPHA), Color.Transparent),
            center = Offset(size.width * WASH_CENTRE_X, 0f),
            radius = size.width * WASH_REACH
        )
    )
}

/**
 * The colour that best stands for a picture, as an ARGB int, or null when it has none (greys,
 * near-black, near-white). Pixels are grouped by hue, each weighted by how vivid it is, and the
 * heaviest group's average wins: a red logo on white reads red, not pink.
 */
internal fun dominantColor(pixels: IntArray): Int? {
    val weight = FloatArray(HUE_BUCKETS)
    val red = FloatArray(HUE_BUCKETS)
    val green = FloatArray(HUE_BUCKETS)
    val blue = FloatArray(HUE_BUCKETS)
    for (pixel in pixels) {
        val vivid = vividness(pixel) ?: continue
        val bucket = (vivid.hue / FULL_HUE * HUE_BUCKETS).toInt().coerceIn(0, HUE_BUCKETS - 1)
        weight[bucket] += vivid.weight
        red[bucket] += vivid.r * vivid.weight
        green[bucket] += vivid.g * vivid.weight
        blue[bucket] += vivid.b * vivid.weight
    }
    val best = weight.indices.maxBy { weight[it] }
    val total = weight[best]
    return if (total == 0f) {
        null
    } else {
        OPAQUE or
            ((red[best] / total * MAX_CHANNEL).toInt() shl RED_SHIFT) or
            ((green[best] / total * MAX_CHANNEL).toInt() shl GREEN_SHIFT) or
            (blue[best] / total * MAX_CHANNEL).toInt()
    }
}

/** A pixel's channels (0 to 1), hue, and how much it counts; null when it is clear, grey or dark. */
private class Vivid(val r: Float, val g: Float, val b: Float, val hue: Float, val weight: Float)

private fun vividness(pixel: Int): Vivid? {
    val r = (pixel shr RED_SHIFT and BYTE) / MAX_CHANNEL
    val g = (pixel shr GREEN_SHIFT and BYTE) / MAX_CHANNEL
    val b = (pixel and BYTE) / MAX_CHANNEL
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val saturation = if (max == 0f) 0f else (max - min) / max
    val counts = pixel ushr ALPHA_SHIFT >= OPAQUE_ENOUGH && saturation >= MIN_SATURATION && max >= MIN_VALUE
    return if (counts) Vivid(r, g, b, hueOf(r, g, b, max, min), saturation * max) else null
}

private fun hueOf(r: Float, g: Float, b: Float, max: Float, min: Float): Float {
    val chroma = max - min
    val sixth = FULL_HUE / SIXTHS
    val hue = when (max) {
        r -> sixth * (((g - b) / chroma) % SIXTHS)
        g -> sixth * ((b - r) / chroma + 2f)
        else -> sixth * ((r - g) / chroma + 4f)
    }
    return if (hue < 0f) hue + FULL_HUE else hue
}

private const val SAMPLE_PX = 32
private const val TINT_CACHE_SIZE = 32
private const val LOAD_FACTOR = 0.75f
private const val WASH_ALPHA = 0.22f
private const val WASH_CENTRE_X = 0.3f
private const val WASH_REACH = 1.1f
private const val HUE_BUCKETS = 12
private const val FULL_HUE = 360f
private const val SIXTHS = 6f
private const val MIN_SATURATION = 0.25f
private const val MIN_VALUE = 0.2f
private const val MAX_CHANNEL = 255f
private const val BYTE = 0xFF
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val OPAQUE_ENOUGH = 0x80
private const val OPAQUE = -0x1000000
