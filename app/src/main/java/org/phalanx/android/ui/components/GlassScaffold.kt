package org.phalanx.android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.chrisbanes.haze.HazeState

/** The glass of the page a top bar sits on, see [GlassScaffold]. Null when glass is off. */
val LocalPageGlass = staticCompositionLocalOf<HazeState?> { null }

/**
 * A [Scaffold] whose content is what its top bar's glass blurs: the content is the page's glass
 * source, and the bars read it from [LocalPageGlass]. With glass off it is a plain Scaffold. Its
 * [notices] drop in over the top of the screen.
 */
@Composable
internal fun GlassScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    /** Where the screen's notices drop in from the top. */
    notices: NoticeHostState? = null,
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = ScreenContainer,
    content: @Composable (PaddingValues) -> Unit
) {
    val glass = rememberPageGlass()
    CompositionLocalProvider(LocalPageGlass provides glass) {
        Box {
            Scaffold(
                modifier = modifier,
                topBar = topBar,
                bottomBar = bottomBar,
                floatingActionButton = floatingActionButton,
                floatingActionButtonPosition = floatingActionButtonPosition,
                containerColor = containerColor
            ) { padding ->
                Box(Modifier.fillMaxSize().glassSource(glass)) { content(padding) }
            }
            notices?.let { NoticeHost(it) }
        }
    }
}
