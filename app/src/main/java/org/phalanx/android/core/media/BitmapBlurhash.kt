package org.phalanx.android.core.media

import android.graphics.Bitmap
import androidx.core.graphics.scale

/**
 * The picture's BlurHash, sent with it so the people receiving it see its colours while it
 * downloads. Worked out on a copy at most [SAMPLE_SIDE] pixels long: a blur needs no more.
 */
internal fun Bitmap.blurhash(): String {
    val ratio = SAMPLE_SIDE.toFloat() / maxOf(width, height)
    val small = if (ratio < 1f) {
        scale((width * ratio).toInt().coerceAtLeast(1), (height * ratio).toInt().coerceAtLeast(1))
    } else {
        this
    }
    val pixels = IntArray(small.width * small.height)
    small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
    return Blurhash.encode(pixels, small.width, small.height)
}

private const val SAMPLE_SIDE = 32
