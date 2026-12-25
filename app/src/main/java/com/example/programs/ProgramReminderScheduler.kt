package com.example.programs

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.programs.ChurchProgram
import com.example.data.programs.ProgramDateHelper

sealed interface ReminderScheduleResult {
    data class Scheduled(val triggerEpochMs: Long) : ReminderScheduleResult
    data object PastTriggerTime : ReminderScheduleResult
    data object Cancelled : ReminderScheduleResult
    data class Error(val message: String) : ReminderScheduleResult
}

interface AlarmBackend {
    fun schedule(program: ChurchProgram, triggerEpochMs: Long)
    fun cancel(programId: String)
}

class AndroidAlarmBackend(private val context: Context) : AlarmBackend {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(program: ChurchProgram, triggerEpochMs: Long) {
        ProgramReminderReceiver.ensureChannel(context)
        val pendingIntent = createPendingIntent(
            context = context,
            programId = program.id,
            title = program.title,
            venue = program.venue,
            timeLabel = ProgramDateHelper.formatDateRange(program.startEpochMs, program.endEpochMs)
        )
        alarmManager?.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerEpochMs,
            pendingIntent
        )
    }

    override fun cancel(programId: String) {
        val pendingIntent = createPendingIntent(
            context = context,
            programId = programId,
            title = "",
            venue = "",
            timeLabel = ""
        )
        alarmManager?.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun createPendingIntent(
        context: Context,
        programId: String,
        title: String,
        venue: String,
        timeLabel: String
    ): PendingIntent {
        val intent = Intent(context, ProgramReminderReceiver::class.java).apply {
            action = "com.example.programs.ACTION_PROGRAM_REMINDER"
            putExtra(ProgramReminderReceiver.EXTRA_PROGRAM_ID, programId)
            putExtra(ProgramReminderReceiver.EXTRA_PROGRAM_TITLE, title)
            putExtra(ProgramReminderReceiver.EXTRA_PROGRAM_VENUE, venue)
            putExtra(ProgramReminderReceiver.EXTRA_PROGRAM_TIME, timeLabel)
        }
        return PendingIntent.getBroadcast(
            context,
            programId.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}

/**
 * Schedules and cancels church program reminder notifications with past-time validation
 * and a clean injectable backend for JVM/Robolectric unit testing.
 */
class ProgramReminderScheduler(
    private val alarmBackend: AlarmBackend,
    private val nowMillis: () -> Long = { System.currentTimeMillis() }
) {
    fun scheduleReminder(
        program: ChurchProgram,
        leadMinutes: Int = program.reminderLeadMinutes
    ): ReminderScheduleResult {
        val triggerMs = ProgramDateHelper.computeReminderTriggerMs(program.startEpochMs, leadMinutes)
        if (triggerMs <= nowMillis()) {
            return ReminderScheduleResult.PastTriggerTime
        }
        return runCatching {
            alarmBackend.schedule(
                program.copy(reminderLeadMinutes = leadMinutes),
                triggerMs
            )
            ReminderScheduleResult.Scheduled(triggerMs)
        }.getOrElse { err ->
            ReminderScheduleResult.Error(err.localizedMessage ?: "Unable to schedule reminder.")
        }
    }

    fun cancelReminder(programId: String): ReminderScheduleResult =
        runCatching {
            alarmBackend.cancel(programId)
            ReminderScheduleResult.Cancelled
        }.getOrElse { err ->
            ReminderScheduleResult.Error(err.localizedMessage ?: "Unable to cancel reminder.")
        }
}
