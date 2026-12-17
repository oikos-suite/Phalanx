package org.phalanx.android.ui.navigation

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope.SharedContentState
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
internal fun Modifier.sharedFace(roomId: String): Modifier = sharedFace(rememberFace(roomId))

/** The shared state of [roomId]'s face, or null where no screen shares elements (previews, tests). */
@Composable
internal fun rememberFace(roomId: String): SharedContentState? =
    LocalSharedTransitionScope.current?.rememberSharedContentState(FACE_KEY + roomId)

/** As [sharedFace] by room ID, for a caller that also asks [faceTravelling] of the same [face]. */
@Composable
internal fun Modifier.sharedFace(face: SharedContentState?): Modifier {
    val shared = LocalSharedTransitionScope.current
    val animated = LocalNavAnimatedScope.current
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    return if (shared == null || animated == null || face == null) {
        this
    } else {
        with(shared) {
            this@sharedFace.sharedBounds(
                sharedContentState = face,
                animatedVisibilityScope = animated,
                boundsTransform = BoundsTransform { _, _ -> spec }
            )
        }
    }
}

/**
 * Whether [face] is flying to or from another screen right now. It is drawn above everything while
 * it flies, so what sits on it in place (a row's network badges) should step aside until it lands.
 */
@Composable
internal fun faceTravelling(face: SharedContentState?): Boolean =
    face != null && LocalSharedTransitionScope.current?.isTransitionActive == true && face.isMatchFound

private const val FACE_KEY = "face:"
