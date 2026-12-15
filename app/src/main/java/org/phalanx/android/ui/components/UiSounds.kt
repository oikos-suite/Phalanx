package org.phalanx.android.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import org.phalanx.android.R

/** The three moments the app can mark with a short sound, once the user turns sounds on. */
internal enum class UiSound(@RawRes val res: Int) {
    Sent(R.raw.sound_sent),
    Received(R.raw.sound_received),
    Wrong(R.raw.sound_wrong)
}

@Stable
internal fun interface UiSounds {
    fun play(sound: UiSound)
}

/** Sounds off, the default: nothing is loaded and nothing plays. */
internal val NoSounds = UiSounds { }

internal val LocalUiSounds = staticCompositionLocalOf { NoSounds }

/**
 * The app's sounds while [enabled]: decoded once into a SoundPool that is released as soon as they
 * are turned off or the activity goes, so a user who never turns them on never loads them.
 */
@Composable
internal fun rememberUiSounds(enabled: Boolean): UiSounds {
    val context = LocalContext.current.applicationContext
    val pool = remember(enabled) { if (enabled) PoolSounds(context) else null }
    DisposableEffect(pool) { onDispose { pool?.release() } }
    return pool ?: NoSounds
}

/**
 * Plays as a system sound (sonification), and only while the phone's ringer is on: silent and
 * vibrate mean no sound from the app either.
 */
private class PoolSounds(context: Context) : UiSounds {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val pool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids = UiSound.entries.associateWith { pool.load(context, it.res, PRIORITY) }

    override fun play(sound: UiSound) {
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        pool.play(ids.getValue(sound), VOLUME, VOLUME, PRIORITY, NO_LOOP, NORMAL_RATE)
    }

    fun release() = pool.release()

    private companion object {
        const val MAX_STREAMS = 2
        const val PRIORITY = 1
        const val NO_LOOP = 0
        const val NORMAL_RATE = 1f

        /** The files already peak at half scale; this keeps them discreet. */
        const val VOLUME = 0.6f
    }
}
