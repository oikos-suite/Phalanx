package org.phalanx.android.ui.screenshots

import android.os.Looper
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import java.util.Locale
import org.phalanx.android.ui.theme.PhalanxTheme
import org.phalanx.android.ui.theme.page
import org.robolectric.Shadows.shadowOf

/**
 * Renders [content] in the app's theme and saves it as `build/outputs/roborazzi/[name].png`. A
 * dark one is then turned light in place and saved as `[name]_clair.png`, so every screen is seen in
 * both themes. The fallback palette is used, as on a phone with wallpaper colours off, so captures
 * are the same on every machine. [ready] holds the capture back until what the screen loads on its
 * own is there, [photos] until its pictures are done fading in.
 */
internal fun ComposeContentTestRule.shoot(
    name: String,
    dark: Boolean = true,
    ready: () -> Boolean = { true },
    photos: Boolean = false,
    content: @Composable () -> Unit
) {
    // Times and dates follow the same French locale as the strings.
    Locale.setDefault(Locale.FRANCE)
    val night = mutableStateOf(dark)
    setContent { Themed(night.value, content) }
    waitFor(ready)
    // What rises in after a delay counts as still until its turn comes: given the time to arrive.
    settle()
    if (photos) {
        // A photo starts fading in on the real clock the first time it is drawn, so it is drawn once for nothing.
        onRoot().captureRoboImage("$OUTPUT/$name.png")
        Thread.sleep(FADE_MILLIS)
    }
    onRoot().captureRoboImage("$OUTPUT/$name.png")
    if (dark) inLight(night) { onRoot().captureRoboImage("$OUTPUT/${name}_clair.png") }
}

private fun ComposeContentTestRule.settle() {
    mainClock.advanceTimeBy(SETTLE_MILLIS)
    waitForIdle()
}

/** [capture]s the screen turned light in place, then back in the dark, for a test that goes on from here. */
private fun ComposeContentTestRule.inLight(night: MutableState<Boolean>, capture: () -> Unit) {
    night.value = false
    settle()
    capture()
    night.value = true
    settle()
}

private fun ComposeContentTestRule.waitFor(ready: () -> Boolean) = waitUntil(LOAD_MILLIS) {
    // What a file or a background thread brings back is posted here, and only runs when asked to.
    shadowOf(Looper.getMainLooper()).idle()
    ready()
}

/** Renders [content] in [locale] and captures every window, so a lifted menu or a sheet is in the image too. */
internal fun ComposeContentTestRule.shootWindows(
    name: String,
    dark: Boolean = true,
    locale: Locale = Locale.FRANCE,
    ready: () -> Boolean = { true },
    content: @Composable () -> Unit
) {
    Locale.setDefault(locale)
    val night = mutableStateOf(dark)
    setContent { Themed(night.value, content) }
    waitFor(ready)
    settle()
    captureScreenRoboImage("$OUTPUT/$name.png")
    if (dark) inLight(night) { captureScreenRoboImage("$OUTPUT/${name}_clair.png") }
}

/**
 * As [shootWindows] with the clock stepped by hand, for a window whose text field has the focus: its
 * cursor blinks for ever, so waiting for it to be still never ends. [photos] as in [shoot].
 */
internal fun ComposeContentTestRule.shootFocused(
    name: String,
    photos: Boolean = false,
    content: @Composable () -> Unit
) {
    Locale.setDefault(Locale.FRANCE)
    mainClock.autoAdvance = false
    setContent { Themed(content = content) }
    mainClock.advanceTimeBy(SETTLE_MILLIS)
    if (photos) {
        captureScreenRoboImage("$OUTPUT/$name.png")
        Thread.sleep(FADE_MILLIS)
        mainClock.advanceTimeByFrame()
    }
    captureScreenRoboImage("$OUTPUT/$name.png")
}

/** The app's theme on the fallback palette, over the ground PhalanxApp lays under every screen. */
@Composable
internal fun Themed(dark: Boolean = true, content: @Composable () -> Unit) {
    // Glass on, as on a phone running Android 12 or later outside battery saver.
    PhalanxTheme(dynamicColor = false, darkTheme = dark, glass = true) {
        // The same ground PhalanxApp lays under every screen, which also sets their content colour.
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.page, content = content)
    }
}

/** A Pixel 7 in French, the language the app is written for first. */
internal const val PHONE = "fr-rFR-" + RobolectricDeviceQualifiers.Pixel7

/** The same phone, tall enough to show a scrolling page whole. */
internal const val TALL = "fr-rFR-w412dp-h2400dp-normal-long-notround-any-420dpi-keyshidden-nonav"

internal const val OUTPUT = "build/outputs/roborazzi"

private const val LOAD_MILLIS = 5_000L
private const val SETTLE_MILLIS = 1_500L
private const val FADE_MILLIS = 600L
