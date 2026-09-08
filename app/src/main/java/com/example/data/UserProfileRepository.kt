package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class UserProfile(
  val name: String = "Champion",
  val dailyGoal: String = "Crush today's targets with focus and calm",
  val favoritePersona: String = "COACH",
  val ttsPitch: Float = 1.0f,
  val ttsSpeed: Float = 1.0f,
  val circadianThemeId: String = "OLED_DEEP_DARK",
)

class UserProfileRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences("user_alarm_profile", Context.MODE_PRIVATE)

  private val _profile = MutableStateFlow(loadProfile())
  val profile: StateFlow<UserProfile> = _profile.asStateFlow()

  private fun loadProfile(): UserProfile {
    return UserProfile(
      name = prefs.getString("user_name", "Champion") ?: "Champion",
      dailyGoal = prefs.getString("daily_goal", "Crush today's targets with focus and calm")
        ?: "Crush today's targets with focus and calm",
      favoritePersona = prefs.getString("favorite_persona", "COACH") ?: "COACH",
      ttsPitch = prefs.getFloat("tts_pitch", 1.0f),
      ttsSpeed = prefs.getFloat("tts_speed", 1.0f),
      circadianThemeId = prefs.getString("circadian_theme_id", "OLED_DEEP_DARK") ?: "OLED_DEEP_DARK"
    )
  }

  fun getProfile(): UserProfile = _profile.value

  fun updateProfile(
    name: String,
    dailyGoal: String,
    favoritePersona: String,
    ttsPitch: Float,
    ttsSpeed: Float,
    circadianThemeId: String = _profile.value.circadianThemeId
  ) {
    prefs.edit()
      .putString("user_name", name.trim().ifEmpty { "Champion" })
      .putString("daily_goal", dailyGoal.trim())
      .putString("favorite_persona", favoritePersona)
      .putFloat("tts_pitch", ttsPitch)
      .putFloat("tts_speed", ttsSpeed)
      .putString("circadian_theme_id", circadianThemeId)
      .apply()
    _profile.value = loadProfile()
  }

  fun updateTheme(themeId: String) {
    prefs.edit()
      .putString("circadian_theme_id", themeId)
      .apply()
    _profile.value = loadProfile()
  }

  fun interpolateGreeting(template: String, customName: String? = null, customGoal: String? = null): String {
    val currentProf = _profile.value
    val name = (customName ?: currentProf.name).ifBlank { "Champion" }
    val goal = (customGoal ?: currentProf.dailyGoal).ifBlank { "make today extraordinary" }

    val cal = Calendar.getInstance()
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time)

    var result = template
    if (result.isBlank()) {
      result = "Good morning {name}. It is {time} on this wonderful {day}. Remember your goal: {goal}. Rise and shine!"
    }

    return result
      .replace("{name}", name, ignoreCase = true)
      .replace("{goal}", goal, ignoreCase = true)
      .replace("{time}", timeFormat, ignoreCase = true)
      .replace("{day}", dayFormat, ignoreCase = true)
  }
}
