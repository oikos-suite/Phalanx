package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.components.barGround

/**
 * One line over the chats: what the list shows, large, and at its end what changes it. It leaves
 * with the scroll and comes back as soon as the finger goes up, so the chats get the whole screen.
 * Under it, [status]: a word on the connection whenever the list may be behind, and on ghost mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomListTopBar(
    @StringRes title: Int,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit,
    status: @Composable () -> Unit = {
        ConnectionLine()
        GhostLine()
    }
) {
    val under by remember(scrollBehavior) { derivedStateOf { scrollBehavior.state.overlappedFraction > 0f } }
    Column(Modifier.barGround(under)) {
        TopAppBar(
            title = {
                val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                AnimatedContent(title, transitionSpec = { fadeIn(fade) togetherWith fadeOut(fade) }) { shown ->
                    Text(
                        text = stringResource(shown),
                        style = MaterialTheme.typography.headlineLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        // With the bar's own inset, on the 24 dp line of the sheets and their titles.
                        modifier = Modifier.padding(start = 8.dp).semantics { heading() }
                    )
                }
            },
            actions = actions,
            expandedHeight = BarHeight,
            // The column behind draws the ground, glass or solid.
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            ),
            scrollBehavior = scrollBehavior
        )
        Column(Modifier.padding(horizontal = 24.dp)) { status() }
    }
}

private val BarHeight = 72.dp
