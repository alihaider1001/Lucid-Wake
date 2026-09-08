package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AlarmScheduler
import com.example.data.AlarmEntity
import com.example.persona.PersonaPresets
import com.example.ui.theme.LocalCircadianPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmCard(
  alarm: AlarmEntity,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onTest: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCircadianPalette.current
  val persona = PersonaPresets.getById(alarm.personaId)
  val isEnabled = alarm.isEnabled

  val timeHour12 = if (alarm.hour % 12 == 0) 12 else alarm.hour % 12
  val timeMinute = String.format("%02d", alarm.minute)
  val amPm = if (alarm.hour < 12) "AM" else "PM"

  val countdown = if (isEnabled) {
    AlarmScheduler.getTimeRemaining(alarm.hour, alarm.minute, alarm.daysOfWeek)
  } else {
    "Disabled"
  }

  val cardBgColor by animateColorAsState(
    targetValue = if (isEnabled) palette.card else palette.card.copy(alpha = 0.5f),
    label = "cardBg"
  )

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = cardBgColor),
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (isEnabled) palette.primary.copy(alpha = 0.35f) else palette.border.copy(alpha = 0.5f)
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag("alarm_card_${alarm.id}")
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      // Top Row: Persona Badge + Toggle Switch
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Persona badge
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .background(
              persona.color.copy(alpha = if (isEnabled) 0.18f else 0.08f),
              RoundedCornerShape(12.dp)
            )
            .border(
              1.dp,
              persona.color.copy(alpha = if (isEnabled) 0.5f else 0.2f),
              RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
          Text(text = persona.iconEmoji, fontSize = 13.sp)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = persona.name,
            color = if (isEnabled) persona.color else palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }

        // Toggle Switch
        Switch(
          checked = isEnabled,
          onCheckedChange = { onToggle() },
          colors = SwitchDefaults.colors(
            checkedThumbColor = palette.onPrimary,
            checkedTrackColor = palette.primary,
            uncheckedThumbColor = palette.textSecondary,
            uncheckedTrackColor = palette.surfaceVariant
          ),
          modifier = Modifier.testTag("alarm_switch_${alarm.id}")
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Middle: Big Time & Label
      Row(
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "$timeHour12:$timeMinute",
          fontSize = 44.sp,
          fontWeight = FontWeight.ExtraBold,
          color = if (isEnabled) palette.textPrimary else palette.textSecondary,
          letterSpacing = (-1).sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = amPm,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = if (isEnabled) palette.primary else palette.textSecondary.copy(alpha = 0.7f),
          modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Countdown pill
        if (isEnabled) {
          Box(
            modifier = Modifier
              .background(palette.primary.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 5.dp)
              .padding(bottom = 6.dp)
          ) {
            Text(
              text = countdown,
              color = palette.primary,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = alarm.label,
          fontSize = 15.sp,
          fontWeight = FontWeight.Medium,
          color = if (isEnabled) palette.textPrimary else palette.textSecondary
        )

        if (alarm.isSmartAlarm) {
          Box(
            modifier = Modifier
              .background(palette.secondary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
              .border(1.dp, palette.secondary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
              .padding(horizontal = 7.dp, vertical = 2.dp)
          ) {
            Text(
              text = "⚡ Smart ${alarm.smartWindowMinutes}m",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = palette.secondary
            )
          }
        }
      }

      if (alarm.displayMessage.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "“${alarm.displayMessage}”",
          fontSize = 12.sp,
          color = palette.primary.copy(alpha = if (isEnabled) 0.9f else 0.5f),
          maxLines = 1,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Days of week indicator
      DaysOfWeekChips(daysOfWeek = alarm.daysOfWeek, isEnabled = isEnabled)

      Spacer(modifier = Modifier.height(14.dp))

      // Bottom Row: Challenge & Sound Indicators + Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Badges: Challenge & Tone & Voice Memo
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (alarm.challengeType != "NONE") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .background(palette.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
              val (icon, title) = when (alarm.challengeType) {
                "MATH" -> Icons.Default.Psychology to "Math"
                "AFFIRMATION" -> Icons.Default.SelfImprovement to "Affirmation"
                "SHAKE" -> Icons.Default.ScreenRotation to "Shake"
                else -> Icons.Default.NotificationsActive to "Mission"
              }
              Icon(icon, contentDescription = null, tint = palette.primary, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text(text = title, fontSize = 10.sp, color = palette.textPrimary, fontWeight = FontWeight.Medium)
            }
          }

          // Sound badge: custom sound or synthesized preset
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .background(palette.surfaceVariant, RoundedCornerShape(8.dp))
              .padding(horizontal = 7.dp, vertical = 4.dp)
          ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(3.dp))
            val soundLabel = if (!alarm.customSoundName.isNullOrBlank()) {
              alarm.customSoundName
            } else {
              alarm.soundTone.lowercase().replaceFirstChar { it.uppercase() }
            }
            Text(
              text = soundLabel,
              fontSize = 10.sp,
              color = palette.textSecondary,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
          }

          // Voice note indicator
          if (!alarm.audioMessageUri.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .background(palette.primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
              Text(text = "🎙️ Voice", fontSize = 10.sp, color = palette.primary, fontWeight = FontWeight.Bold)
            }
          }
        }

        // Action Buttons: Test Ring, Edit, Delete
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          // Quick Test Alarm Ring
          FilledTonalIconButton(
            onClick = onTest,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = palette.primary.copy(alpha = 0.2f),
              contentColor = palette.primary
            ),
            modifier = Modifier
              .size(36.dp)
              .testTag("alarm_test_button_${alarm.id}")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Test Alarm Ring", modifier = Modifier.size(18.dp))
          }

          IconButton(
            onClick = onEdit,
            modifier = Modifier
              .size(36.dp)
              .testTag("alarm_edit_button_${alarm.id}")
          ) {
            Icon(Icons.Default.Edit, contentDescription = "Edit Alarm", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
          }

          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .size(36.dp)
              .testTag("alarm_delete_button_${alarm.id}")
          ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Alarm", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
          }
        }
      }
    }
  }
}

@Composable
fun DaysOfWeekChips(daysOfWeek: String, isEnabled: Boolean) {
  val palette = LocalCircadianPalette.current
  val days = listOf("M", "T", "W", "T", "F", "S", "S")
  val codes = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

  Row(
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    days.forEachIndexed { index, dayLetter ->
      val code = codes[index]
      val isSelected = when (daysOfWeek.uppercase()) {
        "DAILY" -> true
        "WEEKDAYS" -> index < 5
        "WEEKENDS" -> index >= 5
        "ONCE" -> false
        else -> daysOfWeek.uppercase().contains(code)
      }

      val chipBg = if (isSelected && isEnabled) palette.primary.copy(alpha = 0.3f) else palette.border.copy(alpha = 0.3f)
      val textColor = if (isSelected && isEnabled) palette.primary else palette.textSecondary.copy(alpha = 0.6f)
      val border = if (isSelected && isEnabled) palette.primary else Color.Transparent

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(26.dp)
          .background(chipBg, CircleShape)
          .border(1.dp, border, CircleShape)
      ) {
        Text(
          text = dayLetter,
          fontSize = 11.sp,
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
          color = textColor
        )
      }
    }
  }
}
