package org.phalanx.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.theme.page

/**
 * The bar over every screen reached from the home screen or the settings: back, the title large,
 * and the screen's own actions. The title folds into the bar as the content scrolls (give it an
 * exit-until-collapsed behaviour); once the content runs under the bar, [barGround] covers it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val under by remember(scrollBehavior) { derivedStateOf { scrollBehavior.state.overlappedFraction > 0f } }
    TwoRowsTopAppBar(
        title = { expanded ->
            Text(
                text = title,
                style = with(MaterialTheme.typography) { if (expanded) headlineLarge else titleLarge },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Large, it starts on the 24 dp line, with the bar's own inset, like the home screen's,
                // and keeps clear of what comes under it.
                modifier = if (expanded) Modifier.padding(start = 8.dp, bottom = 12.dp) else Modifier
            )
        },
        collapsedHeight = TopAppBarDefaults.LargeAppBarCollapsedHeight,
        expandedHeight = TopAppBarDefaults.LargeFlexibleAppBarWithoutSubtitleExpandedHeight,
        navigationIcon = { BackButton(onBack) },
        actions = actions,
        scrollBehavior = scrollBehavior,
        // The modifier draws the ground, glass or solid.
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        ),
        modifier = Modifier.barGround(under)
    )
}

/**
 * The ground of a top bar once content runs [under] it: the page's own colour, frosted over the
 * [LocalPageGlass] when glass is on, so the bar never reads as one more band on the screen. Clear at
 * rest, fading on the motion scheme's effects spec; its alpha is read while drawing, so the fade
 * recomposes nothing.
 */
@Composable
internal fun Modifier.barGround(under: Boolean): Modifier {
    val page = MaterialTheme.colorScheme.page
    val glass = LocalPageGlass.current
    val shown by animateFloatAsState(if (under) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec())
    return if (glass != null) {
        glass(glass, page) { shown }
    } else {
        drawBehind { drawRect(page.copy(alpha = shown)) }
    }
}
