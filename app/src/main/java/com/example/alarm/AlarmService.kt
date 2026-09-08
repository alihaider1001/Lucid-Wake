package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.data.UserProfileRepository
import com.example.persona.PersonaPresets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class AlarmService : Service(), TextToSpeech.OnInitListener {
  private var toneGenerator: ToneGenerator? = null
  private var customSoundPlayer: MediaPlayer? = null
  private var voiceMessagePlayer: MediaPlayer? = null
  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  private var messageToSpeak: String = ""
  private var ttsLoopJob: Job? = null
  private var vibrator: Vibrator? = null
  private var serviceWakeLock: android.os.PowerManager.WakeLock? = null

  companion object {
    const val CHANNEL_ID = "alarm_channel_high_priority"
    const val NOTIFICATION_ID = 1001
    const val ACTION_START_ALARM = "ACTION_START_ALARM"
    const val ACTION_STOP_ALARM = "ACTION_STOP_ALARM"

    var isAlarmRunning = false
      private set
  }

  override fun onCreate() {
    super.onCreate()
    toneGenerator = ToneGenerator()
    initVibrator()
    createNotificationChannel()
    tts = TextToSpeech(this, this)
  }

  private fun initVibrator() {
    vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
      vibratorManager.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "Active Alarm Notifications",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "Full priority channel for active alarms and voice wake-up"
        setBypassDnd(true)
        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        enableVibration(true)
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent == null) return START_NOT_STICKY

    if (intent.action == ACTION_STOP_ALARM) {
      stopAlarm()
      return START_NOT_STICKY
    }

    isAlarmRunning = true

    // Acquire persistent foreground service WakeLock to prevent aggressive OS sleep/killing
    try {
      if (serviceWakeLock == null || serviceWakeLock?.isHeld == false) {
        val powerManager = getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        @Suppress("DEPRECATION")
        serviceWakeLock = powerManager.newWakeLock(
          android.os.PowerManager.PARTIAL_WAKE_LOCK or android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP,
          "PersonalizedAlarm:AlarmServiceActiveWakeLock"
        ).apply {
          setReferenceCounted(false)
          acquire(10 * 60 * 1000L) // 10 minutes maximum ringing safety timeout
        }
      }
    } catch (e: Exception) {
      Log.e("AlarmService", "Failed to acquire service wake lock", e)
    }

    // Release receiver's temporary handoff lock
    AlarmReceiver.releaseWakeLock()

    val alarmId = intent.getLongExtra("ALARM_ID", -1L)
    val label = intent.getStringExtra("ALARM_LABEL") ?: "Wake Up"
    val persona = intent.getStringExtra("ALARM_PERSONA") ?: "COACH"
    val customGreeting = intent.getStringExtra("ALARM_GREETING") ?: ""
    val challenge = intent.getStringExtra("ALARM_CHALLENGE") ?: "NONE"
    val tone = intent.getStringExtra("ALARM_TONE") ?: "SUNRISE"
    val customSoundUri = intent.getStringExtra("ALARM_CUSTOM_SOUND_URI")
    val audioMessageUri = intent.getStringExtra("ALARM_AUDIO_MESSAGE_URI")
    val displayMessage = intent.getStringExtra("ALARM_DISPLAY_MESSAGE") ?: ""
    val shouldVibrate = intent.getBooleanExtra("ALARM_VIBRATE", true)
    val snoozeMinutes = intent.getIntExtra("ALARM_SNOOZE_MINUTES", 10)

    val profileRepo = UserProfileRepository(this)
    val personaPreset = PersonaPresets.getById(persona)
    val effectiveMessage = if (displayMessage.isNotBlank()) {
      displayMessage
    } else if (customGreeting.isNotBlank()) {
      customGreeting
    } else {
      personaPreset.defaultScript
    }
    messageToSpeak = profileRepo.interpolateGreeting(effectiveMessage)

    val notification = buildForegroundNotification(alarmId, label, persona, messageToSpeak, challenge, tone, shouldVibrate, snoozeMinutes)
    startForeground(NOTIFICATION_ID, notification)

    // Play Custom Sound if provided; otherwise play Synthesized Preset Tone
    // Offload audio file reading and initialization to Dispatchers.IO to maintain instant main thread responsiveness
    CoroutineScope(Dispatchers.IO).launch {
      var isUsingCustomSound = false
      if (!customSoundUri.isNullOrBlank()) {
        val soundFile = File(customSoundUri)
        if (soundFile.exists()) {
          try {
            customSoundPlayer = MediaPlayer().apply {
              setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_ALARM)
                  .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                  .build()
              )
              setDataSource(soundFile.absolutePath)
              isLooping = true
              prepare()
              start()
            }
            isUsingCustomSound = true
          } catch (e: Exception) {
            Log.e("AlarmService", "Failed to play custom sound file", e)
          }
        }
      }

      if (!isUsingCustomSound) {
        // Start tone playback
        toneGenerator?.startPlaying(tone)
      }
    }

    // Start vibration loop
    if (shouldVibrate) {
      startVibration()
    }

    // Handle Voice: Custom Recorded Audio Note or Personalized TTS Loop
    var isUsingRecordedVoice = false
    if (!audioMessageUri.isNullOrBlank()) {
      val audioFile = File(audioMessageUri)
      if (audioFile.exists()) {
        isUsingRecordedVoice = true
        startRecordedVoiceLoop(audioFile.absolutePath)
      }
    }

    if (!isUsingRecordedVoice) {
      // Schedule TTS loop
      startTtsLoop()
    }

    return START_STICKY
  }

  private fun startRecordedVoiceLoop(audioPath: String) {
    ttsLoopJob?.cancel()
    ttsLoopJob = CoroutineScope(Dispatchers.Main).launch {
      // Wait 3 seconds for intro sound, then play recorded voice note
      delay(3000)
      while (isActive && isAlarmRunning) {
        try {
          voiceMessagePlayer?.release()
          voiceMessagePlayer = MediaPlayer().apply {
            setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            )
            setDataSource(audioPath)
            prepare()
            start()
          }
        } catch (e: Exception) {
          Log.e("AlarmService", "Error playing recorded audio message", e)
        }
        delay(14000) // Replay every 14 seconds
      }
    }
  }

  private fun startVibration() {
    vibrator?.let { vib ->
      val pattern = longArrayOf(0, 600, 400, 600, 1000)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(VibrationEffect.createWaveform(pattern, 0))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(pattern, 0)
      }
    }
  }

  private fun startTtsLoop() {
    ttsLoopJob?.cancel()
    ttsLoopJob = CoroutineScope(Dispatchers.Main).launch {
      // Allow the chime to sound first for 3 seconds, then deliver the personalized voice greeting!
      delay(3000)
      while (isActive && isAlarmRunning) {
        if (isTtsReady && messageToSpeak.isNotBlank()) {
          speakPersonalizedGreeting()
        }
        delay(12000) // Re-speak greeting every 12 seconds
      }
    }
  }

  private fun speakPersonalizedGreeting() {
    val userProfile = UserProfileRepository(this).profile.value
    tts?.let { engine ->
      engine.setPitch(userProfile.ttsPitch)
      engine.setSpeechRate(userProfile.ttsSpeed)
      val params = android.os.Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
      }
      engine.speak(messageToSpeak, TextToSpeech.QUEUE_FLUSH, params, "AlarmGreetingUtterance")
    }
  }

  private fun buildForegroundNotification(
    alarmId: Long,
    label: String,
    persona: String,
    greeting: String,
    challenge: String,
    tone: String,
    vibrate: Boolean,
    snoozeMinutes: Int
  ): Notification {
    val fullScreenIntent = Intent(this, AlarmActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("ALARM_ID", alarmId)
      putExtra("ALARM_LABEL", label)
      putExtra("ALARM_PERSONA", persona)
      putExtra("ALARM_GREETING", greeting)
      putExtra("ALARM_CHALLENGE", challenge)
      putExtra("ALARM_TONE", tone)
      putExtra("ALARM_VIBRATE", vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", snoozeMinutes)
    }

    val pendingFullScreenIntent = PendingIntent.getActivity(
      this,
      1002,
      fullScreenIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val stopIntent = Intent(this, AlarmService::class.java).apply {
      action = ACTION_STOP_ALARM
    }
    val pendingStopIntent = PendingIntent.getService(
      this,
      1003,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(label)
      .setContentText("Lucid Wake Alarm Ringing - Tap to open")
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setOngoing(true)
      .setFullScreenIntent(pendingFullScreenIntent, true)
      .setContentIntent(pendingFullScreenIntent)
      .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", pendingStopIntent)
      .build()
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val result = tts?.setLanguage(Locale.getDefault())
      if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
        tts?.setLanguage(Locale.US)
      }
      isTtsReady = true
      tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {}
        override fun onDone(utteranceId: String?) {}
        override fun onError(utteranceId: String?) {}
      })
    } else {
      Log.e("AlarmService", "TextToSpeech init failed with status: $status")
    }
  }

  private fun stopAlarm() {
    isAlarmRunning = false
    ttsLoopJob?.cancel()
    toneGenerator?.stop()
    try {
      customSoundPlayer?.apply {
        if (isPlaying) stop()
        release()
      }
    } catch (_: Exception) {}
    customSoundPlayer = null

    try {
      voiceMessagePlayer?.apply {
        if (isPlaying) stop()
        release()
      }
    } catch (_: Exception) {}
    voiceMessagePlayer = null

    vibrator?.cancel()
    try {
      tts?.stop()
    } catch (_: Exception) {}

    try {
      if (serviceWakeLock?.isHeld == true) {
        serviceWakeLock?.release()
      }
    } catch (_: Exception) {}
    serviceWakeLock = null

    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  override fun onDestroy() {
    stopAlarm()
    try {
      tts?.shutdown()
    } catch (_: Exception) {}
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null
}
