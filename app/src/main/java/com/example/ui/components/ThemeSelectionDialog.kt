package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ThemeViewModel
import com.example.ui.theme.CircadianPalette
import com.example.ui.theme.CircadianThemeId
import com.example.ui.theme.LocalCircadianPalette
import com.example.ui.theme.createCircadianPalette

/**
 * Safely resolves the nearest Activity from the Compose Context.
 */
private fun Context.findActivity(): Activity? {
  var currentContext = this
  while (currentContext is ContextWrapper) {
    if (currentContext is Activity) {
      return currentContext
    }
    currentContext = currentContext.baseContext
  }
  return null
}

@Composable
fun ThemeSelectionDialog(
  currentThemeId: String,
  onDismissRequest: () -> Unit,
  onSelectTheme: (String) -> Unit,
  themeViewModel: ThemeViewModel = viewModel()
) {
  val activePalette = LocalCircadianPalette.current
  val context = LocalContext.current
  val activity = remember(context) { context.findActivity() }

  val isPremiumUnlocked by themeViewModel.isPremiumUnlocked.collectAsStateWithLifecycle()
  val isAdLoaded by themeViewModel.isAdLoaded.collectAsStateWithLifecycle()
  val unlockPrompt by themeViewModel.unlockPrompt.collectAsStateWithLifecycle()

  var selectedId by remember { mutableStateOf(currentThemeId) }
  var expandedRationaleId by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = onDismissRequest) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = activePalette.surface),
      border = androidx.compose.foundation.BorderStroke(1.dp, activePalette.border),
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("theme_selection_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(36.dp)
                .background(activePalette.primaryContainer, CircleShape)
            ) {
              Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = activePalette.primary,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Circadian Themes",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = activePalette.textPrimary
              )
              Text(
                text = if (isPremiumUnlocked) "✨ 24h Premium Unlocked" else "Scientifically Backed Sleep & Wake",
                fontSize = 11.sp,
                color = if (isPremiumUnlocked) Color(0xFF81C784) else activePalette.textSecondary,
                fontWeight = FontWeight.Medium
              )
            }
          }

          IconButton(onClick = onDismissRequest) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = activePalette.textSecondary)
          }
        }

        // Scientific Intro Banner
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = activePalette.card),
          border = androidx.compose.foundation.BorderStroke(1.dp, activePalette.border.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
          ) {
            Icon(
              imageVector = Icons.Default.Science,
              contentDescription = null,
              tint = activePalette.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Color wavelengths directly regulate melatonin synthesis and neurological arousal. Select an evidence-based profile to minimize nighttime eye strain and preserve circadian rest.",
              fontSize = 11.sp,
              color = activePalette.textSecondary,
              lineHeight = 15.sp
            )
          }
        }

        // List of 5 Scientifically Backed Profiles
        CircadianThemeId.entries.forEach { theme ->
          val isSelected = selectedId.equals(theme.name, ignoreCase = true)
          val isLocked = theme.isPremium && !isPremiumUnlocked
          val previewPalette = remember(theme) { createCircadianPalette(theme) }
          val isRationaleExpanded = expandedRationaleId == theme.name

          ThemeProfileCard(
            theme = theme,
            previewPalette = previewPalette,
            isSelected = isSelected,
            isLocked = isLocked,
            isRationaleExpanded = isRationaleExpanded,
            onSelect = {
              if (isLocked) {
                themeViewModel.requestThemeSelection(
                  themeId = theme.name,
                  themeName = theme.displayName,
                  isPremium = true
                ) {
                  selectedId = theme.name
                  onSelectTheme(theme.name)
                }
              } else {
                selectedId = theme.name
                onSelectTheme(theme.name)
              }
            },
            onToggleRationale = {
              expandedRationaleId = if (isRationaleExpanded) null else theme.name
            }
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Done button
        Button(
          onClick = {
            onSelectTheme(selectedId)
            onDismissRequest()
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = activePalette.primary,
            contentColor = activePalette.onPrimary
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("apply_theme_button")
        ) {
          Text("Apply Theme", fontWeight = FontWeight.Bold)
        }
      }
    }
  }

  // Premium Unlock Dialog via AdMob Rewarded Video
  unlockPrompt?.let { prompt ->
    PremiumUnlockDialog(
      isAdLoaded = isAdLoaded,
      themeNameToUnlock = prompt.themeName,
      onWatchAdClick = {
        activity?.let { act ->
          themeViewModel.showRewardedAd(act) {
            selectedId = prompt.themeId
            onSelectTheme(prompt.themeId)
          }
        }
      },
      onDismiss = {
        themeViewModel.dismissUnlockPrompt()
      }
    )
  }
}

@Composable
fun ThemeProfileCard(
  theme: CircadianThemeId,
  previewPalette: CircadianPalette,
  isSelected: Boolean,
  isLocked: Boolean = false,
  isRationaleExpanded: Boolean,
  onSelect: () -> Unit,
  onToggleRationale: () -> Unit
) {
  val currentPalette = LocalCircadianPalette.current

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) previewPalette.surface else currentPalette.card
    ),
    border = androidx.compose.foundation.BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) previewPalette.primary else currentPalette.border
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onSelect() }
      .testTag("theme_card_${theme.name.lowercase()}")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Left details & color badges
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          // Visual Color Palette Swatches Preview
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(previewPalette.background)
              .border(1.5.dp, previewPalette.border, CircleShape)
              .padding(4.dp),
            contentAlignment = Alignment.Center
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(2.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(previewPalette.primary)
              )
              Box(
                modifier = Modifier
                  .size(9.dp)
                  .clip(CircleShape)
                  .background(previewPalette.secondary)
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = theme.displayName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) previewPalette.textPrimary else currentPalette.textPrimary
              )
              if (isLocked) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF261D0A))
                    .border(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                  Text(
                    text = "REWARDED",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF59E0B)
                  )
                }
              }
            }
            Text(
              text = theme.subtitle,
              fontSize = 11.sp,
              color = if (isSelected) previewPalette.primary else currentPalette.textSecondary,
              fontWeight = FontWeight.Medium
            )
          }
        }

        // Selection Indicator / Radio Circle or Lock Icon
        if (isLocked) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(Color(0xFF1E170A))
              .border(1.2.dp, Color(0xFFF59E0B), CircleShape)
          ) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = "Locked theme",
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(14.dp)
            )
          }
        } else {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(
                if (isSelected) previewPalette.primary else Color.Transparent
              )
              .border(
                width = 1.5.dp,
                color = if (isSelected) previewPalette.primary else currentPalette.border,
                shape = CircleShape
              )
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = previewPalette.onPrimary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // UI Mini Live Preview Bar
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(previewPalette.background)
          .border(1.dp, previewPalette.border, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(previewPalette.primary)
            )
            Text(
              text = "07:00 AM",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = previewPalette.primary
            )
            Text(
              text = "• Alarm Sample",
              fontSize = 10.sp,
              color = previewPalette.textSecondary
            )
          }

          Text(
            text = "Light Safe",
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = previewPalette.secondary,
            modifier = Modifier
              .background(previewPalette.surfaceVariant, RoundedCornerShape(4.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Scientific Rationale Toggle / Description
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(6.dp))
          .clickable { onToggleRationale() }
          .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = if (isSelected) previewPalette.primary else currentPalette.textSecondary,
          modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isRationaleExpanded) "Hide Scientific Research" else "View Research Evidence",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (isSelected) previewPalette.primary else currentPalette.textSecondary
        )
      }

      AnimatedVisibility(
        visible = isRationaleExpanded || isSelected,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
      ) {
        Column(modifier = Modifier.padding(top = 6.dp)) {
          Text(
            text = theme.scientificRationale,
            fontSize = 11.sp,
            color = if (isSelected) previewPalette.textSecondary else currentPalette.textSecondary,
            lineHeight = 15.sp,
            modifier = Modifier
              .background(
                if (isSelected) previewPalette.surfaceVariant.copy(alpha = 0.6f) else currentPalette.surfaceVariant.copy(alpha = 0.4f),
                RoundedCornerShape(8.dp)
              )
              .padding(8.dp)
          )
        }
      }
    }
  }
}
