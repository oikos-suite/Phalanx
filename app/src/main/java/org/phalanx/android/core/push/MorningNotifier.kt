package org.phalanx.android.core.push

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import org.phalanx.android.MainActivity
import org.phalanx.android.R
import org.phalanx.android.core.prefs.SettingsStore
import org.phalanx.android.data.model.NotificationContent
import org.phalanx.android.data.model.RoomSummary

/**
 * The morning catch-up's one notification, on a channel of its own so it can be silenced apart:
 * how much waits, and in which chats unless notifications hide who wrote. Tapping it opens the
 * catch-up screen.
 */
@Singleton
internal class MorningNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsStore
) {
    private val manager = NotificationManagerCompat.from(context)

    init {
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.notification_channel_morning),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
    }

    /** [toRead]: the rooms a catch-up would read, most worth reading first. */
    @SuppressLint("MissingPermission") // Checked just before.
    suspend fun show(toRead: List<RoomSummary>) {
        if (!allowed()) return
        val resources = context.resources
        val unread = toRead.sumOf { it.unreadCount }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val mentions = toRead.sumOf { it.highlightCount }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val messages = resources.getQuantityString(R.plurals.catch_up_card_unread, toRead.size, unread, toRead.size)
        val counts = if (mentions == 0) {
            messages
        } else {
            context.getString(
                R.string.catch_up_card_with_mentions,
                messages,
                resources.getQuantityString(R.plurals.catch_up_card_mentions, mentions, mentions)
            )
        }
        // Which chats is who wrote: hidden along with the senders when the user asked for that.
        val names = toRead.take(NAMED_ROOMS).joinToString(", ") { it.name }
            .takeIf { settings.current().notificationContent != NotificationContent.Hidden }
        val text = names?.let { context.getString(R.string.morning_text_with_rooms, counts, it) } ?: counts
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.phalanx_notification_accent))
            .setContentTitle(context.getString(R.string.morning_title))
            .setContentText(counts)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setContentIntent(openCatchUp())
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        manager.notify(MORNING_ID, notification)
    }

    private fun allowed(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun openCatchUp(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java)
            .setData("phalanx-catch-up:morning".toUri())
            .putExtra(EXTRA_CATCH_UP, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    companion object {
        const val EXTRA_CATCH_UP = "org.phalanx.android.CATCH_UP"
        private const val CHANNEL = "morning_catch_up"

        // Apart from the message notifications' 1 to 3, the activity alerts' 10s and reminders' 20.
        private const val MORNING_ID = 30

        // Enough to know whether it's worth opening now; the catch-up itself lists them all.
        private const val NAMED_ROOMS = 4
    }
}
