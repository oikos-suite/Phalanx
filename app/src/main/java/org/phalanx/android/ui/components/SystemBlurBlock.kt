package org.phalanx.android.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.function.Consumer

/**
 * What holds the glass off right now although the "Verre dépoli" switch is on. The appearance page
 * shows it as the disabled switch's summary, so the user knows why and that it comes back by itself.
 */
enum class SystemBlurBlock {
    /** Nothing: the glass may blur. */
    None,

    /** Battery saver is on: a blur on every frame costs GPU time the user asked to save. */
    PowerSave,

    /** The system has switched window blurs off (developer setting, some video playback). */
    SystemOff
}

/** The block the app is under, provided once at the top so the settings page reads the same. */
val LocalSystemBlurBlock = staticCompositionLocalOf { SystemBlurBlock.None }

/**
 * Watches battery saver and the system's blur switch, live. Haze blurs inside the window with a
 * RenderEffect, so the system turning window blurs off does not stop it: the app listens and drops
 * the glass itself. Below Android 12 there is no system switch, and no glass either.
 */
@Composable
fun rememberSystemBlurBlock(): SystemBlurBlock {
    val context = LocalContext.current
    var powerSave by remember { mutableStateOf(false) }
    var windowBlur by remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val power = context.getSystemService(PowerManager::class.java)
        powerSave = power.isPowerSaveMode
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                powerSave = power.isPowerSaveMode
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        val listener = Consumer<Boolean> { enabled -> windowBlur = enabled }
        val windows = context.getSystemService(WindowManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            windowBlur = windows.isCrossWindowBlurEnabled
            windows.addCrossWindowBlurEnabledListener(ContextCompat.getMainExecutor(context), listener)
        }
        onDispose {
            context.unregisterReceiver(receiver)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                windows.removeCrossWindowBlurEnabledListener(listener)
            }
        }
    }
    return when {
        powerSave -> SystemBlurBlock.PowerSave
        !windowBlur -> SystemBlurBlock.SystemOff
        else -> SystemBlurBlock.None
    }
}
