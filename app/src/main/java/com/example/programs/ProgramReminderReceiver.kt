package com.example.programs

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

/**
 * Receives scheduled church program reminder alarms and displays a rich
 * notification directing worshippers back to the ZAFM app.
 */
class ProgramReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val programId = intent.getStringExtra(EXTRA_PROGRAM_ID) ?: return
        val title = intent.getStringExtra(EXTRA_PROGRAM_TITLE) ?: "ZAFM Church Program"
        val venue = intent.getStringExtra(EXTRA_PROGRAM_VENUE).orEmpty()
        val timeLabel = intent.getStringExtra(EXTRA_PROGRAM_TIME).orEmpty()

        ensureChannel(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            programId.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_PROGRAM_ID, programId)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val body = buildString {
            if (timeLabel.isNotBlank()) append(timeLabel)
            if (venue.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(venue)
            }
            if (isEmpty()) append("Tap to view program details.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(programId.hashCode(), notification)
        }
    }

    companion object {
        const val CHANNEL_ID = "zafm_program_reminders"
        const val EXTRA_PROGRAM_ID = "extra_program_id"
        const val EXTRA_PROGRAM_TITLE = "extra_program_title"
        const val EXTRA_PROGRAM_VENUE = "extra_program_venue"
        const val EXTRA_PROGRAM_TIME = "extra_program_time"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Church Program Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Reminders for upcoming ZAFM Global Faith Ministries programs."
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}
