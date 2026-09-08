package com.example.ai

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiSleepAdvisor {
  private const val MODEL_NAME = "gemini-3.5-flash"
  private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

  private val okHttpClient = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  data class SleepAdviceResult(
    val summary: String,
    val cycleAnalysis: String,
    val suggestions: List<String>,
    val optimalBedtimeWindow: String,
    val isAiGenerated: Boolean = true
  )

  suspend fun getSleepCycleAdvice(
    userName: String,
    targetWakeHour: Int,
    targetWakeMinute: Int,
    sleepChallenge: String,
    currentBedtimeHour: Int = 23,
    currentBedtimeMinute: Int = 30
  ): SleepAdviceResult = withContext(Dispatchers.IO) {
    val apiKey = try {
      BuildConfig.GEMINI_API_KEY
    } catch (_: Exception) {
      ""
    }

    val wakeTimeStr = formatTime(targetWakeHour, targetWakeMinute)
    val bedTimeStr = formatTime(currentBedtimeHour, currentBedtimeMinute)

    // Check if valid API key is present
    if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
      try {
        val prompt = """
          You are the Lucid Wake AI Sleep Wellness Advisor, an expert sleep scientist and circadian rhythm coach analyzing a sleep cycle for $userName in the Lucid Wake system.
          Wake-Up Alarm Time: $wakeTimeStr
          Current Bedtime: $bedTimeStr
          User's Primary Sleep Concern: $sleepChallenge

          Provide:
          1. A concise explanation of their 90-minute ultradian sleep cycle (how Light N1/N2, Deep Slow-Wave N3, and REM transition to wakefulness without sleep inertia through Lucid Wake's smart timing).
          2. 3 to 4 actionable, science-based sleep hygiene tips tailored to their wake-up alarm and concern.
          3. The exact ideal bedtime window in Lucid Wake to wake up at the end of a complete sleep cycle.

          Return your response as a valid JSON object with the following schema:
          {
            "summary": "1-2 sentences summarizing their circadian rhythm profile with Lucid Wake",
            "cycleAnalysis": "Detailed 2-3 sentence explanation of sleep cycles and eliminating morning grogginess using Lucid Wake",
            "suggestions": ["tip 1", "tip 2", "tip 3", "tip 4"],
            "optimalBedtimeWindow": "e.g. 10:45 PM - 11:15 PM (5 complete 90-min cycles)"
          }
          IMPORTANT: Return only raw JSON without markdown code fences.
        """.trimIndent()

        val requestJson = JSONObject().apply {
          val contents = JSONArray().apply {
            put(JSONObject().apply {
              put("parts", JSONArray().apply {
                put(JSONObject().apply {
                  put("text", prompt)
                })
              })
            })
          }
          put("contents", contents)
          put("generationConfig", JSONObject().apply {
            put("temperature", 0.7)
            put("responseMimeType", "application/json")
          })
        }

        val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
          .url("$BASE_URL?key=$apiKey")
          .post(requestBody)
          .build()

        val response = okHttpClient.newCall(request).execute()
        val responseBodyString = response.body?.string()

        if (response.isSuccessful && !responseBodyString.isNullOrBlank()) {
          val json = JSONObject(responseBodyString)
          val candidates = json.optJSONArray("candidates")
          val firstCandidate = candidates?.optJSONObject(0)
          val content = firstCandidate?.optJSONObject("content")
          val parts = content?.optJSONArray("parts")
          val text = parts?.optJSONObject(0)?.optString("text")

          if (!text.isNullOrBlank()) {
            val cleaned = text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val parsedObj = JSONObject(cleaned)

            val summary = parsedObj.optString("summary", "Your sleep cycle aligns with a 90-minute circadian cadence.")
            val cycleAnalysis = parsedObj.optString("cycleAnalysis", "Waking up at the completion of a 90-minute cycle avoids slow-wave deep sleep inertia.")
            val suggestionsArray = parsedObj.optJSONArray("suggestions")
            val suggestionsList = mutableListOf<String>()
            if (suggestionsArray != null) {
              for (i in 0 until suggestionsArray.length()) {
                suggestionsList.add(suggestionsArray.getString(i))
              }
            }
            val optimalWindow = parsedObj.optString("optimalBedtimeWindow", "11:15 PM (5 full cycles)")

            return@withContext SleepAdviceResult(
              summary = summary,
              cycleAnalysis = cycleAnalysis,
              suggestions = if (suggestionsList.isNotEmpty()) suggestionsList else getDefaultSuggestions(sleepChallenge),
              optimalBedtimeWindow = optimalWindow,
              isAiGenerated = true
            )
          }
        }
      } catch (e: Exception) {
        Log.w("GeminiSleepAdvisor", "Gemini API call failed, falling back to local sleep science engine", e)
      }
    }

    // Fallback science-based sleep advisor
    generateLocalScienceAdvice(userName, targetWakeHour, targetWakeMinute, sleepChallenge)
  }

  private fun generateLocalScienceAdvice(
    userName: String,
    wakeHour: Int,
    wakeMinute: Int,
    challenge: String
  ): SleepAdviceResult {
    val wakeStr = formatTime(wakeHour, wakeMinute)
    val optimalBedHour = if (wakeHour >= 8) wakeHour - 8 else (24 + wakeHour) - 8
    val optimalBedStr = formatTime(optimalBedHour, wakeMinute)

    val summary = "Lucid Wake Analysis: Based on your $wakeStr alarm, human sleep cycles run in ~90-minute rhythmic waves (Light -> Deep NREM -> REM). Waking at the boundary of a cycle prevents sleep inertia."
    val cycleAnalysis = "When an alarm rings during deep Stage 3 (Slow-Wave) sleep, your prefrontal cortex suffers from severe sleep inertia lasting up to 45 minutes. Lucid Wake's 30-minute Smart Wake Window and bedtime calculations guide you to wake during Light Sleep with high alertness and dopamine."

    val suggestions = getDefaultSuggestions(challenge)

    return SleepAdviceResult(
      summary = summary,
      cycleAnalysis = cycleAnalysis,
      suggestions = suggestions,
      optimalBedtimeWindow = "$optimalBedStr - 15 min buffer (5 complete 90-min cycles in Lucid Wake)",
      isAiGenerated = false
    )
  }

  private fun getDefaultSuggestions(challenge: String): List<String> {
    return when {
      challenge.contains("inertia", ignoreCase = true) || challenge.contains("grogginess", ignoreCase = true) -> listOf(
        "Activate the Smart Alarm 30-minute window so you are awakened while shifting through light sleep instead of deep slow-wave sleep.",
        "Get direct natural sunlight or 10,000 lux bright light within 10 minutes of waking to trigger cortisol release and halt melatonin synthesis.",
        "Drink 16oz of room-temperature water upon waking to reverse overnight mild dehydration, a leading cause of morning fatigue.",
        "Avoid hitting snooze repeatedly; fragmented 5-10 minute sleep restarts sleep cycles and deepens brain fog."
      )
      challenge.contains("falling asleep", ignoreCase = true) || challenge.contains("insomnia", ignoreCase = true) -> listOf(
        "Dim overhead ambient lighting 60 minutes before bed to stimulate your brain's natural pineal melatonin release.",
        "Keep your sleeping room temperature between 65°F–68°F (18°C–20°C); your core body temperature must drop 1–2°F to initiate sleep.",
        "Cut caffeine intake at least 8 to 10 hours before your scheduled bedtime to clear adenosine receptor blockage.",
        "Practice a 4-7-8 deep diaphragmatic breathing exercise for 3 minutes to activate the parasympathetic nervous system."
      )
      else -> listOf(
        "Anchor your wake-up time consistently within 30 minutes on both weekdays and weekends to stabilize your circadian pacemaker (SCN).",
        "Target 5 complete 90-minute cycles (7.5 hours total sleep) plus 15 minutes of sleep onset latency.",
        "Enable the Smart Wake Window to wake during light sleep phases and start your day energized.",
        "Listen to your personalized wake-up voice greeting to mentally engage your goals before getting out of bed."
      )
    }
  }

  private fun formatTime(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val amPm = if (hour < 12) "AM" else "PM"
    return String.format(java.util.Locale.US, "%d:%02d %s", h12, minute, amPm)
  }
}
