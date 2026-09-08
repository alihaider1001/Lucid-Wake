package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alarm.AlarmScheduler
import com.example.data.AlarmEntity
import com.example.persona.PersonaPresets
import com.example.ui.theme.LocalCircadianPalette

@Composable
fun NextAlarmBanner(
  nextAlarm: AlarmEntity?,
  userName: String,
  onTestAlarm: (AlarmEntity) -> Unit,
  onAddAlarm: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCircadianPalette.current

  if (nextAlarm == null) {
    // Empty State Hero
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = palette.surface),
      border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
      modifier = modifier
        .fillMaxWidth()
        .testTag("empty_alarm_banner")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(64.dp)
            .background(palette.primary.copy(alpha = 0.15f), CircleShape)
            .border(1.dp, palette.primary.copy(alpha = 0.4f), CircleShape)
        ) {
          Icon(
            imageVector = Icons.Default.WbSunny,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(32.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "Welcome, $userName!",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = palette.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "No alarms set yet in Lucid Wake. Create your first custom voice wake-up alarm to start every morning inspired with zero sleep inertia.",
          fontSize = 13.sp,
          color = palette.textSecondary,
          textAlign = androidx.compose.ui.text.style.TextAlign.Center,
          lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = onAddAlarm,
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("empty_add_alarm_button")
        ) {
          Text("+ Create Lucid Wake Alarm", fontWeight = FontWeight.Bold)
        }
      }
    }
  } else {
    // Active Next Alarm Hero
    val persona = PersonaPresets.getById(nextAlarm.personaId)
    val timeHour12 = if (nextAlarm.hour % 12 == 0) 12 else nextAlarm.hour % 12
    val timeMinute = String.format("%02d", nextAlarm.minute)
    val amPm = if (nextAlarm.hour < 12) "AM" else "PM"
    val timeRemaining = AlarmScheduler.getTimeRemaining(nextAlarm.hour, nextAlarm.minute, nextAlarm.daysOfWeek)

    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = palette.surface),
      border = androidx.compose.foundation.BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f)),
      modifier = modifier
        .fillMaxWidth()
        .testTag("next_alarm_banner")
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(
                palette.primary.copy(alpha = 0.12f),
                palette.secondary.copy(alpha = 0.05f),
                Color.Transparent
              )
            )
          )
          .padding(20.dp)
      ) {
        Column {
          // Top Row: Next Alarm Tag & Persona
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "UPCOMING ALARM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.primary,
                letterSpacing = 0.8.sp
              )
            }

            Text(
              text = "${persona.iconEmoji} ${persona.name}",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = palette.secondary
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Big Time & Countdown
          Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "$timeHour12:$timeMinute",
              fontSize = 42.sp,
              fontWeight = FontWeight.ExtraBold,
              color = palette.textPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = amPm,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = palette.primary,
              modifier = Modifier.padding(bottom = 6.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(
              horizontalAlignment = Alignment.End,
              modifier = Modifier.padding(bottom = 6.dp)
            ) {
              Text(
                text = "Rings $timeRemaining",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.primary
              )
              Text(
                text = nextAlarm.label,
                fontSize = 12.sp,
                color = palette.textSecondary
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Quick Preview Button
          OutlinedButton(
            onClick = { onTestAlarm(nextAlarm) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primary),
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .testTag("preview_active_alarm_button")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Test Alarm & Voice Briefing Now",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}
