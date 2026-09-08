package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alarm.AlarmScheduler
import com.example.data.AlarmEntity
import com.example.ui.AlarmViewModel
import com.example.ui.components.AlarmCard
import com.example.ui.components.AlarmEditDialog
import com.example.ui.components.NextAlarmBanner
import com.example.ui.components.ProfileDialog
import com.example.ui.components.SleepCycleAdvisorDialog
import com.example.ui.components.ThemeSelectionDialog
import com.example.ui.theme.CircadianThemeId
import com.example.ui.theme.LocalCircadianPalette
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseCoral
import com.example.ui.theme.SunriseOrange
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.TwilightDark
import com.example.ui.theme.TwilightSurface

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      PersonalizedAlarmAppRoot()
    }
  }
}

@Composable
fun PersonalizedAlarmAppRoot(alarmViewModel: AlarmViewModel = viewModel()) {
  val userProfile by alarmViewModel.userProfile.collectAsStateWithLifecycle()
  val activeTheme = CircadianThemeId.fromId(userProfile.circadianThemeId)

  MyApplicationTheme(themeId = activeTheme) {
    PersonalizedAlarmApp(alarmViewModel)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizedAlarmApp(alarmViewModel: AlarmViewModel = viewModel()) {
  val context = LocalContext.current
  val alarms by alarmViewModel.alarms.collectAsStateWithLifecycle()
  val userProfile by alarmViewModel.userProfile.collectAsStateWithLifecycle()
  val palette = LocalCircadianPalette.current

  var showAlarmEditDialog by remember { mutableStateOf(false) }
  var alarmToEdit by remember { mutableStateOf<AlarmEntity?>(null) }
  var showProfileDialog by remember { mutableStateOf(false) }
  var showSleepAdvisorDialog by remember { mutableStateOf(false) }
  var showThemeSelectionDialog by remember { mutableStateOf(false) }

  // Request notification permission for Android 13+
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { _ -> }

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
      ) {
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  // Find next upcoming enabled alarm
  val nextAlarm = alarms
    .filter { it.isEnabled }
    .minByOrNull { AlarmScheduler.calculateNextTriggerTime(it.hour, it.minute, it.daysOfWeek) }

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background),
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = palette.surface,
          titleContentColor = palette.textPrimary
        ),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.ic_lucid_wake_logo),
              contentDescription = "Lucid Wake Logo",
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.5.dp, palette.primary.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Lucid Wake",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
              )
              Text(
                text = "Hello, ${userProfile.name} ✨",
                fontSize = 12.sp,
                color = palette.primary,
                fontWeight = FontWeight.Medium
              )
            }
          }
        },
        actions = {
          IconButton(
            onClick = { showThemeSelectionDialog = true },
            modifier = Modifier
              .background(palette.surfaceVariant, CircleShape)
              .border(1.dp, palette.border, CircleShape)
              .testTag("theme_selection_topbar_button")
          ) {
            Icon(
              imageVector = Icons.Default.Palette,
              contentDescription = "Circadian Themes",
              tint = palette.primary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          IconButton(
            onClick = { showSleepAdvisorDialog = true },
            modifier = Modifier
              .background(palette.surfaceVariant, CircleShape)
              .border(1.dp, palette.primary.copy(alpha = 0.5f), CircleShape)
              .testTag("ai_sleep_advisor_topbar_button")
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "AI Sleep Advisor",
              tint = palette.primary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          IconButton(
            onClick = { showProfileDialog = true },
            modifier = Modifier
              .background(palette.surfaceVariant, CircleShape)
              .border(1.dp, palette.border, CircleShape)
              .testTag("profile_button")
          ) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "Personalization Profile",
              tint = palette.secondary,
              modifier = Modifier.size(20.dp)
            )
          }
        },
        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          alarmToEdit = null
          showAlarmEditDialog = true
        },
        icon = { Icon(Icons.Default.Add, contentDescription = null, tint = palette.onPrimary) },
        text = { Text("Set Alarm", fontWeight = FontWeight.Bold, color = palette.onPrimary, fontSize = 15.sp) },
        containerColor = palette.primary,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .navigationBarsPadding()
          .testTag("add_alarm_fab")
      )
    },
    containerColor = palette.background
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Hero Card: Next Upcoming Alarm or Welcome Hero
        item {
          NextAlarmBanner(
            nextAlarm = nextAlarm,
            userName = userProfile.name,
            onTestAlarm = { alarm ->
              alarmViewModel.testTriggerAlarm(context, alarm)
            },
            onAddAlarm = {
              alarmToEdit = null
              showAlarmEditDialog = true
            }
          )
        }

        // AI Sleep Advisor Banner Card
        item {
          androidx.compose.material3.Card(
            shape = RoundedCornerShape(18.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = palette.card),
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showSleepAdvisorDialog = true }
              .testTag("ai_sleep_advisor_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(42.dp)
                  .background(
                    Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))),
                    CircleShape
                  )
              ) {
                Icon(
                  Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "AI Sleep Cycle Advisor",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Box(
                    modifier = Modifier
                      .background(Color(0xFF4338CA), RoundedCornerShape(6.dp))
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text("AI GEMINI", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA5B4FC))
                  }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = "Analyze ultradian sleep cycles & eliminate inertia",
                  fontSize = 12.sp,
                  color = palette.textSecondary
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                Icons.Default.NightsStay,
                contentDescription = null,
                tint = Color(0xFFA5B4FC),
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }

        // Section Title: Alarms List
        if (alarms.isNotEmpty()) {
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "YOUR ALARMS (${alarms.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondaryDark,
                letterSpacing = 1.sp
              )
              Text(
                text = "${alarms.count { it.isEnabled }} active",
                fontSize = 12.sp,
                color = SunriseAmber,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          items(alarms, key = { it.id }) { alarm ->
            AlarmCard(
              alarm = alarm,
              onToggle = { alarmViewModel.toggleAlarm(alarm) },
              onEdit = {
                alarmToEdit = alarm
                showAlarmEditDialog = true
              },
              onDelete = { alarmViewModel.deleteAlarm(alarm) },
              onTest = { alarmViewModel.testTriggerAlarm(context, alarm) }
            )
          }
        }
      }

      // Dialog: Create or Edit Alarm
      if (showAlarmEditDialog) {
        AlarmEditDialog(
          initialAlarm = alarmToEdit,
          onDismissRequest = {
            showAlarmEditDialog = false
            alarmToEdit = null
          },
          onSave = { alarm ->
            alarmViewModel.saveAlarm(alarm)
            showAlarmEditDialog = false
            alarmToEdit = null
          },
          onPreviewVoice = { text ->
            alarmViewModel.previewVoice(text)
          },
          onStopVoicePreview = {
            alarmViewModel.stopVoicePreview()
          }
        )
      }

      // Dialog: User Profile Personalization
      if (showProfileDialog) {
        ProfileDialog(
          profile = userProfile,
          onDismissRequest = { showProfileDialog = false },
          onSave = { name, goal, persona, pitch, speed, themeId ->
            alarmViewModel.updateProfile(name, goal, persona, pitch, speed, themeId)
          },
          onPreviewVoice = { text, pitch, speed ->
            alarmViewModel.previewVoice(text, pitch, speed)
          },
          onStopVoice = {
            alarmViewModel.stopVoicePreview()
          }
        )
      }

      // Dialog: Circadian Theme Selection
      if (showThemeSelectionDialog) {
        ThemeSelectionDialog(
          currentThemeId = userProfile.circadianThemeId,
          onDismissRequest = { showThemeSelectionDialog = false },
          onSelectTheme = { themeId ->
            alarmViewModel.updateTheme(themeId)
          }
        )
      }

      // Dialog: AI Sleep Cycle Advisor
      if (showSleepAdvisorDialog) {
        val targetHour = nextAlarm?.hour ?: 7
        val targetMin = nextAlarm?.minute ?: 0
        SleepCycleAdvisorDialog(
          userName = userProfile.name,
          initialWakeHour = targetHour,
          initialWakeMinute = targetMin,
          onDismissRequest = { showSleepAdvisorDialog = false },
          onCreateSmartAlarm = { wakeHour, wakeMinute ->
            showSleepAdvisorDialog = false
            alarmToEdit = AlarmEntity(
              hour = wakeHour,
              minute = wakeMinute,
              label = "Smart Wake-Up",
              isSmartAlarm = true,
              smartWindowMinutes = 30
            )
            showAlarmEditDialog = true
          }
        )
      }
    }
  }
}
