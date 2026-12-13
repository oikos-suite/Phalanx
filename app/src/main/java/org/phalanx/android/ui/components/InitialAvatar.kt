package org.phalanx.android.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import org.phalanx.android.ui.theme.AvatarInk
import org.phalanx.android.ui.theme.avatarTone
import org.phalanx.android.ui.theme.faceShape

/** [image] cut to [shape] when there is one; otherwise the name's initials on the name's own tone. */
@Composable
internal fun InitialAvatar(
    name: String,
    size: Dp,
    /** A person's cookie by default; a group passes [faceShape] with its own kind. */
    shape: Shape = faceShape(isDirect = true),
    container: Color = avatarTone(name),
    content: Color = AvatarInk,
    modifier: Modifier = Modifier,
    image: ImageBitmap? = null,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge
) {
    Surface(shape = shape, color = container, contentColor = content, modifier = modifier.size(size)) {
        if (image != null) {
            // Decorative: the name is always next to the avatar or in its button's description.
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(text = initialsOf(name), style = textStyle, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/**
 * The first letter or digit of the first and last words ("Weekend à Lyon" gives "WL"), skipping
 * the `@`, `#` and `!` sigils Matrix IDs start with; a single word gives one letter.
 */
internal fun initialsOf(name: String): String {
    val words = name.split(' ').mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() } }
    val first = words.firstOrNull() ?: return "#"
    val last = words.drop(1).lastOrNull()
    return listOfNotNull(first, last).joinToString("") { it.uppercaseChar().toString() }
}

/** Image bytes from the server, or null when there are none or they are not an image. */
internal fun decodeAvatar(bytes: ByteArray?): ImageBitmap? =
    bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()
