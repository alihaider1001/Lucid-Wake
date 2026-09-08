package com.example.persona

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PersonaCoach
import com.example.ui.theme.PersonaExecutive
import com.example.ui.theme.PersonaFriend
import com.example.ui.theme.PersonaStoic
import com.example.ui.theme.PersonaZen
import com.example.ui.theme.SunriseOrange

data class WakeUpPersona(
  val id: String,
  val name: String,
  val tagline: String,
  val defaultScript: String,
  val color: Color,
  val iconEmoji: String,
)

object PersonaPresets {
  val ALL = listOf(
    WakeUpPersona(
      id = "COACH",
      name = "High-Energy Coach",
      tagline = "Electrifying, unstoppable morning drive",
      defaultScript = "Wake up {name}! It is {time} on {day}. No excuses, no delays! Today your mission is {goal}. Get on your feet and conquer!",
      color = PersonaCoach,
      iconEmoji = "⚡"
    ),
    WakeUpPersona(
      id = "ZEN",
      name = "Zen Mind Guide",
      tagline = "Peaceful, serene breathing awakening",
      defaultScript = "Good morning {name}. Awaken gently with the calm of this {day}. Take a deep, soothing breath. With quiet presence, embrace your path: {goal}.",
      color = PersonaZen,
      iconEmoji = "🧘"
    ),
    WakeUpPersona(
      id = "EXECUTIVE",
      name = "Executive Strategist",
      tagline = "Sharp, focused high-leverage mindset",
      defaultScript = "Good morning {name}. The time is {time}. High performers capitalize on the morning hours. Your primary objective: {goal}. Let us execute.",
      color = PersonaExecutive,
      iconEmoji = "💼"
    ),
    WakeUpPersona(
      id = "FRIEND",
      name = "Cheerful Best Friend",
      tagline = "Warm, encouraging, positive sunshine",
      defaultScript = "Hey {name}, rise and shine! Happy {day}! The coffee is calling and today has so much in store. Remember your goal: {goal}. You've got this!",
      color = PersonaFriend,
      iconEmoji = "☕"
    ),
    WakeUpPersona(
      id = "STOIC",
      name = "Stoic Sage",
      tagline = "Timeless philosophy on morning purpose",
      defaultScript = "When you arise in the morning {name}, consider what a rare privilege it is to breathe, to think, and to act. Greet this {day} with dignity and remember: {goal}.",
      color = PersonaStoic,
      iconEmoji = "🏛️"
    ),
    WakeUpPersona(
      id = "CUSTOM",
      name = "Custom Script",
      tagline = "Personalize your exact voice greeting",
      defaultScript = "Good morning {name}! It's {time}. Let's make today count and achieve: {goal}!",
      color = SunriseOrange,
      iconEmoji = "✍️"
    ),
  )

  fun getById(id: String): WakeUpPersona {
    return ALL.find { it.id.equals(id, ignoreCase = true) } ?: ALL.first()
  }
}
