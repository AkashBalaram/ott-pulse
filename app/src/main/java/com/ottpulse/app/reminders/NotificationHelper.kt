package com.ottpulse.app.reminders

import android.Manifest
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
import com.ottpulse.app.MainActivity
import com.ottpulse.app.data.MovieRelease
import com.ottpulse.app.data.ReminderMode
import java.time.DayOfWeek
import java.time.LocalDate

data class ReminderDigest(
    val title: String,
    val body: String,
    val movieCount: Int
)

object NotificationHelper {
    const val CHANNEL_ID = "ott_pulse_daily_releases"
    private const val CHANNEL_NAME = "Daily OTT Releases"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Alerts for Indian & Hollywood movies releasing on OTT today"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Pure helper for composing notification copy (unit-testable without Android framework).
     */
    fun buildDigest(
        today: LocalDate,
        mode: ReminderMode,
        allMovies: List<MovieRelease>,
        savedIds: Set<String>
    ): ReminderDigest? {
        val candidateMovies = when (mode) {
            ReminderMode.DAILY_ALL -> allMovies.filter { it.releaseDate == today }
            ReminderMode.WATCHLIST_ONLY -> allMovies.filter { it.releaseDate == today && savedIds.contains(it.id) }
            ReminderMode.FRIDAY_WEEKEND -> {
                if (today.dayOfWeek != DayOfWeek.FRIDAY) return null
                val sunday = today.plusDays(2)
                allMovies.filter { !it.releaseDate.isBefore(today) && !it.releaseDate.isAfter(sunday) }
            }
        }

        if (candidateMovies.isEmpty()) return null

        val title = when (mode) {
            ReminderMode.FRIDAY_WEEKEND -> "${candidateMovies.size} weekend OTT drop${if (candidateMovies.size == 1) "" else "s"}!"
            ReminderMode.WATCHLIST_ONLY -> "${candidateMovies.size} saved movie${if (candidateMovies.size == 1) "" else "s"} streaming today!"
            ReminderMode.DAILY_ALL -> "${candidateMovies.size} new OTT release${if (candidateMovies.size == 1) "" else "s"} today"
        }

        val summaryLines = candidateMovies.take(4).joinToString(" • ") { "${it.title} (${it.platform})" }
        val extra = if (candidateMovies.size > 4) " +${candidateMovies.size - 4} more" else ""
        return ReminderDigest(
            title = title,
            body = summaryLines + extra,
            movieCount = candidateMovies.size
        )
    }

    fun showDigest(context: Context, digest: ReminderDigest): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(digest.title)
            .setContentText(digest.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(digest.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
