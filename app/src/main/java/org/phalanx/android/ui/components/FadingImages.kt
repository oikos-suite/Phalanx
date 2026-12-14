package org.phalanx.android.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import org.phalanx.android.core.media.Blurhash
import org.phalanx.android.ui.theme.LocalReducedMotion

/**
 * [data] as an image request that fades in once loaded instead of popping in. A picture already
 * in memory still shows at once, as Coil fades only what it had to fetch; reduced motion turns
 * the fade off.
 */
@Composable
internal fun rememberFadeIn(data: Any): ImageRequest {
    val context = LocalPlatformContext.current
    val fade = if (LocalReducedMotion.current) 0 else FADE_MILLIS
    return remember(data, fade) { ImageRequest.Builder(context).data(data).crossfade(fade).build() }
}

/**
 * The sender's BlurHash of a picture, painted a few pixels across and stretched smooth: its
 * colours, in its shape, while it loads. Null without a hash, or with one that doesn't read.
 */
@Composable
internal fun rememberBlurhash(hash: String?, width: Int?, height: Int?): Painter? = remember(hash, width, height) {
    hash?.let {
        val tall = if (width != null && height != null && width > 0) {
            (BLUR_SIDE * height / width).coerceIn(BLUR_SIDE / 2, BLUR_SIDE * 2)
        } else {
            BLUR_SIDE
        }
        Blurhash.decode(it, BLUR_SIDE, tall)?.let { pixels ->
            BitmapPainter(Bitmap.createBitmap(pixels, BLUR_SIDE, tall, Bitmap.Config.ARGB_8888).asImageBitmap())
        }
    }
}

/** The Material medium duration: long enough to read as a fade, short enough not to wait on. */
private const val FADE_MILLIS = 300

private const val BLUR_SIDE = 32
