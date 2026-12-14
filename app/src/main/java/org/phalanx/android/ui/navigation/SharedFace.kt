package org.phalanx.android.ui.navigation

import androidx.compose.animation.BoundsTransform
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect

/**
 * Marks a chat's face so it travels from screen to screen instead of appearing again: from its row
 * in the list into the conversation's bar, and from the bar into the details' large header. The
 * face is scaled (the default resize mode), not relaid, so its initial grows with it. On the
 * theme's spatial spec, so reduced motion makes it a cut.
 */
@Composable
internal fun Modifier.sharedFace(roomId: String): Modifier {
    val shared = LocalSharedTransitionScope.current
    val animated = LocalNavAnimatedScope.current
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    return if (shared == null || animated == null) {
        this
    } else {
        with(shared) {
            this@sharedFace.sharedBounds(
                sharedContentState = rememberSharedContentState(FACE_KEY + roomId),
                animatedVisibilityScope = animated,
                boundsTransform = BoundsTransform { _, _ -> spec }
            )
        }
    }
}

private const val FACE_KEY = "face:"
