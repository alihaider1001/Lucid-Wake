package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Scientifically backed color profiles designed to minimize eye strain and protect
 * circadian rhythm during evening/bedtime interaction and morning wake-up.
 */
enum class CircadianThemeId(
  val displayName: String,
  val subtitle: String,
  val scientificRationale: String,
  val previewPrimary: Color,
  val previewBackground: Color,
  val previewAccent: Color,
  val isPremium: Boolean = false
) {
  OLED_DEEP_DARK(
    displayName = "OLED Deep Dark",
    subtitle = "Yellow Accents & Pure Black",
    scientificRationale = "Negative polarity displays with yellow text on pure black cause the lowest visual fatigue in dim light while turning off OLED pixels to save battery.",
    previewPrimary = Color(0xFFFFD54F),     // Soft warm yellow
    previewBackground = Color(0xFF000000),  // True OLED black #000000
    previewAccent = Color(0xFFFFE082),
    isPremium = false
  ),

  WARM_AMBER_RED_SHIFT(
    displayName = "Warm Amber / Red Shift",
    subtitle = "Circadian Melatonin Shield",
    scientificRationale = "Warm red and amber light wavelengths avoid suppressing pineal melatonin production, blocking sleep-disrupting blue light before bedtime.",
    previewPrimary = Color(0xFFFF5722),     // Red-orange hue
    previewBackground = Color(0xFF140805),  // Deep red-tinted dark
    previewAccent = Color(0xFFFF8A65),
    isPremium = false
  ),

  MUTED_SAGE_GREEN(
    displayName = "Muted Sage Green",
    subtitle = "Low Neurological Strain",
    scientificRationale = "Green sits at the center of the visible spectrum requiring minimal ocular focusing effort, reducing visual stress and soothing the nervous system.",
    previewPrimary = Color(0xFF81C784),     // Soothing sage
    previewBackground = Color(0xFF0C140E),  // Deep spruce dark
    previewAccent = Color(0xFFA5D6A7),
    isPremium = true
  ),

  SOFT_DUSTY_BLUE(
    displayName = "Soft Dusty Blue",
    subtitle = "Parasympathetic Relaxation",
    scientificRationale = "Unlike high-energy blue spikes, desaturated greyed blues lower heart rate and sympathetic arousal, inducing physiological tranquility.",
    previewPrimary = Color(0xFF90CAF9),     // Muted steel-sky blue
    previewBackground = Color(0xFF0B111A),  // Deep navy twilight
    previewAccent = Color(0xFFB0BEC5),
    isPremium = true
  ),

  WARM_DESATURATED_EARTH(
    displayName = "Warm Earth (Sepia/Terracotta)",
    subtitle = "Low-Saturation Comfort",
    scientificRationale = "Low-saturation clay, sand, and muted terracotta reduce visual contrast noise and eliminate optical stimulation before sleep.",
    previewPrimary = Color(0xFFD7A174),     // Terracotta sand
    previewBackground = Color(0xFF15100B),  // Deep umber earth
    previewAccent = Color(0xFFE0BB95),
    isPremium = true
  );

  companion object {
    fun fromId(id: String?): CircadianThemeId {
      return entries.find { it.name.equals(id, ignoreCase = true) } ?: OLED_DEEP_DARK
    }
  }
}
