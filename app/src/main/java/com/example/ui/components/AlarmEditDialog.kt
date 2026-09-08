package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.alarm.AudioMessageManager
import com.example.alarm.SmartAlarmManager
import com.example.alarm.ToneGenerator
import com.example.data.AlarmEntity
import com.example.persona.PersonaPresets
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseCoral
import com.example.ui.theme.SunriseOrange
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.TwilightCard
import com.example.ui.theme.TwilightDark
import com.example.ui.theme.TwilightSurface
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlarmEditDialog(
  initialAlarm: AlarmEntity?,
  onDismissRequest: () -> Unit,
  onSave: (AlarmEntity) -> Unit,
  onPreviewVoice: (String) -> Unit,
  onStopVoicePreview: () -> Unit
) {
  val context = LocalContext.current
  val isNew = initialAlarm == null
  val initialHour = initialAlarm?.hour ?: 7
  val initialMinute = initialAlarm?.minute ?: 0

  var hour24 by remember { mutableIntStateOf(initialHour) }
  var minute by remember { mutableIntStateOf(initialMinute) }
  var isAm by remember { mutableStateOf(initialHour < 12) }

  var label by remember { mutableStateOf(initialAlarm?.label ?: "Morning Wake Up") }
  var daysOfWeek by remember { mutableStateOf(initialAlarm?.daysOfWeek ?: "WEEKDAYS") }
  var personaId by remember { mutableStateOf(initialAlarm?.personaId ?: "COACH") }
  var customGreeting by remember { mutableStateOf(initialAlarm?.customGreeting ?: "") }
  var challengeType by remember { mutableStateOf(initialAlarm?.challengeType ?: "MATH") }
  var missionTarget by remember { mutableStateOf(initialAlarm?.missionTarget ?: "890123456789") }
  var soundTone by remember { mutableStateOf(initialAlarm?.soundTone ?: "SUNRISE") }
  var customSoundUri by remember { mutableStateOf(initialAlarm?.customSoundUri) }
  var customSoundName by remember { mutableStateOf(initialAlarm?.customSoundName) }
  var isSmartAlarm by remember { mutableStateOf(initialAlarm?.isSmartAlarm ?: false) }
  var smartWindowMinutes by remember { mutableIntStateOf(initialAlarm?.smartWindowMinutes ?: 20) }
  var audioMessageUri by remember { mutableStateOf(initialAlarm?.audioMessageUri) }
  var displayMessage by remember { mutableStateOf(initialAlarm?.displayMessage ?: "") }
  var vibrate by remember { mutableStateOf(initialAlarm?.vibrate ?: true) }
  var snoozeMinutes by remember { mutableIntStateOf(initialAlarm?.snoozeMinutes ?: 10) }

  // Tone preview generator
  val previewToneGen = remember { ToneGenerator() }
  var playingToneId by remember { mutableStateOf<String?>(null) }
  var isRecordingAudio by remember { mutableStateOf(false) }
  var isPlayingVoiceMemo by remember { mutableStateOf(false) }
  var isPlayingCustomSound by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    onDispose {
      previewToneGen.stop()
      AudioMessageManager.stopPreview()
    }
  }

  // Audio file picker launcher
  val soundPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    uri?.let {
      val copied = AudioMessageManager.copySoundFromUri(context, it)
      if (copied != null) {
        customSoundUri = copied.first
        customSoundName = copied.second
      }
    }
  }

  // Mic permission launcher
  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      val recorded = AudioMessageManager.startRecording(context)
      if (recorded != null) {
        isRecordingAudio = true
      }
    }
  }

  // Sync 24-hour representation
  var displayHour12 = when {
    hour24 == 0 -> 12
    hour24 > 12 -> hour24 - 12
    else -> hour24
  }

  Dialog(
    onDismissRequest = {
      onStopVoicePreview()
      onDismissRequest()
    },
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
        // Top Bar: Title + Close
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (isNew) "Create Lucid Wake Alarm" else "Edit Lucid Wake Alarm",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryDark
          )
          IconButton(
            onClick = {
              onStopVoicePreview()
              onDismissRequest()
            },
            modifier = Modifier.testTag("dialog_close_button")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondaryDark)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scrollable Form Content
        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
          // 1. Time Selector
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "ALARM TIME",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SunriseAmber,
                letterSpacing = 1.sp
              )
              Spacer(modifier = Modifier.height(12.dp))

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
              ) {
                // Hour Adjuster
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  IconButton(
                    onClick = {
                      displayHour12 = if (displayHour12 >= 12) 1 else displayHour12 + 1
                      hour24 = calculateHour24(displayHour12, isAm)
                    },
                    modifier = Modifier.size(36.dp)
                  ) {
                    Icon(Icons.Default.Add, contentDescription = "Increment hour", tint = SunriseAmber)
                  }
                  Text(
                    text = String.format("%02d", displayHour12),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier
                      .clickable {
                        android.app.TimePickerDialog(
                          context,
                          { _, selectedH, selectedM ->
                            hour24 = selectedH
                            minute = selectedM
                            displayHour12 = if (selectedH == 0) 12 else if (selectedH > 12) selectedH - 12 else selectedH
                            isAm = selectedH < 12
                          },
                          hour24,
                          minute,
                          false
                        ).show()
                      }
                  )
                  IconButton(
                    onClick = {
                      displayHour12 = if (displayHour12 <= 1) 12 else displayHour12 - 1
                      hour24 = calculateHour24(displayHour12, isAm)
                    },
                    modifier = Modifier.size(36.dp)
                  ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrement hour", tint = SunriseAmber)
                  }
                }

                Text(
                  text = ":",
                  fontSize = 40.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 12.dp)
                )

                // Minute Adjuster (1-minute exact granularity)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  IconButton(
                    onClick = {
                      minute = (minute + 1) % 60
                    },
                    modifier = Modifier.size(36.dp)
                  ) {
                    Icon(Icons.Default.Add, contentDescription = "Increment minute by 1", tint = SunriseAmber)
                  }
                  Text(
                    text = String.format("%02d", minute),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier
                      .clickable {
                        android.app.TimePickerDialog(
                          context,
                          { _, selectedH, selectedM ->
                            hour24 = selectedH
                            minute = selectedM
                            displayHour12 = if (selectedH == 0) 12 else if (selectedH > 12) selectedH - 12 else selectedH
                            isAm = selectedH < 12
                          },
                          hour24,
                          minute,
                          false
                        ).show()
                      }
                  )
                  IconButton(
                    onClick = {
                      minute = if (minute - 1 < 0) 59 else minute - 1
                    },
                    modifier = Modifier.size(36.dp)
                  ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrement minute by 1", tint = SunriseAmber)
                  }
                }

                Spacer(modifier = Modifier.width(20.dp))

                // AM / PM Switcher
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .size(width = 54.dp, height = 36.dp)
                      .background(
                        if (isAm) SunriseOrange else TwilightBorder,
                        RoundedCornerShape(10.dp)
                      )
                      .clickable {
                        isAm = true
                        hour24 = calculateHour24(displayHour12, isAm = true)
                      }
                  ) {
                    Text(
                      text = "AM",
                      color = if (isAm) Color.White else TextSecondaryDark,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                  }

                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .size(width = 54.dp, height = 36.dp)
                      .background(
                        if (!isAm) SunriseOrange else TwilightBorder,
                        RoundedCornerShape(10.dp)
                      )
                      .clickable {
                        isAm = false
                        hour24 = calculateHour24(displayHour12, isAm = false)
                      }
                  ) {
                    Text(
                      text = "PM",
                      color = if (!isAm) Color.White else TextSecondaryDark,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Minute Granularity Fine-Tuning Chips: [-5m] [-1m] [+1m] [+5m]
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                listOf(
                  "-5m" to { minute = if (minute - 5 < 0) 60 + (minute - 5) else minute - 5 },
                  "-1m" to { minute = if (minute - 1 < 0) 59 else minute - 1 },
                  "+1m" to { minute = (minute + 1) % 60 },
                  "+5m" to { minute = (minute + 5) % 60 }
                ).forEach { (label, action) ->
                  OutlinedButton(
                    onClick = { action() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseAmber),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.5f)),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                  ) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Direct Native TimePicker Launch Button
              OutlinedButton(
                onClick = {
                  android.app.TimePickerDialog(
                    context,
                    { _, selectedH, selectedM ->
                      hour24 = selectedH
                      minute = selectedM
                      displayHour12 = if (selectedH == 0) 12 else if (selectedH > 12) selectedH - 12 else selectedH
                      isAm = selectedH < 12
                    },
                    hour24,
                    minute,
                    false
                  ).show()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
                modifier = Modifier.fillMaxWidth().height(36.dp)
              ) {
                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = SunriseAmber)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Native Time Dialog (Exact 1-Min Dial/Keypad)",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Exact Alarm: ${String.format("%02d:%02d %s", displayHour12, minute, if (isAm) "AM" else "PM")}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SunriseOrange
              )
            }
          }

          // 2. Alarm Label
          OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Alarm Label") },
            placeholder = { Text("e.g. Morning Workout, Deep Focus") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedBorderColor = SunriseOrange,
              unfocusedBorderColor = TwilightBorder,
              focusedLabelColor = SunriseAmber,
              unfocusedLabelColor = TextSecondaryDark
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("alarm_label_input")
          )

          // 3. Repeat Days
          Column {
            Text(
              text = "REPEAT SCHEDULE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SunriseAmber,
              letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
              listOf("DAILY" to "Daily", "WEEKDAYS" to "Weekdays", "WEEKENDS" to "Weekends", "ONCE" to "Once").forEach { (code, title) ->
                val isSelected = daysOfWeek.equals(code, ignoreCase = true)
                FilterChip(
                  selected = isSelected,
                  onClick = { daysOfWeek = code },
                  label = { Text(title) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SunriseOrange,
                    selectedLabelColor = Color.White,
                    containerColor = TwilightSurface,
                    labelColor = TextSecondaryDark
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = TwilightBorder,
                    selectedBorderColor = SunriseOrange
                  )
                )
              }
            }
          }

          // 4. Smart Alarm Feature (Sleep Inertia Minimizer)
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSurface),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isSmartAlarm) Color(0xFF38BDF8).copy(alpha = 0.5f) else TwilightBorder
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    Icons.Default.Bolt,
                    contentDescription = null,
                    tint = if (isSmartAlarm) Color(0xFF38BDF8) else TextSecondaryDark,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = "SMART SLEEP-CYCLE WAKE UP",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isSmartAlarm) Color(0xFF38BDF8) else TextPrimaryDark,
                      letterSpacing = 0.8.sp
                    )
                    Text(
                      text = "Minimizes grogginess & sleep inertia",
                      fontSize = 11.sp,
                      color = TextSecondaryDark
                    )
                  }
                }

                Switch(
                  checked = isSmartAlarm,
                  onCheckedChange = { isSmartAlarm = it },
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF0284C7)
                  )
                )
              }

              if (isSmartAlarm) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "Wake-Up Window: Select how early the smart algorithm may wake you when entering a light sleep phase:",
                  fontSize = 12.sp,
                  color = TextSecondaryDark,
                  lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  listOf(10, 15, 20, 30).forEach { windowMins ->
                    val isSelected = smartWindowMinutes == windowMins
                    Box(
                      contentAlignment = Alignment.Center,
                      modifier = Modifier
                        .weight(1f)
                        .background(
                          if (isSelected) Color(0xFF0284C7) else Color(0xFF1E293B),
                          RoundedCornerShape(10.dp)
                        )
                        .border(
                          1.dp,
                          if (isSelected) Color(0xFF38BDF8) else TwilightBorder,
                          RoundedCornerShape(10.dp)
                        )
                        .clickable { smartWindowMinutes = windowMins }
                        .padding(vertical = 8.dp)
                    ) {
                      Text(
                        text = if (windowMins == 20) "20m ★" else "${windowMins}m",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else TextSecondaryDark
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0C243B), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF1E4976), RoundedCornerShape(10.dp))
                    .padding(10.dp)
                ) {
                  Text(
                    text = "🎯 Smart Wake Window: Ring up to $smartWindowMinutes minutes early (${SmartAlarmManager.formatWindowRange(hour24, minute, smartWindowMinutes)}) if you are in a light sleep phase, ensuring a smoother wake-up experience without sleep inertia.",
                    fontSize = 11.sp,
                    color = Color(0xFFBAE6FD),
                    lineHeight = 15.sp
                  )
                }
              }
            }
          }

          // 5. Wake-Up Persona Selector
          Column {
            Text(
              text = "WAKE-UP PERSONA & VOICE STYLE",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SunriseAmber,
              letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
              PersonaPresets.ALL.forEach { persona ->
                val isSelected = persona.id.equals(personaId, ignoreCase = true)
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) persona.color.copy(alpha = 0.22f) else TwilightSurface
                  ),
                  border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    if (isSelected) persona.color else TwilightBorder
                  ),
                  modifier = Modifier
                    .width(160.dp)
                    .clickable {
                      personaId = persona.id
                      if (customGreeting.isBlank() || persona.id != "CUSTOM") {
                        customGreeting = persona.defaultScript
                      }
                    }
                    .testTag("persona_option_${persona.id}")
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = persona.iconEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = persona.name,
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isSelected) persona.color else Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = persona.tagline,
                      fontSize = 11.sp,
                      lineHeight = 15.sp,
                      color = TextSecondaryDark
                    )
                  }
                }
              }
            }
          }

          // 5. Personalized Speech Script Editor
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "PERSONALIZED VOICE SCRIPT",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = SunriseAmber,
                  letterSpacing = 0.8.sp
                )

                // Voice Preview Button
                OutlinedButton(
                  onClick = {
                    val script = customGreeting.ifBlank {
                      PersonaPresets.getById(personaId).defaultScript
                    }
                    onPreviewVoice(script)
                  },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseOrange),
                  border = androidx.compose.foundation.BorderStroke(1.dp, SunriseOrange.copy(alpha = 0.5f)),
                  modifier = Modifier
                    .height(34.dp)
                    .testTag("dialog_preview_voice_button")
                ) {
                  Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Listen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Spoken aloud when this alarm fires. Tap tags below to insert dynamic values:",
                fontSize = 12.sp,
                color = TextSecondaryDark
              )

              // Dynamic Tag Chips
              Spacer(modifier = Modifier.height(8.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf("{name}", "{goal}", "{time}", "{day}").forEach { tag ->
                  Box(
                    modifier = Modifier
                      .background(SunriseOrange.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                      .border(1.dp, SunriseOrange.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                      .clickable {
                        customGreeting += " $tag"
                      }
                      .padding(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Text(text = "+ $tag", color = SunriseAmber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              OutlinedTextField(
                value = customGreeting,
                onValueChange = { customGreeting = it },
                placeholder = {
                  Text(PersonaPresets.getById(personaId).defaultScript)
                },
                minLines = 3,
                maxLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White,
                  focusedBorderColor = SunriseOrange,
                  unfocusedBorderColor = TwilightBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("dialog_custom_greeting_input")
              )
            }
          }

          // 6. Personalized Voice Memo & Display Message
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "PERSONALIZED ALARM MESSAGES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SunriseAmber,
                letterSpacing = 0.8.sp
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Record a personal audio note or enter a custom wake-up message displayed and spoken when your alarm fires.",
                fontSize = 12.sp,
                color = TextSecondaryDark,
                lineHeight = 16.sp
              )

              Spacer(modifier = Modifier.height(12.dp))

              // A. Audio Recording Section
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                  .border(1.dp, TwilightBorder, RoundedCornerShape(12.dp))
                  .padding(12.dp)
              ) {
                if (isRecordingAudio) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        Icons.Default.FiberManualRecord,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "Recording voice note...",
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                      )
                    }

                    Button(
                      onClick = {
                        val file = AudioMessageManager.stopRecording()
                        isRecordingAudio = false
                        if (file != null) {
                          audioMessageUri = file.absolutePath
                        }
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                      shape = RoundedCornerShape(8.dp),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                      Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Stop", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                } else if (!audioMessageUri.isNullOrBlank()) {
                  Column {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                          Icons.Default.Check,
                          contentDescription = null,
                          tint = Color(0xFF10B981),
                          modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = "Voice Memo Recorded",
                          color = Color.White,
                          fontSize = 13.sp,
                          fontWeight = FontWeight.SemiBold
                        )
                      }

                      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Play preview button
                        OutlinedButton(
                          onClick = {
                            if (isPlayingVoiceMemo) {
                              AudioMessageManager.stopPreview()
                              isPlayingVoiceMemo = false
                            } else {
                              AudioMessageManager.playPreview(audioMessageUri!!) {
                                isPlayingVoiceMemo = false
                              }
                              isPlayingVoiceMemo = true
                            }
                          },
                          shape = RoundedCornerShape(8.dp),
                          colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseAmber),
                          border = androidx.compose.foundation.BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.5f)),
                          contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                          Icon(
                            if (isPlayingVoiceMemo) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                          )
                          Spacer(modifier = Modifier.width(4.dp))
                          Text(if (isPlayingVoiceMemo) "Stop" else "Listen", fontSize = 11.sp)
                        }

                        // Delete button
                        IconButton(
                          onClick = {
                            AudioMessageManager.stopPreview()
                            isPlayingVoiceMemo = false
                            val currentAudio = audioMessageUri
                            if (currentAudio != null) {
                              AudioMessageManager.deleteAudioFile(currentAudio)
                            }
                            audioMessageUri = null
                          },
                          modifier = Modifier.size(32.dp)
                        ) {
                          Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete voice memo",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                          )
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Will play as the primary alarm sound when it triggers.",
                      fontSize = 11.sp,
                      color = Color(0xFF94A3B8)
                    )
                  }
                } else {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(
                        text = "Voice Note Memo",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                      )
                      Text(
                        text = "Leave a message for your future self",
                        color = TextSecondaryDark,
                        fontSize = 11.sp
                      )
                    }

                    OutlinedButton(
                      onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                          context,
                          Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                          val file = AudioMessageManager.startRecording(context)
                          if (file != null) {
                            isRecordingAudio = true
                          }
                        } else {
                          micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                      },
                      shape = RoundedCornerShape(10.dp),
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseOrange),
                      border = androidx.compose.foundation.BorderStroke(1.dp, SunriseOrange.copy(alpha = 0.5f)),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                      Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Record Memo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // B. Typed Display Message
              Text(
                text = "Wake-Up Screen Message / Reminder",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
              )
              Spacer(modifier = Modifier.height(4.dp))
              OutlinedTextField(
                value = displayMessage,
                onValueChange = { displayMessage = it },
                placeholder = {
                  Text("e.g. Big presentation today at 9 AM! Drink water and smile.")
                },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White,
                  focusedBorderColor = SunriseOrange,
                  unfocusedBorderColor = TwilightBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )
            }
          }

          // 7. Wake-Up Challenge Mission
          Column {
            Text(
              text = "WAKE-UP CHALLENGE MISSION",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SunriseAmber,
              letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            val challenges = listOf(
              "NONE" to ("Simple Dismiss" to Icons.Default.NotificationsActive),
              "MATH" to ("Math Quiz" to Icons.Default.Psychology),
              "BARCODE" to ("Barcode / QR" to Icons.Default.QrCodeScanner),
              "SHAKE" to ("Shake Phone" to Icons.Default.ScreenRotation),
              "AFFIRMATION" to ("Affirmation" to Icons.Default.SelfImprovement)
            )

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
              challenges.forEach { (code, pair) ->
                val (title, icon) = pair
                val isSelected = challengeType.equals(code, ignoreCase = true)
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    challengeType = code
                    if (code == "BARCODE" && missionTarget.isBlank()) {
                      missionTarget = "890123456789"
                    }
                  },
                  leadingIcon = {
                    Icon(
                      icon,
                      contentDescription = null,
                      tint = if (isSelected) Color.White else TextSecondaryDark,
                      modifier = Modifier.size(16.dp)
                    )
                  },
                  label = { Text(title) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SunriseOrange,
                    selectedLabelColor = Color.White,
                    containerColor = TwilightSurface,
                    labelColor = TextSecondaryDark
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = TwilightBorder,
                    selectedBorderColor = SunriseOrange
                  )
                )
              }
            }

            // Mission Configuration Panels
            when (challengeType.uppercase()) {
              "BARCODE" -> {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                  colors = CardDefaults.cardColors(containerColor = TwilightSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Physical Barcode / QR Wake Mission",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF59E0B)
                      )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Forces you out of bed to scan an item in your bathroom or kitchen to shut off the alarm.",
                      fontSize = 11.sp,
                      color = TextSecondaryDark,
                      lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Target Item Barcode Preset:", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                      listOf(
                        "Bathroom Toothpaste" to "890123456789",
                        "Kitchen Coffee" to "789456123012",
                        "Water Bottle" to "555123456780"
                      ).forEach { (presetLabel, presetCode) ->
                        val isPresetSelected = missionTarget == presetCode
                        FilterChip(
                          selected = isPresetSelected,
                          onClick = { missionTarget = presetCode },
                          label = { Text(presetLabel, fontSize = 11.sp) },
                          colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFF59E0B),
                            selectedLabelColor = Color.Black
                          )
                        )
                      }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                      value = missionTarget,
                      onValueChange = { missionTarget = it },
                      label = { Text("Target Barcode / Verification Code", fontSize = 11.sp) },
                      placeholder = { Text("e.g. 890123456789") },
                      singleLine = true,
                      modifier = Modifier.fillMaxWidth(),
                      colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SunriseOrange,
                        unfocusedBorderColor = TwilightBorder
                      )
                    )
                  }
                }
              }
              "MATH" -> {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                  colors = CardDefaults.cardColors(containerColor = TwilightSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6)),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text("🧠 Math Mission Difficulty", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF60A5FA))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Stimulates cognitive faculties to prevent falling back asleep.", fontSize = 11.sp, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      listOf("EASY" to "Easy (2-digit sum)", "NORMAL" to "Normal (2-digit +)", "HARD" to "Hard (Multiplication)").forEach { (diff, diffLabel) ->
                        val isSel = missionTarget.equals(diff, ignoreCase = true) || (missionTarget.isBlank() && diff == "NORMAL")
                        FilterChip(
                          selected = isSel,
                          onClick = { missionTarget = diff },
                          label = { Text(diffLabel, fontSize = 11.sp) },
                          colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF3B82F6),
                            selectedLabelColor = Color.White
                          )
                        )
                      }
                    }
                  }
                }
              }
              "SHAKE" -> {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                  colors = CardDefaults.cardColors(containerColor = TwilightSurface),
                  border = androidx.compose.foundation.BorderStroke(1.dp, SunriseOrange),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text("📱 Shake Mission Intensity", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SunriseAmber)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Physical movement gets blood circulating immediately.", fontSize = 11.sp, color = TextSecondaryDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      listOf("15" to "15 Shakes", "25" to "25 Shakes", "40" to "40 Shakes").forEach { (shakes, shakeLabel) ->
                        val isSel = missionTarget == shakes || (missionTarget.isBlank() && shakes == "15")
                        FilterChip(
                          selected = isSel,
                          onClick = { missionTarget = shakes },
                          label = { Text(shakeLabel, fontSize = 11.sp) },
                          colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SunriseOrange,
                            selectedLabelColor = Color.White
                          )
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // 8. Alarm Sound & Behavior
          Column {
            Text(
              text = "ALARM SOUND & BEHAVIOR",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SunriseAmber,
              letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // A. Custom Sound File Section
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (customSoundUri != null) TwilightSurface else Color(0xFF161F2E)
              ),
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (customSoundUri != null) SunriseAmber.copy(alpha = 0.6f) else TwilightBorder
              ),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                if (customSoundUri != null) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.weight(1f)
                    ) {
                      Icon(
                        Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = SunriseAmber,
                        modifier = Modifier.size(20.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Column {
                        Text(
                          text = customSoundName ?: "Custom Sound",
                          color = Color.White,
                          fontSize = 13.sp,
                          fontWeight = FontWeight.SemiBold,
                          maxLines = 1,
                          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                          text = "Custom audio selected as alarm sound",
                          color = SunriseAmber,
                          fontSize = 11.sp
                        )
                      }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      // Play preview
                      OutlinedButton(
                        onClick = {
                          if (isPlayingCustomSound) {
                            AudioMessageManager.stopPreview()
                            isPlayingCustomSound = false
                          } else {
                            AudioMessageManager.playPreview(customSoundUri!!) {
                              isPlayingCustomSound = false
                            }
                            isPlayingCustomSound = true
                          }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseAmber),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.5f)),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                      ) {
                        Icon(
                          if (isPlayingCustomSound) Icons.Default.Stop else Icons.Default.PlayArrow,
                          contentDescription = null,
                          modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPlayingCustomSound) "Stop" else "Listen", fontSize = 11.sp)
                      }

                      // Remove
                      IconButton(
                        onClick = {
                          AudioMessageManager.stopPreview()
                          isPlayingCustomSound = false
                          customSoundUri = null
                          customSoundName = null
                        },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(
                          Icons.Default.Delete,
                          contentDescription = "Remove custom sound",
                          tint = Color(0xFF94A3B8),
                          modifier = Modifier.size(16.dp)
                        )
                      }
                    }
                  }
                } else {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(
                        text = "Upload Custom Sound",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                      )
                      Text(
                        text = "Choose any .mp3, .wav, or .m4a file from device",
                        color = TextSecondaryDark,
                        fontSize = 11.sp
                      )
                    }

                    OutlinedButton(
                      onClick = {
                        soundPickerLauncher.launch("audio/*")
                      },
                      shape = RoundedCornerShape(10.dp),
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = SunriseAmber),
                      border = androidx.compose.foundation.BorderStroke(1.dp, SunriseAmber.copy(alpha = 0.5f)),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                      Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Upload", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // B. Predefined Pleasant & Energizing Tones
            Text(
              text = if (customSoundUri != null) "PREDEFINED TONES (Tap to switch from custom sound)" else "PREDEFINED TONES",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = TextSecondaryDark,
              letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              ToneGenerator.PRESETS.forEach { preset ->
                val isSelected = (customSoundUri == null && soundTone.equals(preset.id, ignoreCase = true))
                val isPlayingThis = playingToneId == preset.id

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(
                      if (isSelected) SunriseOrange.copy(alpha = 0.15f) else TwilightSurface,
                      RoundedCornerShape(12.dp)
                    )
                    .border(
                      1.dp,
                      if (isSelected) SunriseOrange else TwilightBorder,
                      RoundedCornerShape(12.dp)
                    )
                    .clickable {
                      customSoundUri = null
                      customSoundName = null
                      soundTone = preset.id
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                  ) {
                    Icon(
                      Icons.Default.MusicNote,
                      contentDescription = null,
                      tint = if (isSelected) SunriseAmber else TextSecondaryDark,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = preset.name,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else TextPrimaryDark
                      )
                      Text(
                        text = "${preset.category} • ${preset.description}",
                        fontSize = 10.sp,
                        color = if (preset.category == "Energizing") SunriseAmber else Color(0xFF7DD3FC),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                      )
                    }
                  }

                  // Preview Tone button
                  IconButton(
                    onClick = {
                      if (isPlayingThis) {
                        previewToneGen.stop()
                        playingToneId = null
                      } else {
                        previewToneGen.stop()
                        AudioMessageManager.stopPreview()
                        playingToneId = preset.id
                        previewToneGen.startPlaying(preset.id, loop = false)
                      }
                    },
                    modifier = Modifier.size(32.dp)
                  ) {
                    Icon(
                      if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                      contentDescription = "Preview tone",
                      tint = if (isPlayingThis) Color(0xFFEF4444) else SunriseAmber,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Vibrate Switch & Snooze duration
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "Vibrate on ring", color = Color.White, fontSize = 14.sp)
              Switch(
                checked = vibrate,
                onCheckedChange = { vibrate = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = SunriseOrange
                )
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = "Snooze Duration", color = Color.White, fontSize = 14.sp)
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 10, 15).forEach { min ->
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .background(
                        if (snoozeMinutes == min) SunriseOrange else TwilightBorder,
                        RoundedCornerShape(8.dp)
                      )
                      .clickable { snoozeMinutes = min }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text(
                      text = "${min}m",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (snoozeMinutes == min) Color.White else TextSecondaryDark
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))
        }

        // Bottom Action Buttons: Cancel and Save
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = {
              onStopVoicePreview()
              previewToneGen.stop()
              AudioMessageManager.stopPreview()
              onDismissRequest()
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondaryDark),
            border = androidx.compose.foundation.BorderStroke(1.dp, TwilightBorder),
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("dialog_cancel_button")
          ) {
            Text("Cancel", fontSize = 16.sp)
          }

          Button(
            onClick = {
              onStopVoicePreview()
              previewToneGen.stop()
              AudioMessageManager.stopPreview()

              val effectiveGreeting = if (customGreeting.isNotBlank()) {
                customGreeting
              } else {
                PersonaPresets.getById(personaId).defaultScript
              }

              val toSave = initialAlarm?.copy(
                hour = hour24,
                minute = minute,
                label = label.trim().ifBlank { "Morning Wake Up" },
                daysOfWeek = daysOfWeek,
                personaId = personaId,
                customGreeting = effectiveGreeting,
                challengeType = challengeType,
                soundTone = soundTone,
                customSoundUri = customSoundUri,
                customSoundName = customSoundName,
                isSmartAlarm = isSmartAlarm,
                smartWindowMinutes = smartWindowMinutes,
                audioMessageUri = audioMessageUri,
                displayMessage = displayMessage.trim(),
                vibrate = vibrate,
                snoozeMinutes = snoozeMinutes,
                missionTarget = missionTarget,
                isEnabled = true
              ) ?: AlarmEntity(
                hour = hour24,
                minute = minute,
                label = label.trim().ifBlank { "Morning Wake Up" },
                daysOfWeek = daysOfWeek,
                personaId = personaId,
                customGreeting = effectiveGreeting,
                challengeType = challengeType,
                soundTone = soundTone,
                customSoundUri = customSoundUri,
                customSoundName = customSoundName,
                isSmartAlarm = isSmartAlarm,
                smartWindowMinutes = smartWindowMinutes,
                audioMessageUri = audioMessageUri,
                displayMessage = displayMessage.trim(),
                vibrate = vibrate,
                snoozeMinutes = snoozeMinutes,
                missionTarget = missionTarget,
                isEnabled = true
              )

              onSave(toSave)
            },
            colors = ButtonDefaults.buttonColors(containerColor = SunriseOrange),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("dialog_save_alarm_button")
          ) {
            Text("Save Alarm", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
          }
        }
      }
    }
  }
}

private fun calculateHour24(displayHour12: Int, isAm: Boolean): Int {
  return when {
    isAm && displayHour12 == 12 -> 0
    isAm -> displayHour12
    !isAm && displayHour12 == 12 -> 12
    else -> displayHour12 + 12
  }
}
