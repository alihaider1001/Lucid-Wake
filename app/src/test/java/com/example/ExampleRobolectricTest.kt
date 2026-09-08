package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.GeminiSleepAdvisor
import com.example.alarm.SmartAlarmManager
import com.example.alarm.ToneGenerator
import com.example.data.AlarmEntity
import com.example.data.UserProfileRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Lucid Wake", appName)
  }

  @Test
  fun `test personalized greeting interpolation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = UserProfileRepository(context)
    val template = "Wake up {name}! Remember your goal: {goal}."
    val interpolated = repo.interpolateGreeting(template, customName = "Alex", customGoal = "Run 5k")
    assertTrue(interpolated.contains("Alex"))
    assertTrue(interpolated.contains("Run 5k"))
  }

  @Test
  fun `test smart alarm window range calculation`() {
    val windowStr = SmartAlarmManager.formatWindowRange(hour = 7, minute = 0, windowMinutes = 30)
    assertTrue("Should include start and end of window", windowStr.contains("6:30 AM") && windowStr.contains("7:00 AM"))

    val bedtimes = SmartAlarmManager.calculateBedtimesForWakeUp(targetHour = 7, targetMinute = 0)
    assertTrue(bedtimes.isNotEmpty())
    val recommended = bedtimes.find { it.isRecommended }
    assertNotNull(recommended)
    assertEquals(5, recommended?.cycles)

    val targetMillis = System.currentTimeMillis() + 8 * 3600 * 1000L
    val optimalMoment = SmartAlarmManager.calculateOptimalWakeMoment(
      targetTimeMillis = targetMillis,
      windowMinutes = 30
    )
    assertTrue(optimalMoment <= targetMillis)
  }

  @Test
  fun `test tone generator presets have pleasant and energizing options`() {
    val presets = ToneGenerator.PRESETS
    assertTrue(presets.isNotEmpty())
    assertTrue("Should have energizing tones", presets.any { it.category == "Energizing" })
    assertTrue("Should have pleasant tones", presets.any { it.category == "Pleasant" })
    val sunrise = ToneGenerator.getPreset("SUNRISE")
    assertEquals("Sunrise Harmony", sunrise.name)
  }

  @Test
  fun `test gemini sleep advisor generates science-based suggestions`() = runBlocking {
    val advice = GeminiSleepAdvisor.getSleepCycleAdvice(
      userName = "Alex",
      targetWakeHour = 7,
      targetWakeMinute = 0,
      sleepChallenge = "Eliminate morning grogginess & sleep inertia"
    )
    assertNotNull(advice)
    assertTrue("Should have non-empty cycle analysis", advice.cycleAnalysis.isNotBlank())
    assertTrue("Should contain suggestions", advice.suggestions.isNotEmpty())
    assertTrue("Should contain 90-min cycle optimal window", advice.optimalBedtimeWindow.isNotBlank())
  }

  @Test
  fun `test alarm entity with custom sounds and voice memo`() {
    val alarm = AlarmEntity(
      hour = 6,
      minute = 45,
      label = "Flight to NYC",
      isSmartAlarm = true,
      smartWindowMinutes = 20,
      customSoundUri = "/data/user/0/com.example/files/custom_sounds/alarm.mp3",
      customSoundName = "Chopin Nocturne.mp3",
      audioMessageUri = "/data/user/0/com.example/files/audio_messages/memo.m4a",
      displayMessage = "Pack passport and boarding pass!"
    )
    assertTrue(alarm.isSmartAlarm)
    assertEquals(20, alarm.smartWindowMinutes)
    assertEquals("Chopin Nocturne.mp3", alarm.customSoundName)
    assertEquals("Pack passport and boarding pass!", alarm.displayMessage)
  }

  @Test
  fun `test circadian theme profiles and persistence`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = UserProfileRepository(context)

    // Verify all 5 themes exist
    val themes = com.example.ui.theme.CircadianThemeId.entries
    assertEquals(5, themes.size)

    val oled = com.example.ui.theme.CircadianThemeId.OLED_DEEP_DARK
    val amber = com.example.ui.theme.CircadianThemeId.WARM_AMBER_RED_SHIFT
    val sage = com.example.ui.theme.CircadianThemeId.MUTED_SAGE_GREEN
    val blue = com.example.ui.theme.CircadianThemeId.SOFT_DUSTY_BLUE
    val earth = com.example.ui.theme.CircadianThemeId.WARM_DESATURATED_EARTH

    assertTrue(oled.scientificRationale.contains("OLED") || oled.scientificRationale.contains("fatigue"))
    assertTrue(amber.scientificRationale.contains("melatonin") || amber.scientificRationale.contains("wavelengths"))
    assertTrue(sage.scientificRationale.contains("Green") || sage.scientificRationale.contains("eye"))
    assertTrue(blue.scientificRationale.contains("blue") || blue.scientificRationale.contains("calming"))
    assertTrue(earth.scientificRationale.contains("contrast") || earth.scientificRationale.contains("strain"))

    // Test persistence of selected circadian theme
    repo.updateTheme(amber.name)
    assertEquals(amber.name, repo.getProfile().circadianThemeId)

    repo.updateTheme(sage.name)
    assertEquals(sage.name, repo.getProfile().circadianThemeId)

    // Test palette creation
    val sagePalette = com.example.ui.theme.createCircadianPalette(sage)
    assertNotNull(sagePalette)
    assertNotNull(sagePalette.background)
    assertNotNull(sagePalette.primary)
  }

  @Test
  fun `test lucid wake logo and launcher drawables inflate successfully`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val logoDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_lucid_wake_logo)
    assertNotNull(logoDrawable)

    val fgDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
    assertNotNull(fgDrawable)

    val bgDrawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.ic_launcher_background)
    assertNotNull(bgDrawable)
  }

  @Test
  fun `test theme unlock repository 24-hour expiration evaluation`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.ThemeUnlockRepository(context)

    // Save timestamp for theme unlock (now)
    val now = System.currentTimeMillis()
    repo.saveUnlockTimestamp("MUTED_SAGE_GREEN", now)

    val isUnlocked = repo.isThemeUnlocked("MUTED_SAGE_GREEN").first()
    assertTrue("Newly unlocked theme should be unlocked", isUnlocked)

    // Save expired timestamp (25 hours ago)
    val twentyFiveHoursAgo = now - (25L * 60L * 60L * 1000L)
    repo.saveUnlockTimestamp("MUTED_SAGE_GREEN", twentyFiveHoursAgo)

    val isExpired = repo.isThemeUnlocked("MUTED_SAGE_GREEN").first()
    assertFalse("Theme unlock older than 24 hours should be expired", isExpired)
  }

  @Test
  fun `test theme viewmodel official admob test ad unit id`() {
    assertEquals("ca-app-pub-3940256099942544/5224354917", com.example.ui.ThemeViewModel.REWARDED_AD_UNIT_ID)
  }
}

