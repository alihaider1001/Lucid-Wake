package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.GeminiSleepAdvisor
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseCoral
import com.example.ui.theme.SunriseOrange
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.TwilightDark
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.launch

@Composable
fun SleepCycleAdvisorDialog(
  userName: String,
  initialWakeHour: Int = 7,
  initialWakeMinute: Int = 0,
  onDismissRequest: () -> Unit,
  onCreateSmartAlarm: (wakeHour: Int, wakeMinute: Int) -> Unit
) {
  var wakeHour by remember { mutableStateOf(initialWakeHour) }
  var wakeMinute by remember { mutableStateOf(initialWakeMinute) }
  var selectedGoal by remember {
    mutableStateOf("Eliminate morning grogginess & sleep inertia")
  }

  var isLoading by remember { mutableStateOf(false) }
  var adviceResult by remember { mutableStateOf<GeminiSleepAdvisor.SleepAdviceResult?>(null) }
  val scope = rememberCoroutineScope()

  val goals = listOf(
    "Eliminate morning grogginess & sleep inertia",
    "Fall asleep faster & prevent insomnia",
    "Maintain consistent circadian rhythm",
    "Maximize deep & restorative sleep"
  )

  fun fetchAdvice() {
    isLoading = true
    scope.launch {
      val res = GeminiSleepAdvisor.getSleepCycleAdvice(
        userName = userName,
        targetWakeHour = wakeHour,
        targetWakeMinute = wakeMinute,
        sleepChallenge = selectedGoal
      )
      adviceResult = res
      isLoading = false
    }
  }

  // Auto-fetch initial advice on open
  LaunchedEffect(Unit) {
    fetchAdvice()
  }

  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .background(TwilightDark),
      color = TwilightDark
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 24.dp)
      ) {
        // Top Bar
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
                .background(
                  Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))),
                  CircleShape
                )
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Lucid Wake AI Sleep Advisor",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
              )
              Text(
                text = "Circadian Sleep Cycle & Inertia Science",
                fontSize = 12.sp,
                color = Color(0xFFA5B4FC)
              )
            }
          }

          IconButton(
            onClick = onDismissRequest,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondaryDark)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // Input Section Card
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "YOUR SLEEP GOAL & WAKE-UP TARGET",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SunriseAmber,
                letterSpacing = 0.8.sp
              )
              Spacer(modifier = Modifier.height(10.dp))

              // Goal selector chips
              Text(text = "What is your main sleep priority?", fontSize = 12.sp, color = TextSecondaryDark)
              Spacer(modifier = Modifier.height(6.dp))
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                goals.forEach { goal ->
                  val isSelected = selectedGoal == goal
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .background(
                        if (isSelected) SunriseOrange.copy(alpha = 0.15f) else Color(0xFF1E293B),
                        RoundedCornerShape(10.dp)
                      )
                      .border(
                        1.dp,
                        if (isSelected) SunriseOrange else TwilightBorder,
                        RoundedCornerShape(10.dp)
                      )
                      .clickable { selectedGoal = goal }
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                  ) {
                    Text(
                      text = goal,
                      fontSize = 12.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                      color = if (isSelected) SunriseAmber else TextPrimaryDark
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Button(
                onClick = { fetchAdvice() },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp)
                  .testTag("analyze_sleep_cycle_button")
              ) {
                if (isLoading) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Analyzing Sleep Cycles...", color = Color.White, fontSize = 13.sp)
                } else {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Generate AI Sleep Analysis", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                }
              }
            }
          }

          // Loading indicator
          if (isLoading && adviceResult == null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = SunriseOrange)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "Gemini is analyzing your 90-minute sleep cycles...",
                  color = TextSecondaryDark,
                  fontSize = 13.sp
                )
              }
            }
          }

          // Analysis Output
          adviceResult?.let { advice ->
            // 1. Circadian Profile & Optimal Bedtime Card
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
              border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(Icons.Default.NightsStay, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                  Text(
                    text = "OPTIMAL BEDTIME WINDOW",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8),
                    letterSpacing = 0.8.sp
                  )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = advice.optimalBedtimeWindow,
                  fontSize = 18.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = advice.summary,
                  fontSize = 13.sp,
                  color = Color(0xFFE2E8F0),
                  lineHeight = 18.sp
                )
              }
            }

            // 2. 90-Minute Ultradian Cycle Breakdown
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = TwilightSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Schedule, contentDescription = null, tint = SunriseAmber, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "THE 90-MINUTE SLEEP CYCLE SCIENCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SunriseAmber,
                    letterSpacing = 0.8.sp
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = advice.cycleAnalysis,
                  fontSize = 13.sp,
                  color = TextPrimaryDark,
                  lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Cycle sequence chips
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  listOf(
                    "Cycle 1 (1.5h)" to "Light N1/N2",
                    "Cycle 2 (3.0h)" to "Deep Slow Wave",
                    "Cycle 3 (4.5h)" to "Deep Repair",
                    "Cycle 4 (6.0h)" to "REM Dream",
                    "Cycle 5 (7.5h)" to "Wake Light Phase ✨"
                  ).forEach { (cycle, stage) ->
                    Box(
                      modifier = Modifier
                        .background(Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        .border(1.dp, TwilightBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                      Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = cycle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SunriseAmber)
                        Text(text = stage, fontSize = 10.sp, color = TextSecondaryDark)
                      }
                    }
                  }
                }
              }
            }

            // 3. Actionable AI Suggestions
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = TwilightSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Lightbulb, contentDescription = null, tint = SunriseOrange, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "ACTIONABLE SUGGESTIONS TO IMPROVE SLEEP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SunriseOrange,
                    letterSpacing = 0.8.sp
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                advice.suggestions.forEachIndexed { idx, tip ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                  ) {
                    Text(
                      text = "${idx + 1}.",
                      color = SunriseAmber,
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.width(22.dp)
                    )
                    Text(
                      text = tip,
                      fontSize = 13.sp,
                      color = TextPrimaryDark,
                      lineHeight = 18.sp
                    )
                  }
                }
              }
            }

            // 4. Quick Action Button: Create / Set Smart Alarm
            Button(
              onClick = {
                onDismissRequest()
                onCreateSmartAlarm(wakeHour, wakeMinute)
              },
              colors = ButtonDefaults.buttonColors(containerColor = SunriseOrange),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
            ) {
              Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Create Smart Alarm for this Wake-Up", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
        }

        // Close button
        OutlinedButton(
          onClick = onDismissRequest,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondaryDark),
          border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Text("Done", fontSize = 15.sp)
        }
      }
    }
  }
}
