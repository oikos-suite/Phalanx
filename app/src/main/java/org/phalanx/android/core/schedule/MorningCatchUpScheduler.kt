package org.phalanx.android.core.schedule

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One job a day at the time the user picked, never more: each run books the next. It waits for a
 * network and a battery that isn't low, so it may come a little late but never drains the phone.
 */
@Singleton
class MorningCatchUpScheduler @Inject constructor(@ApplicationContext context: Context) {
    private val work = WorkManager.getInstance(context)

    /** Books the next run at [minutes] past midnight, replacing any booked at another time. */
    fun schedule(minutes: Int) = enqueue(minutes, ExistingWorkPolicy.REPLACE)

    /** From the running job: queued behind it, since replacing would cancel the job itself. */
    fun scheduleNext(minutes: Int) = enqueue(minutes, ExistingWorkPolicy.APPEND_OR_REPLACE)

    fun cancel() {
        work.cancelUniqueWork(NAME)
    }

    private fun enqueue(minutes: Int, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<MorningCatchUpWorker>()
            .setInitialDelay(delayUntil(minutes, ZonedDateTime.now()), TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()
        work.enqueueUniqueWork(NAME, policy, request)
    }

    private companion object {
        const val NAME = "morning-catch-up"
    }
}

/** Milliseconds from [now] to the next [minutes] past midnight, today if still ahead, else tomorrow. */
internal fun delayUntil(minutes: Int, now: ZonedDateTime): Long {
    val today = now.toLocalDate().atStartOfDay(now.zone).plusMinutes(minutes.toLong())
    val next = if (today.isAfter(now)) today else today.plusDays(1)
    return Duration.between(now, next).toMillis()
}
