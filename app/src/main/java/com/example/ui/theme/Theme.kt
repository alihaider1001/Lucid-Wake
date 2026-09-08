package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Extended Color Palette providing custom surface and contrast values
 * corresponding to the selected circadian rhythm theme profile.
 */
data class CircadianPalette(
  val themeId: CircadianThemeId,
  val primary: Color,
  val onPrimary: Color,
  val primaryContainer: Color,
  val secondary: Color,
  val onSecondary: Color,
  val background: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val card: Color,
  val border: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val accent: Color
)

val LocalCircadianPalette = staticCompositionLocalOf {
  createCircadianPalette(CircadianThemeId.OLED_DEEP_DARK)
}

fun createCircadianPalette(themeId: CircadianThemeId): CircadianPalette {
  return when (themeId) {
    // 1. OLED Deep Dark with Yellow Accents
    // Research into negative polarity displays shows yellow text on pure black causes the lowest visual fatigue
    CircadianThemeId.OLED_DEEP_DARK -> CircadianPalette(
      themeId = themeId,
      primary = Color(0xFFFFD54F),        // Warm yellow
      onPrimary = Color(0xFF1E1400),
      primaryContainer = Color(0xFF332A00),
      secondary = Color(0xFFFFE082),      // Soft golden yellow
      onSecondary = Color(0xFF241A00),
      background = Color(0xFF000000),     // True OLED 000000
      surface = Color(0xFF0D0D0D),
      surfaceVariant = Color(0xFF171717),
      card = Color(0xFF121212),
      border = Color(0xFF2B281E),
      textPrimary = Color(0xFFFFF9E6),    // Pale warm yellow-white
      textSecondary = Color(0xFFD4C89E),  // Desaturated yellow-grey
      accent = Color(0xFFFFC107)
    )

    // 2. Warm Amber / Red Shift
    // Warm hues like red and orange do not suppress pineal melatonin production, blocking blue wavelengths
    CircadianThemeId.WARM_AMBER_RED_SHIFT -> CircadianPalette(
      themeId = themeId,
      primary = Color(0xFFFF7043),        // Warm amber-red
      onPrimary = Color(0xFF370B00),
      primaryContainer = Color(0xFF4A180C),
      secondary = Color(0xFFFF8A65),      // Soft coral-amber
      onSecondary = Color(0xFF2D0E07),
      background = Color(0xFF120705),     // Deep nocturnal red-black
      surface = Color(0xFF1E0E0B),
      surfaceVariant = Color(0xFF2C1612),
      card = Color(0xFF23110E),
      border = Color(0xFF47221B),
      textPrimary = Color(0xFFFFEBE6),    // Soft warm tint
      textSecondary = Color(0xFFC7988E),  // Muted terracotta text
      accent = Color(0xFFFF5722)
    )

    // 3. Muted Sage Green
    // Center of visible spectrum requiring minimal ocular strain; soothes nervous system
    CircadianThemeId.MUTED_SAGE_GREEN -> CircadianPalette(
      themeId = themeId,
      primary = Color(0xFF81C784),        // Calming sage green
      onPrimary = Color(0xFF06280B),
      primaryContainer = Color(0xFF1B381F),
      secondary = Color(0xFFA5D6A7),      // Gentle mint
      onSecondary = Color(0xFF0B240F),
      background = Color(0xFF09120B),     // Deep forest night
      surface = Color(0xFF121F15),
      surfaceVariant = Color(0xFF1C2D20),
      card = Color(0xFF16251A),
      border = Color(0xFF2A422F),
      textPrimary = Color(0xFFE8F5E9),    // Soft sage white
      textSecondary = Color(0xFFA5B8A8),  // Muted foliage grey
      accent = Color(0xFF66BB6A)
    )

    // 4. Soft Dusty Blue
    // Gentle greyed blues reduce heart rate and lower sympathetic nervous stimulation
    CircadianThemeId.SOFT_DUSTY_BLUE -> CircadianPalette(
      themeId = themeId,
      primary = Color(0xFF90CAF9),        // Gentle steel-dust blue
      onPrimary = Color(0xFF072138),
      primaryContainer = Color(0xFF142F4B),
      secondary = Color(0xFFB0BEC5),      // Soft slate-grey
      onSecondary = Color(0xFF15222E),
      background = Color(0xFF0A1019),     // Midnight navy
      surface = Color(0xFF111A26),
      surfaceVariant = Color(0xFF1B283A),
      card = Color(0xFF152030),
      border = Color(0xFF253952),
      textPrimary = Color(0xFFE3F2FD),    // Soft sky tint
      textSecondary = Color(0xFF9FB2C4),  // Dusty denim
      accent = Color(0xFF64B5F6)
    )

    // 5. Warm Desaturated Earth (Sepia/Terracotta)
    // Low saturation and moderate brightness like clay and sand lower visual noise
    CircadianThemeId.WARM_DESATURATED_EARTH -> CircadianPalette(
      themeId = themeId,
      primary = Color(0xFFD7A174),        // Muted terracotta/sand
      onPrimary = Color(0xFF2E1B0D),
      primaryContainer = Color(0xFF452B17),
      secondary = Color(0xFFE0BB95),      // Soft sepia sand
      onSecondary = Color(0xFF291A0E),
      background = Color(0xFF120E0A),     // Deep umber dark
      surface = Color(0xFF1E1712),
      surfaceVariant = Color(0xFF2D231B),
      card = Color(0xFF241C15),
      border = Color(0xFF453629),
      textPrimary = Color(0xFFF7EFE8),    // Soft cream
      textSecondary = Color(0xFFC7B3A3),  // Desaturated clay
      accent = Color(0xFFC67D4B)
    )
  }
}

fun CircadianPalette.toMaterialColorScheme(): ColorScheme {
  return darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = primary,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = surfaceVariant,
    onSecondaryContainer = textPrimary,
    tertiary = accent,
    onTertiary = onPrimary,
    background = background,
    onBackground = textPrimary,
    surface = surface,
    onSurface = textPrimary,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = textSecondary,
    outline = border
  )
}

@Composable
fun MyApplicationTheme(
  themeId: CircadianThemeId = CircadianThemeId.OLED_DEEP_DARK,
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val palette = createCircadianPalette(themeId)
  val colorScheme = palette.toMaterialColorScheme()

  CompositionLocalProvider(LocalCircadianPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
