package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.AlarmEntity
import java.util.Calendar

class AlarmScheduler(private val context: Context) {
  private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  fun schedule(alarm: AlarmEntity) {
    if (!alarm.isEnabled) return

    val baseTriggerTime = calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.daysOfWeek)
    val triggerTime = if (alarm.isSmartAlarm) {
      SmartAlarmManager.calculateOptimalWakeMoment(baseTriggerTime, alarm.smartWindowMinutes)
    } else {
      baseTriggerTime
    }

    val intent = Intent(context, AlarmReceiver::class.java).apply {
      action = "com.example.ALARM_TRIGGER"
      putExtra("ALARM_ID", alarm.id)
      putExtra("ALARM_HOUR", alarm.hour)
      putExtra("ALARM_MINUTE", alarm.minute)
      putExtra("ALARM_LABEL", alarm.label)
      putExtra("ALARM_PERSONA", alarm.personaId)
      putExtra("ALARM_GREETING", alarm.customGreeting)
      putExtra("ALARM_CHALLENGE", alarm.challengeType)
      putExtra("ALARM_TONE", alarm.soundTone)
      putExtra("ALARM_CUSTOM_SOUND_URI", alarm.customSoundUri)
      putExtra("ALARM_CUSTOM_SOUND_NAME", alarm.customSoundName)
      putExtra("ALARM_IS_SMART", alarm.isSmartAlarm)
      putExtra("ALARM_SMART_WINDOW", alarm.smartWindowMinutes)
      putExtra("ALARM_AUDIO_MESSAGE_URI", alarm.audioMessageUri)
      putExtra("ALARM_DISPLAY_MESSAGE", alarm.displayMessage)
      putExtra("ALARM_VIBRATE", alarm.vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", alarm.snoozeMinutes)
      putExtra("ALARM_MISSION_TARGET", alarm.missionTarget)
    }

    val pendingIntent = PendingIntent.getBroadcast(
      context,
      alarm.id.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // Activity intent for AlarmClockInfo so system shows alarm icon in status bar
    val showIntent = Intent(context, AlarmActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("ALARM_ID", alarm.id)
    }
    val showPendingIntent = PendingIntent.getActivity(
      context,
      alarm.id.toInt(),
      showIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
          val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
          alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } else {
          alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
      } else {
        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
      }
      Log.d("AlarmScheduler", "Alarm ${alarm.id} scheduled for ${java.util.Date(triggerTime)}")
    } catch (e: SecurityException) {
      Log.e("AlarmScheduler", "Permission denied for exact alarm scheduling", e)
      try {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
      } catch (inner: Exception) {
        Log.e("AlarmScheduler", "Fallback alarm scheduling failed", inner)
      }
    }
  }

  fun cancel(alarm: AlarmEntity) {
    val intent = Intent(context, AlarmReceiver::class.java).apply {
      action = "com.example.ALARM_TRIGGER"
    }
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      alarm.id.toInt(),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun scheduleSnooze(alarmId: Long, snoozeMinutes: Int, label: String, persona: String, greeting: String, challenge: String, tone: String, vibrate: Boolean, missionTarget: String = "") {
    val triggerTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)

    val intent = Intent(context, AlarmReceiver::class.java).apply {
      action = "com.example.ALARM_TRIGGER"
      putExtra("ALARM_ID", alarmId)
      putExtra("ALARM_LABEL", "$label (Snoozed)")
      putExtra("ALARM_PERSONA", persona)
      putExtra("ALARM_GREETING", greeting)
      putExtra("ALARM_CHALLENGE", challenge)
      putExtra("ALARM_TONE", tone)
      putExtra("ALARM_VIBRATE", vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", snoozeMinutes)
      putExtra("ALARM_MISSION_TARGET", missionTarget)
    }

    val pendingIntent = PendingIntent.getBroadcast(
      context,
      (alarmId + 99999).toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val showIntent = Intent(context, AlarmActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("ALARM_ID", alarmId)
    }
    val showPendingIntent = PendingIntent.getActivity(
      context,
      (alarmId + 99999).toInt(),
      showIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (alarmManager.canScheduleExactAlarms()) {
          val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
          alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } else {
          alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
        }
      } else {
        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTime, showPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
      }
    } catch (_: Exception) {
      try {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
      } catch (_: Exception) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
      }
    }
  }

  fun canScheduleExact(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun isIgnoringBatteryOptimizations(): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
    return powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
  }

  companion object {
    fun calculateNextTriggerTime(hour: Int, minute: Int, daysOfWeek: String): Long {
      val now = Calendar.getInstance()
      val candidate = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }

      // If time today has passed, start checking from tomorrow
      if (candidate.timeInMillis <= now.timeInMillis) {
        candidate.add(Calendar.DAY_OF_YEAR, 1)
      }

      // Check for day matching
      for (i in 0..7) {
        if (isDayMatched(candidate.get(Calendar.DAY_OF_WEEK), daysOfWeek)) {
          return candidate.timeInMillis
        }
        candidate.add(Calendar.DAY_OF_YEAR, 1)
      }

      return candidate.timeInMillis
    }

    fun isDayMatched(calendarDayOfWeek: Int, daysOfWeek: String): Boolean {
      return when (daysOfWeek.uppercase()) {
        "DAILY" -> true
        "ONCE" -> true
        "WEEKDAYS" -> calendarDayOfWeek in Calendar.MONDAY..Calendar.FRIDAY
        "WEEKENDS" -> calendarDayOfWeek == Calendar.SATURDAY || calendarDayOfWeek == Calendar.SUNDAY
        else -> {
          val dayCode = when (calendarDayOfWeek) {
            Calendar.SUNDAY -> "SUN"
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THU"
            Calendar.FRIDAY -> "FRI"
            Calendar.SATURDAY -> "SAT"
            else -> ""
          }
          daysOfWeek.uppercase().contains(dayCode)
        }
      }
    }

    fun getTimeRemaining(hour: Int, minute: Int, daysOfWeek: String): String {
      val nextTime = calculateNextTriggerTime(hour, minute, daysOfWeek)
      val diffMs = nextTime - System.currentTimeMillis()
      if (diffMs <= 0) return "in less than a minute"

      val totalMinutes = diffMs / (1000 * 60)
      val hours = totalMinutes / 60
      val minutes = totalMinutes % 60
      val days = hours / 24
      val remHours = hours % 24

      return when {
        days > 0 -> "in $days day${if (days > 1) "s" else ""}, $remHours hr"
        hours > 0 -> "in $hours hr $minutes min"
        else -> "in $minutes min"
      }
    }
  }
}
