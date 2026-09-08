package com.example.mission

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.random.Random

/**
 * Wake-Up Mission Architecture for Dismissal Tasks
 * Designed to eliminate accidental alarm dismissal during sleep inertia.
 */
enum class MissionType(
  val id: String,
  val displayName: String,
  val subtitle: String,
  val icon: ImageVector
) {
  NONE("NONE", "Simple Dismiss", "Standard one-tap dismiss button", Icons.Default.NotificationsActive),
  MATH("MATH", "Math Mission", "Solve arithmetic equations to awaken cognitive brain", Icons.Default.Calculate),
  BARCODE("BARCODE", "Barcode / QR", "Force getting out of bed to scan bathroom barcode", Icons.Default.QrCodeScanner),
  SHAKE("SHAKE", "Shake Mission", "Vigorously shake phone to stimulate motor cortex", Icons.Default.ScreenRotation),
  AFFIRMATION("AFFIRMATION", "Affirmation", "Type positive mindset quote without errors", Icons.Default.SelfImprovement);

  companion object {
    fun fromId(id: String): MissionType {
      return entries.find { it.id.equals(id, ignoreCase = true) } ?: NONE
    }
  }
}

data class MathProblem(
  val text: String,
  val answer: Int
)

object MathProblemGenerator {
  fun generate(difficulty: String = "NORMAL"): MathProblem {
    return when (difficulty.uppercase()) {
      "EASY" -> {
        val a = Random.nextInt(12, 49)
        val b = Random.nextInt(11, 39)
        MathProblem("$a + $b", a + b)
      }
      "HARD" -> {
        val a = Random.nextInt(6, 14)
        val b = Random.nextInt(4, 9)
        val c = Random.nextInt(15, 45)
        MathProblem("($a × $b) + $c", (a * b) + c)
      }
      else -> { // NORMAL
        val a = Random.nextInt(25, 75)
        val b = Random.nextInt(18, 55)
        MathProblem("$a + $b", a + b)
      }
    }
  }
}

object AffirmationProvider {
  private val affirmations = listOf(
    "I am energized, focused, and ready for today.",
    "Today is a new opportunity to make meaningful progress.",
    "My mind is clear, my purpose is sharp, and I am awake.",
    "I greet this morning with gratitude, strength, and confidence.",
    "Every step I take today brings me closer to my goals."
  )

  fun getRandomAffirmation(): String {
    return affirmations.random()
  }
}
