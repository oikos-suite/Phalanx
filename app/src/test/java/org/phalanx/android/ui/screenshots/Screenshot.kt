package org.phalanx.android.ui.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.phalanx.android.ui.theme.PhalanxTheme

/**
 * Renders [content] in the app's theme and saves it as `build/outputs/roborazzi/[name].png`. The
 * fallback palette is used, as on a phone with wallpaper colours off, so captures are the same
 * on every machine.
 */
internal fun ComposeContentTestRule.shoot(name: String, dark: Boolean = true, content: @Composable () -> Unit) {
    setContent {
        PhalanxTheme(dynamicColor = false, darkTheme = dark, content = content)
    }
    onRoot().captureRoboImage("$OUTPUT/$name.png")
}

private const val OUTPUT = "build/outputs/roborazzi"
