package org.phalanx.android.core.schedule

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.phalanx.android.core.ai.roomsToCatchUp
import org.phalanx.android.core.matrix.ActiveClient
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.core.push.MorningNotifier
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.repository.RoomListRepository

/**
 * The morning catch-up: syncs once, for as long as the server's answer takes, then says in one
 * notification what waits, chosen as the catch-up screen chooses. Nothing is summed up here: the
 * model only runs once the user opens the catch-up, so the phone does no heavy work unasked.
 */
class MorningCatchUpWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    internal interface Dependencies {
        fun morningActive(): ActiveClient
        fun morningRooms(): RoomListRepository
        fun morningSettings(): SettingsStore
        fun morningNotifier(): MorningNotifier
        fun morningScheduler(): MorningCatchUpScheduler
    }

    private val dependencies = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)

    override suspend fun doWork(): Result {
        val current = dependencies.morningSettings().current()
        // Turned off since it was booked: nothing to do, and nothing more to book.
        if (current.morningCatchUp && current.aiSummaries) {
            try {
                val toRead = freshRooms()?.let { roomsToCatchUp(it, System.currentTimeMillis()) }.orEmpty()
                if (toRead.isNotEmpty()) dependencies.morningNotifier().show(toRead)
            } finally {
                // Tomorrow's is booked whatever happened today, so one bad morning never ends the habit.
                dependencies.morningScheduler().scheduleNext(current.morningCatchUpMinutes)
            }
        }
        return Result.success()
    }

    /** The room list after one sync, or null when no account is signed in. */
    @OptIn(FlowPreview::class)
    private suspend fun freshRooms(): List<RoomSummary>? {
        val active = dependencies.morningActive()
        active.restore()
        if (active.client() == null) return null
        val list = dependencies.morningRooms().rooms
        active.startSync(foreground = false)
        try {
            // The server's answer lands as a burst of room updates: read the list once it settles.
            withTimeoutOrNull(SYNC_WAIT_MILLIS) { list.filterNotNull().drop(1).debounce(SETTLE_MILLIS).first() }
        } finally {
            withContext(NonCancellable) { active.stopSync(foreground = false) }
        }
        return list.value.orEmpty()
    }

    private companion object {
        const val SYNC_WAIT_MILLIS = 45_000L
        const val SETTLE_MILLIS = 3_000L
    }
}
