package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlarmApplication
import com.example.alarm.AlarmActivity
import com.example.alarm.AlarmScheduler
import com.example.alarm.AlarmService
import com.example.data.AlarmEntity
import com.example.data.UserProfile
import com.example.persona.PersonaPresets
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class AlarmViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
  private val app = application as AlarmApplication
  private val alarmRepo = app.alarmRepository
  private val profileRepo = app.userProfileRepository
  private val scheduler = AlarmScheduler(application)

  val alarms: StateFlow<List<AlarmEntity>> = alarmRepo.allAlarms
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val userProfile: StateFlow<UserProfile> = profileRepo.profile

  private var tts: TextToSpeech? = null
  private var isTtsReady = false

  init {
    tts = TextToSpeech(application, this)
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      val res = tts?.setLanguage(Locale.getDefault())
      if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
        tts?.setLanguage(Locale.US)
      }
      isTtsReady = true
    }
  }

  fun saveAlarm(alarm: AlarmEntity) {
    viewModelScope.launch {
      if (alarm.id == 0L) {
        val newId = alarmRepo.insert(alarm)
        if (alarm.isEnabled) {
          scheduler.schedule(alarm.copy(id = newId))
        }
      } else {
        alarmRepo.update(alarm)
        if (alarm.isEnabled) {
          scheduler.schedule(alarm)
        } else {
          scheduler.cancel(alarm)
        }
      }
    }
  }

  fun toggleAlarm(alarm: AlarmEntity) {
    val updated = alarm.copy(isEnabled = !alarm.isEnabled)
    viewModelScope.launch {
      alarmRepo.update(updated)
      if (updated.isEnabled) {
        scheduler.schedule(updated)
      } else {
        scheduler.cancel(updated)
      }
    }
  }

  fun deleteAlarm(alarm: AlarmEntity) {
    viewModelScope.launch {
      scheduler.cancel(alarm)
      alarmRepo.delete(alarm)
    }
  }

  fun updateProfile(
    name: String,
    dailyGoal: String,
    favoritePersona: String,
    pitch: Float,
    speed: Float,
    circadianThemeId: String = userProfile.value.circadianThemeId
  ) {
    profileRepo.updateProfile(name, dailyGoal, favoritePersona, pitch, speed, circadianThemeId)
  }

  fun updateTheme(themeId: String) {
    profileRepo.updateTheme(themeId)
  }

  fun previewVoice(template: String, customPitch: Float? = null, customSpeed: Float? = null) {
    if (!isTtsReady) return
    val interpolated = profileRepo.interpolateGreeting(template)
    val prof = userProfile.value
    tts?.let { engine ->
      engine.setPitch(customPitch ?: prof.ttsPitch)
      engine.setSpeechRate(customSpeed ?: prof.ttsSpeed)
      engine.speak(interpolated, TextToSpeech.QUEUE_FLUSH, null, "PreviewUtterance")
    }
  }

  fun stopVoicePreview() {
    try {
      tts?.stop()
    } catch (_: Exception) {}
  }

  fun testTriggerAlarm(context: Context, alarm: AlarmEntity) {
    val persona = PersonaPresets.getById(alarm.personaId)
    val template = if (alarm.customGreeting.isNotBlank()) alarm.customGreeting else persona.defaultScript

    val serviceIntent = Intent(context, AlarmService::class.java).apply {
      action = AlarmService.ACTION_START_ALARM
      putExtra("ALARM_ID", alarm.id)
      putExtra("ALARM_LABEL", "${alarm.label} (Test)")
      putExtra("ALARM_PERSONA", alarm.personaId)
      putExtra("ALARM_GREETING", template)
      putExtra("ALARM_CHALLENGE", alarm.challengeType)
      putExtra("ALARM_TONE", alarm.soundTone)
      putExtra("ALARM_VIBRATE", alarm.vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", alarm.snoozeMinutes)
    }
    context.startService(serviceIntent)

    val activityIntent = Intent(context, AlarmActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("ALARM_ID", alarm.id)
      putExtra("ALARM_LABEL", "${alarm.label} (Test)")
      putExtra("ALARM_PERSONA", alarm.personaId)
      putExtra("ALARM_GREETING", template)
      putExtra("ALARM_CHALLENGE", alarm.challengeType)
      putExtra("ALARM_TONE", alarm.soundTone)
      putExtra("ALARM_VIBRATE", alarm.vibrate)
      putExtra("ALARM_SNOOZE_MINUTES", alarm.snoozeMinutes)
    }
    context.startActivity(activityIntent)
  }

  override fun onCleared() {
    super.onCleared()
    try {
      tts?.shutdown()
    } catch (_: Exception) {}
  }
}
