package org.phalanx.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState

/**
 * The bar over every screen reached from the drawer or the settings: back, the title large and
 * heavy, and the screen's own actions. The title folds into the bar as the content scrolls (give it
 * an exit-until-collapsed behaviour), and the bar stays clear until then. Once the content runs
 * under it, it turns to frosted glass over the page ([LocalPageGlass], from a [GlassScaffold]) with
 * a light hairline; with glass off it takes surface-container and an outline-variant hairline.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScreenTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val glass = LocalPageGlass.current
    val under by remember(scrollBehavior) { derivedStateOf { scrollBehavior.state.overlappedFraction > 0f } }
    Column(Modifier.barGround(glass, under)) {
        LargeFlexibleTopAppBar(
            title = {
                Text(title, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            navigationIcon = { BackButton(onBack) },
            actions = actions,
            scrollBehavior = scrollBehavior,
            // The column behind draws the ground, glass or solid.
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            )
        )
        BarEdge(glass != null, under)
    }
}

/**
 * The ground of a top bar once content runs [under] it: frosted glass over [glass] tinted with
 * surface-container-high, or surface-container when glass is off. Clear at rest, fading on the
 * motion scheme's effects spec; the glass's alpha is read while drawing, so the fade recomposes
 * nothing.
 */
@Composable
internal fun Modifier.barGround(glass: HazeState?, under: Boolean): Modifier {
    val colors = MaterialTheme.colorScheme
    val shown by animateFloatAsState(if (under) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec())
    return if (glass != null) {
        glass(glass, colors.surfaceContainerHigh) { shown }
    } else {
        val solid = colors.surfaceContainer
        drawBehind { drawRect(solid.copy(alpha = solid.alpha * shown)) }
    }
}

/** The bar's bottom edge while content is [under] it: glass's light hairline, or the solid one. */
@Composable
internal fun BarEdge(glassOn: Boolean, under: Boolean) {
    if (glassOn) {
        val alpha by animateFloatAsState(if (under) 1f else 0f, MaterialTheme.motionScheme.fastEffectsSpec())
        Box(Modifier.fillMaxWidth().height(1.dp).graphicsLayer { this.alpha = alpha }.background(glassEdgeColor()))
    } else {
        ScrollHairline(under)
    }
}

/**
 * What a [ScreenTopBar] screen's Scaffold sits on: the plain surface, and the bar's scroll
 * connection. Only the main screens (home, a conversation) carry a glow; the pages under them
 * stay plain. The Scaffold's container must be [ScreenContainer].
 */
@OptIn(ExperimentalMaterial3Api::class)
internal fun Modifier.screenGround(scrollBehavior: TopAppBarScrollBehavior): Modifier =
    nestedScroll(scrollBehavior.nestedScrollConnection)

/** The container of a Scaffold over [screenGround]: clear, so the ground shows. */
internal val ScreenContainer = Color.Transparent
