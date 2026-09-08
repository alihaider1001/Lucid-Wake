package com.example.alarm

import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

object SmartAlarmManager {
  const val SLEEP_CYCLE_MINUTES = 90
  const val AVERAGE_ONSET_LATENCY_MINUTES = 14

  data class SleepCycleOption(
    val cycles: Int,
    val totalSleepHours: Double,
    val bedtimeHour: Int,
    val bedtimeMinute: Int,
    val formattedBedtime: String,
    val qualityLabel: String, // "Optimal (7.5 hrs)", "Maximum Recovery (9 hrs)", etc.
    val isRecommended: Boolean = false
  )

  /**
   * Calculates ideal bedtimes to wake up refreshed at [targetHour]:[targetMinute]
   * by completing whole 90-minute cycles to avoid deep sleep inertia.
   */
  fun calculateBedtimesForWakeUp(targetHour: Int, targetMinute: Int): List<SleepCycleOption> {
    val results = mutableListOf<SleepCycleOption>()
    val cycleCounts = listOf(6, 5, 4, 3) // 9h, 7.5h, 6h, 4.5h

    for (cycles in cycleCounts) {
      val sleepDurationMinutes = (cycles * SLEEP_CYCLE_MINUTES) + AVERAGE_ONSET_LATENCY_MINUTES
      val totalHours = (cycles * SLEEP_CYCLE_MINUTES) / 60.0

      val targetCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, targetHour)
        set(Calendar.MINUTE, targetMinute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }

      targetCal.add(Calendar.MINUTE, -sleepDurationMinutes)

      val bedHour = targetCal.get(Calendar.HOUR_OF_DAY)
      val bedMin = targetCal.get(Calendar.MINUTE)

      val hour12 = if (bedHour % 12 == 0) 12 else bedHour % 12
      val amPm = if (bedHour < 12) "AM" else "PM"
      val formatted = String.format(Locale.US, "%d:%02d %s", hour12, bedMin, amPm)

      val qualityLabel = when (cycles) {
        6 -> "Maximum Recovery (9.0 hrs)"
        5 -> "Optimal Balance (7.5 hrs)"
        4 -> "Power Rest (6.0 hrs)"
        else -> "Short Energy (4.5 hrs)"
      }

      results.add(
        SleepCycleOption(
          cycles = cycles,
          totalSleepHours = totalHours,
          bedtimeHour = bedHour,
          bedtimeMinute = bedMin,
          formattedBedtime = formatted,
          qualityLabel = qualityLabel,
          isRecommended = (cycles == 5)
        )
      )
    }

    return results
  }

  /**
   * Finds the optimal moment within [targetTime - windowMinutes, targetTime]
   * aligned with 90-minute cycle boundaries from estimated bedtime.
   */
  fun calculateOptimalWakeMoment(
    targetTimeMillis: Long,
    windowMinutes: Int,
    estimatedBedtimeMillis: Long = targetTimeMillis - (7 * 60 + 45) * 60 * 1000L
  ): Long {
    val windowStart = targetTimeMillis - (windowMinutes * 60 * 1000L)
    val sleepDuration = targetTimeMillis - estimatedBedtimeMillis - (AVERAGE_ONSET_LATENCY_MINUTES * 60 * 1000L)

    val cycleMs = SLEEP_CYCLE_MINUTES * 60 * 1000L
    val completedCycles = (sleepDuration / cycleMs).toInt()

    val nearestCycleEnd = estimatedBedtimeMillis + (AVERAGE_ONSET_LATENCY_MINUTES * 60 * 1000L) + (completedCycles * cycleMs)

    return if (nearestCycleEnd in windowStart..targetTimeMillis) {
      nearestCycleEnd
    } else {
      // If cycle doesn't land strictly inside window, pick 15 minutes before target for gentle wake
      (targetTimeMillis - (15 * 60 * 1000L)).coerceAtLeast(windowStart)
    }
  }

  fun formatWindowRange(hour: Int, minute: Int, windowMinutes: Int): String {
    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
    }
    val targetHour12 = if (hour % 12 == 0) 12 else hour % 12
    val targetAmPm = if (hour < 12) "AM" else "PM"
    val targetStr = String.format(Locale.US, "%d:%02d %s", targetHour12, minute, targetAmPm)

    cal.add(Calendar.MINUTE, -windowMinutes)
    val startHour = cal.get(Calendar.HOUR_OF_DAY)
    val startMin = cal.get(Calendar.MINUTE)
    val startHour12 = if (startHour % 12 == 0) 12 else startHour % 12
    val startAmPm = if (startHour < 12) "AM" else "PM"
    val startStr = String.format(Locale.US, "%d:%02d %s", startHour12, startMin, startAmPm)

    return "$startStr – $targetStr"
  }
}
