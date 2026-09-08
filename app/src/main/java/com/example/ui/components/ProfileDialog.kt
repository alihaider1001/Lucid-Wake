package com.example.ui.components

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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.UserProfile
import com.example.ui.theme.CircadianThemeId
import com.example.ui.theme.LocalCircadianPalette
import com.example.ui.theme.createCircadianPalette

@Composable
fun ProfileDialog(
  profile: UserProfile,
  onDismissRequest: () -> Unit,
  onSave: (name: String, goal: String, persona: String, pitch: Float, speed: Float, themeId: String) -> Unit,
  onPreviewVoice: (String, Float, Float) -> Unit,
  onStopVoice: () -> Unit
) {
  val currentPalette = LocalCircadianPalette.current
  var name by remember { mutableStateOf(profile.name) }
  var dailyGoal by remember { mutableStateOf(profile.dailyGoal) }
  var pitch by remember { mutableFloatStateOf(profile.ttsPitch) }
  var speed by remember { mutableFloatStateOf(profile.ttsSpeed) }
  var selectedThemeId by remember { mutableStateOf(profile.circadianThemeId) }

  Dialog(onDismissRequest = {
    onStopVoice()
    onDismissRequest()
  }) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = currentPalette.surface),
      border = androidx.compose.foundation.BorderStroke(1.dp, currentPalette.border),
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp)
        .testTag("profile_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(22.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Top row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Person, contentDescription = null, tint = currentPalette.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Personal Profile",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = currentPalette.textPrimary
            )
          }

          IconButton(onClick = {
            onStopVoice()
            onDismissRequest()
          }) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = currentPalette.textSecondary)
          }
        }

        Text(
          text = "Customize your identity, voice affirmations, and evidence-based sleep/wake color themes to protect your circadian rhythm.",
          fontSize = 13.sp,
          color = currentPalette.textSecondary,
          lineHeight = 18.sp
        )

        // 1. User Name
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Your Name or Title") },
          placeholder = { Text("e.g. Alex, Champion, Captain") },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = currentPalette.textPrimary,
            unfocusedTextColor = currentPalette.textPrimary,
            focusedBorderColor = currentPalette.primary,
            unfocusedBorderColor = currentPalette.border,
            focusedLabelColor = currentPalette.primary,
            unfocusedLabelColor = currentPalette.textSecondary
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_name_input")
        )

        // 2. Daily Goal / Affirmation
        OutlinedTextField(
          value = dailyGoal,
          onValueChange = { dailyGoal = it },
          label = { Text("Daily Focus / Morning Purpose") },
          placeholder = { Text("e.g. Conquer project deadline, Stay mindful") },
          minLines = 2,
          maxLines = 3,
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = currentPalette.textPrimary,
            unfocusedTextColor = currentPalette.textPrimary,
            focusedBorderColor = currentPalette.primary,
            unfocusedBorderColor = currentPalette.border,
            focusedLabelColor = currentPalette.primary,
            unfocusedLabelColor = currentPalette.textSecondary
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_goal_input")
        )

        // 3. Scientifically Backed Sleep & Wake Theme Selector
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = currentPalette.card),
          border = androidx.compose.foundation.BorderStroke(1.dp, currentPalette.border),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.Palette, contentDescription = null, tint = currentPalette.primary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "CIRCADIAN SLEEP & WAKE THEME",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = currentPalette.primary
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Choose a scientifically calibrated color profile to reduce ocular strain and melatonin suppression.",
              fontSize = 11.sp,
              color = currentPalette.textSecondary,
              lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              CircadianThemeId.entries.forEach { theme ->
                val isSelected = selectedThemeId.equals(theme.name, ignoreCase = true)
                val previewPal = remember(theme) { createCircadianPalette(theme) }

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) previewPal.surfaceVariant else Color.Transparent)
                    .border(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color = if (isSelected) previewPal.primary else currentPalette.border.copy(alpha = 0.5f),
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { selectedThemeId = theme.name }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(previewPal.background)
                        .border(1.dp, previewPal.primary, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Box(
                        modifier = Modifier
                          .size(10.dp)
                          .clip(CircleShape)
                          .background(previewPal.primary)
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = theme.displayName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) previewPal.textPrimary else currentPalette.textPrimary
                      )
                      Text(
                        text = theme.subtitle,
                        fontSize = 10.sp,
                        color = if (isSelected) previewPal.primary else currentPalette.textSecondary
                      )
                    }
                  }

                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Selected",
                      tint = previewPal.primary,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }
            }
          }
        }

        // 4. Voice Pitch & Speed Sliders
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = currentPalette.card),
          border = androidx.compose.foundation.BorderStroke(1.dp, currentPalette.border),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "VOICE ENGINE PITCH & SPEED",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = currentPalette.primary
              )

              OutlinedButton(
                onClick = {
                  val sample = "Good morning ${name.ifBlank { "Champion" }}! It is time to achieve your goal: ${dailyGoal.ifBlank { "conquer the day" }}."
                  onPreviewVoice(sample, pitch, speed)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = currentPalette.primary),
                border = androidx.compose.foundation.BorderStroke(1.dp, currentPalette.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                  .height(30.dp)
                  .testTag("profile_preview_voice_button")
              ) {
                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Test", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pitch
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Voice Pitch", fontSize = 12.sp, color = currentPalette.textSecondary)
              Text(String.format("%.1fx", pitch), fontSize = 12.sp, color = currentPalette.primary, fontWeight = FontWeight.Bold)
            }
            Slider(
              value = pitch,
              onValueChange = { pitch = it },
              valueRange = 0.6f..1.5f,
              colors = SliderDefaults.colors(thumbColor = currentPalette.primary, activeTrackColor = currentPalette.primary),
              modifier = Modifier.fillMaxWidth()
            )

            // Speed
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Speaking Speed", fontSize = 12.sp, color = currentPalette.textSecondary)
              Text(String.format("%.1fx", speed), fontSize = 12.sp, color = currentPalette.primary, fontWeight = FontWeight.Bold)
            }
            Slider(
              value = speed,
              onValueChange = { speed = it },
              valueRange = 0.7f..1.5f,
              colors = SliderDefaults.colors(thumbColor = currentPalette.primary, activeTrackColor = currentPalette.primary),
              modifier = Modifier.fillMaxWidth()
            )
          }
        }

        // Action Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = {
              onStopVoice()
              onDismissRequest()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
          ) {
            Text("Cancel")
          }

          Button(
            onClick = {
              onStopVoice()
              onSave(name, dailyGoal, profile.favoritePersona, pitch, speed, selectedThemeId)
              onDismissRequest()
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = currentPalette.primary, contentColor = currentPalette.onPrimary),
            modifier = Modifier
              .weight(1f)
              .testTag("profile_save_button")
          ) {
            Text("Save Profile", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
