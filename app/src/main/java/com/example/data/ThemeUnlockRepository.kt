package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Singleton extension property for Preferences DataStore
val Context.themeUnlockDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "lucid_wake_theme_unlocks"
)

/**
 * ThemeUnlockRepository
 *
 * Manages 24-hour temporary unlocks for premium visual themes via Jetpack Preferences DataStore.
 * Evaluates whether current system time is within the 24-hour validity window of the saved timestamp.
 */
class ThemeUnlockRepository(private val context: Context) {

  companion object {
    /** 24 hours in milliseconds: 86,400,000 ms */
    const val UNLOCK_DURATION_MS: Long = 24L * 60L * 60L * 1000L

    // Key for global / universal 24-hour premium unlock
    val KEY_PREMIUM_UNLOCK_TIMESTAMP = longPreferencesKey("key_premium_unlock_timestamp")

    // Dynamic key helper for theme-specific unlocks
    fun keyForTheme(themeId: String) = longPreferencesKey("key_theme_unlock_${themeId.lowercase()}")
  }

  /**
   * Flow that evaluates if the global 24-hour premium unlock is currently active.
   * Compares the stored timestamp against System.currentTimeMillis().
   */
  val isGlobalPremiumUnlocked: Flow<Boolean> = context.themeUnlockDataStore.data
    .catch { exception ->
      if (exception is IOException) {
        emit(emptyPreferences())
      } else {
        throw exception
      }
    }
    .map { preferences ->
      val timestamp = preferences[KEY_PREMIUM_UNLOCK_TIMESTAMP] ?: 0L
      isTimestampWithin24Hours(timestamp)
    }

  /**
   * Evaluates whether a specific theme is unlocked (either via its own key or global unlock).
   */
  fun isThemeUnlocked(themeId: String): Flow<Boolean> {
    val themeKey = keyForTheme(themeId)
    return context.themeUnlockDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { preferences ->
        val themeTimestamp = preferences[themeKey] ?: 0L
        val globalTimestamp = preferences[KEY_PREMIUM_UNLOCK_TIMESTAMP] ?: 0L
        val latestTimestamp = maxOf(themeTimestamp, globalTimestamp)
        isTimestampWithin24Hours(latestTimestamp)
      }
  }

  /**
   * Saves the current timestamp (Long) when a theme or premium access is unlocked.
   *
   * @param themeId Optional specific theme ID. If empty or provided, updates both specific and global key.
   * @param timestamp System time in milliseconds (defaults to System.currentTimeMillis()).
   */
  suspend fun saveUnlockTimestamp(
    themeId: String = "",
    timestamp: Long = System.currentTimeMillis()
  ) {
    context.themeUnlockDataStore.edit { preferences ->
      preferences[KEY_PREMIUM_UNLOCK_TIMESTAMP] = timestamp
      if (themeId.isNotBlank()) {
        preferences[keyForTheme(themeId)] = timestamp
      }
    }
  }

  /**
   * Calculates remaining unlock duration in milliseconds. Returns 0L if expired.
   */
  fun getRemainingUnlockDurationMs(themeId: String = ""): Flow<Long> {
    val themeKey = if (themeId.isNotBlank()) keyForTheme(themeId) else null
    return context.themeUnlockDataStore.data
      .catch { emit(emptyPreferences()) }
      .map { preferences ->
        val specific = themeKey?.let { preferences[it] } ?: 0L
        val global = preferences[KEY_PREMIUM_UNLOCK_TIMESTAMP] ?: 0L
        val latest = maxOf(specific, global)
        val elapsed = System.currentTimeMillis() - latest
        if (elapsed in 0 until UNLOCK_DURATION_MS) {
          UNLOCK_DURATION_MS - elapsed
        } else {
          0L
        }
      }
  }

  /**
   * Helper verifying if a timestamp falls within the 24-hour window from now.
   */
  private fun isTimestampWithin24Hours(timestamp: Long): Boolean {
    if (timestamp <= 0L) return false
    val now = System.currentTimeMillis()
    val elapsed = now - timestamp
    return elapsed in 0 until UNLOCK_DURATION_MS
  }
}
