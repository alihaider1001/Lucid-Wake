package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Long = 0,
  val hour: Int,
  val minute: Int,
  val label: String = "Morning Wake Up",
  val isEnabled: Boolean = true,
  val daysOfWeek: String = "DAILY", // DAILY, WEEKDAYS, WEEKENDS, ONCE, or comma-separated days: MON,TUE...
  val personaId: String = "COACH", // COACH, ZEN, EXECUTIVE, FRIEND, STOIC, CUSTOM
  val customGreeting: String = "",
  val challengeType: String = "NONE", // NONE, MATH, AFFIRMATION, SHAKE
  val soundTone: String = "SUNRISE", // SUNRISE, EUPHORIA, ZEN_BELLS, ACOUSTIC_JOY, CELESTIAL, MARIMBA, RADAR, VOICE_ONLY
  val customSoundUri: String? = null,
  val customSoundName: String? = null,
  val isSmartAlarm: Boolean = false,
  val smartWindowMinutes: Int = 20, // 10, 15, 20, 30 min (default 20 min)
  val audioMessageUri: String? = null,
  val displayMessage: String = "",
  val vibrate: Boolean = true,
  val snoozeMinutes: Int = 10,
  val missionTarget: String = "" // Target barcode or mission configuration
)
