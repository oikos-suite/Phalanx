package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/**
 * The bar over every screen reached from the drawer or the settings: back, the title large and
 * heavy, and the screen's own actions. The title folds into the bar as the content scrolls (give it
 * an exit-until-collapsed behaviour), and the bar stays clear until then so the screen's glow shows
 * through; it takes a ground once the content runs under it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit = {}
) {
    LargeFlexibleTopAppBar(
        title = {
            Text(title, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        navigationIcon = { BackButton(onBack) },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    )
}

/**
 * What a [ScreenTopBar] screen's Scaffold sits on: the surface with the glow of [tint] at the top,
 * and the bar's scroll connection. The Scaffold's container must be [ScreenContainer].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Modifier.screenGround(
    scrollBehavior: TopAppBarScrollBehavior,
    tint: Color = MaterialTheme.colorScheme.primary
): Modifier = screenGlow(tint).nestedScroll(scrollBehavior.nestedScrollConnection)

/** The container of a Scaffold over [screenGround]: clear, so the ground shows. */
internal val ScreenContainer = Color.Transparent
