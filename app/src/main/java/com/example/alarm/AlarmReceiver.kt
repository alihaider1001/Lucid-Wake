package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
  companion object {
    private var receiverWakeLock: PowerManager.WakeLock? = null

    fun acquireWakeLock(context: Context) {
      try {
        if (receiverWakeLock == null || receiverWakeLock?.isHeld == false) {
          val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
          @Suppress("DEPRECATION")
          receiverWakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "PersonalizedAlarm:AlarmReceiverWakeLock"
          ).apply {
            setReferenceCounted(false)
            acquire(90 * 1000L) // 90 seconds safety window while service starts
          }
        }
      } catch (e: Exception) {
        Log.e("AlarmReceiver", "Failed to acquire wake lock in AlarmReceiver", e)
      }
    }

    fun releaseWakeLock() {
      try {
        if (receiverWakeLock?.isHeld == true) {
          receiverWakeLock?.release()
        }
      } catch (_: Exception) {}
      receiverWakeLock = null
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    Log.d("AlarmReceiver", "Alarm triggered with action: ${intent.action}")

    // 1. Immediately acquire wake lock to defeat aggressive CPU sleep / task killers
    acquireWakeLock(context)

    val alarmId = intent.getLongExtra("ALARM_ID", -1L)
    val label = intent.getStringExtra("ALARM_LABEL") ?: "Wake Up"
    val persona = intent.getStringExtra("ALARM_PERSONA") ?: "COACH"
    val greeting = intent.getStringExtra("ALARM_GREETING") ?: ""
    val challenge = intent.getStringExtra("ALARM_CHALLENGE") ?: "NONE"
    val tone = intent.getStringExtra("ALARM_TONE") ?: "SUNRISE"
    val customSoundUri = intent.getStringExtra("ALARM_CUSTOM_SOUND_URI")
    val customSoundName = intent.getStringExtra("ALARM_CUSTOM_SOUND_NAME")
    val isSmart = intent.getBooleanExtra("ALARM_IS_SMART", false)
    val smartWindow = intent.getIntExtra("ALARM_SMART_WINDOW", 30)
    val audioMessageUri = intent.getStringExtra("ALARM_AUDIO_MESSAGE_URI")
    val displayMessage = intent.getStringExtra("ALARM_DISPLAY_MESSAGE") ?: ""
    val vibrate = intent.getBooleanExtra("ALARM_VIBRATE", true)
    val snoozeMinutes = intent.getIntExtra("ALARM_SNOOZE_MINUTES", 10)
    val missionTarget = intent.getStringExtra("ALARM_MISSION_TARGET") ?: ""

    // Start Alarm Foreground Service to handle TTS, tone playback, and persistent notification
    val serviceIntent = Intent(context, AlarmService::class.java).apply {
      action = AlarmService.ACTION_START_ALARM
      putExtra("ALARM_ID", alarmId)
      putExtra("ALARM_LABEL", label)
      putExtra("ALARM_PERSONA", persona)
      putExtra("ALARM_GREETING", greeting)
      putExtra("ALARM_CHALLENGE", challenge)
      putExtra("ALARM_TONE", tone)
      putExtra("ALARM_CUSTOM_SOUND_URI", customSoundUri)
      putExtra("ALARM_CUSTOM_SOUND_NAME", customSoundName)
      putExtra("ALARM_IS_SMART", isSmart)
      putExtra("ALARM_SMART_WINDOW", smartWindow)
      putExtra("ALARM_AUDIO_MESSAGE_URI", audioMessageUri)
      putExtra("ALARM_DISPLAY_MESSAGE", displayMessage)
      putExtra("ALARM_VIBRATE", vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", snoozeMinutes)
      putExtra("ALARM_MISSION_TARGET", missionTarget)
    }

    try {
      ContextCompat.startForegroundService(context, serviceIntent)
    } catch (e: Exception) {
      Log.e("AlarmReceiver", "Failed to start AlarmService", e)
    }

    // Launch Fullscreen AlarmActivity
    val activityIntent = Intent(context, AlarmActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or
          Intent.FLAG_ACTIVITY_CLEAR_TOP or
          Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
      putExtra("ALARM_ID", alarmId)
      putExtra("ALARM_LABEL", label)
      putExtra("ALARM_PERSONA", persona)
      putExtra("ALARM_GREETING", greeting)
      putExtra("ALARM_CHALLENGE", challenge)
      putExtra("ALARM_TONE", tone)
      putExtra("ALARM_CUSTOM_SOUND_URI", customSoundUri)
      putExtra("ALARM_CUSTOM_SOUND_NAME", customSoundName)
      putExtra("ALARM_IS_SMART", isSmart)
      putExtra("ALARM_SMART_WINDOW", smartWindow)
      putExtra("ALARM_AUDIO_MESSAGE_URI", audioMessageUri)
      putExtra("ALARM_DISPLAY_MESSAGE", displayMessage)
      putExtra("ALARM_VIBRATE", vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", snoozeMinutes)
      putExtra("ALARM_MISSION_TARGET", missionTarget)
    }

    try {
      context.startActivity(activityIntent)
    } catch (e: Exception) {
      Log.e("AlarmReceiver", "Failed to launch AlarmActivity directly", e)
    }
  }
}
