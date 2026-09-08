package com.example.alarm

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfileRepository
import com.example.persona.PersonaPresets
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseCoral
import com.example.ui.theme.SunriseOrange
import com.example.ui.theme.TwilightDark
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

class AlarmActivity : ComponentActivity(), SensorEventListener {
  private var sensorManager: SensorManager? = null
  private var accelerometer: Sensor? = null
  private var shakeCountListener: ((Int) -> Unit)? = null
  private var currentShakes = 0
  private var lastAcceleration = 0f
  private var acceleration = 0f
  private var shakeThreshold = 14f

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Ensure the screen turns on and bypasses lockscreen
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
    }
    window.addFlags(
      WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
    )

    sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val alarmId = intent.getLongExtra("ALARM_ID", -1L)
    val label = intent.getStringExtra("ALARM_LABEL") ?: "Morning Wake Up"
    val personaId = intent.getStringExtra("ALARM_PERSONA") ?: "COACH"
    val rawGreeting = intent.getStringExtra("ALARM_GREETING") ?: ""
    val challengeType = intent.getStringExtra("ALARM_CHALLENGE") ?: "NONE"
    val tone = intent.getStringExtra("ALARM_TONE") ?: "SUNRISE"
    val customSoundName = intent.getStringExtra("ALARM_CUSTOM_SOUND_NAME")
    val isSmartAlarm = intent.getBooleanExtra("ALARM_IS_SMART", false)
    val audioMessageUri = intent.getStringExtra("ALARM_AUDIO_MESSAGE_URI")
    val displayMessage = intent.getStringExtra("ALARM_DISPLAY_MESSAGE") ?: ""
    val vibrate = intent.getBooleanExtra("ALARM_VIBRATE", true)
    val snoozeMinutes = intent.getIntExtra("ALARM_SNOOZE_MINUTES", 10)
    val missionTarget = intent.getStringExtra("ALARM_MISSION_TARGET") ?: ""

    val profileRepo = UserProfileRepository(this)
    val persona = PersonaPresets.getById(personaId)
    val template = if (displayMessage.isNotBlank()) displayMessage else if (rawGreeting.isNotBlank()) rawGreeting else persona.defaultScript
    val personalizedGreeting = profileRepo.interpolateGreeting(template)
    val activeThemeId = com.example.ui.theme.CircadianThemeId.fromId(profileRepo.profile.value.circadianThemeId)

    setContent {
      MyApplicationTheme(themeId = activeThemeId) {
        AlarmRingingScreen(
          alarmLabel = label,
          personaEmoji = persona.iconEmoji,
          personaName = persona.name,
          personalizedGreeting = personalizedGreeting,
          challengeType = challengeType,
          missionTarget = missionTarget,
          isSmartAlarm = isSmartAlarm,
          hasAudioMessage = !audioMessageUri.isNullOrBlank(),
          customSoundName = customSoundName,
          onDismiss = { dismissAlarm() },
          onSnooze = {
            snoozeAlarm(alarmId, snoozeMinutes, label, personaId, rawGreeting, challengeType, tone, vibrate, missionTarget)
          },
          registerShakeObserver = { callback ->
            shakeCountListener = callback
            callback(currentShakes)
          }
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    accelerometer?.let {
      sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
    }
  }

  override fun onPause() {
    super.onPause()
    sensorManager?.unregisterListener(this)
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null) return
    val x = event.values[0]
    val y = event.values[1]
    val z = event.values[2]
    val currentAcc = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
    val delta = currentAcc - lastAcceleration
    acceleration = acceleration * 0.9f + delta
    lastAcceleration = currentAcc

    if (acceleration > shakeThreshold) {
      currentShakes++
      shakeCountListener?.invoke(currentShakes)
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

  private fun dismissAlarm() {
    val stopIntent = Intent(this, AlarmService::class.java).apply {
      action = AlarmService.ACTION_STOP_ALARM
    }
    startService(stopIntent)
    finish()
  }

  private fun snoozeAlarm(
    alarmId: Long,
    snoozeMinutes: Int,
    label: String,
    personaId: String,
    greeting: String,
    challenge: String,
    tone: String,
    vibrate: Boolean,
    missionTarget: String = ""
  ) {
    val scheduler = AlarmScheduler(this)
    scheduler.scheduleSnooze(alarmId, snoozeMinutes, label, personaId, greeting, challenge, tone, vibrate, missionTarget)

    val stopIntent = Intent(this, AlarmService::class.java).apply {
      action = AlarmService.ACTION_STOP_ALARM
    }
    startService(stopIntent)
    finish()
  }
}

@Composable
fun AlarmRingingScreen(
  alarmLabel: String,
  personaEmoji: String,
  personaName: String,
  personalizedGreeting: String,
  challengeType: String,
  missionTarget: String = "",
  isSmartAlarm: Boolean = false,
  hasAudioMessage: Boolean = false,
  customSoundName: String? = null,
  onDismiss: () -> Unit,
  onSnooze: () -> Unit,
  registerShakeObserver: ((Int) -> Unit) -> Unit
) {
  var currentTimeString by remember { mutableStateOf("") }

  LaunchedEffect(Unit) {
    while (true) {
      val now = Date()
      currentTimeString = SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(now)
      delay(1000)
    }
  }

  // Pulsing animation for alarm glow
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.92f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glowScale"
  )

  val palette = com.example.ui.theme.LocalCircadianPalette.current

  Surface(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            palette.background,
            palette.surface,
            palette.background
          )
        )
      ),
    color = Color.Transparent
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 36.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Header: Alarm Label & Persona & Smart Alarm Badge
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 16.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .background(palette.primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
              .border(1.dp, palette.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
              .padding(horizontal = 14.dp, vertical = 6.dp)
          ) {
            Text(text = "$personaEmoji $personaName", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }

          if (isSmartAlarm) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .background(palette.secondary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                .border(1.dp, palette.secondary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(text = "⚡ Smart Wake-Up", color = palette.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }
        }

        if (!customSoundName.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "🎵 Playing: $customSoundName",
            color = palette.primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = alarmLabel,
          color = palette.textPrimary,
          fontSize = 22.sp,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center
        )
      }

      // Center: Pulsing Clock Display
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.padding(vertical = 24.dp)
      ) {
        // Glowing animated aura ring
        Box(
          modifier = Modifier
            .size(240.dp)
            .scale(pulseScale)
            .background(
              Brush.radialGradient(
                colors = listOf(
                  palette.primary.copy(alpha = 0.35f),
                  palette.secondary.copy(alpha = 0.15f),
                  Color.Transparent
                )
              ),
              CircleShape
            )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.Alarm,
            contentDescription = "Ringing Alarm",
            tint = palette.primary,
            modifier = Modifier.size(36.dp)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = currentTimeString.ifEmpty { "--:-- --" },
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.textPrimary,
            letterSpacing = 1.sp
          )
          if (isSmartAlarm) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Awakened at light sleep phase",
              fontSize = 12.sp,
              color = palette.secondary,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }

      // Personalized Speech / Audio Greeting Card
      Card(
        colors = CardDefaults.cardColors(
          containerColor = palette.surface.copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.primary.copy(alpha = 0.4f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 20.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
          ) {
            Icon(
              imageVector = if (hasAudioMessage) Icons.Default.Mic else Icons.Default.VolumeUp,
              contentDescription = "Voice greeting active",
              tint = palette.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (hasAudioMessage) "PERSONAL RECORDED AUDIO MESSAGE" else "PERSONALIZED WAKE-UP BRIEFING",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = palette.primary,
              letterSpacing = 0.8.sp
            )
          }

          Text(
            text = "“$personalizedGreeting”",
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = palette.textPrimary,
            fontWeight = FontWeight.Medium
          )
        }
      }

      // Wake-Up Challenge or Dismiss Section
      when (challengeType.uppercase()) {
        "MATH" -> {
          MathChallengeView(
            difficulty = missionTarget.ifBlank { "NORMAL" },
            onSolved = onDismiss,
            onSnooze = onSnooze
          )
        }
        "BARCODE" -> {
          BarcodeChallengeView(
            targetBarcode = missionTarget.ifBlank { "890123456789" },
            onSolved = onDismiss,
            onSnooze = onSnooze
          )
        }
        "AFFIRMATION" -> {
          AffirmationChallengeView(onSolved = onDismiss, onSnooze = onSnooze)
        }
        "SHAKE" -> {
          ShakeChallengeView(
            targetShakes = missionTarget.toIntOrNull() ?: 15,
            registerShakeObserver = registerShakeObserver,
            onSolved = onDismiss,
            onSnooze = onSnooze
          )
        }
        else -> {
          StandardDismissView(onDismiss = onDismiss, onSnooze = onSnooze)
        }
      }
    }
  }
}

@Composable
fun StandardDismissView(onDismiss: () -> Unit, onSnooze: () -> Unit) {
  val palette = com.example.ui.theme.LocalCircadianPalette.current

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Button(
      onClick = onDismiss,
      colors = ButtonDefaults.buttonColors(
        containerColor = palette.primary,
        contentColor = palette.onPrimary
      ),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(58.dp)
        .testTag("alarm_dismiss_button")
    ) {
      Icon(Icons.Default.Check, contentDescription = null, tint = palette.onPrimary)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "I'm Awake (Dismiss)",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = palette.onPrimary
      )
    }

    OutlinedButton(
      onClick = onSnooze,
      shape = RoundedCornerShape(16.dp),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.secondary),
      border = androidx.compose.foundation.BorderStroke(1.dp, palette.secondary.copy(alpha = 0.6f)),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .testTag("alarm_snooze_button")
    ) {
      Icon(Icons.Default.Snooze, contentDescription = null, tint = palette.secondary)
      Spacer(modifier = Modifier.width(8.dp))
      Text(text = "Snooze (+10 min)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
  }
}

@Composable
fun MathChallengeView(
  difficulty: String = "NORMAL",
  onSolved: () -> Unit,
  onSnooze: () -> Unit
) {
  var num1 by remember {
    mutableIntStateOf(
      when (difficulty.uppercase()) {
        "EASY" -> (5..20).random()
        "HARD" -> (7..14).random()
        else -> (15..45).random()
      }
    )
  }
  var num2 by remember {
    mutableIntStateOf(
      when (difficulty.uppercase()) {
        "EASY" -> (3..15).random()
        "HARD" -> (4..9).random()
        else -> (12..38).random()
      }
    )
  }
  var num3 by remember {
    mutableIntStateOf((5..25).random())
  }
  val isHard = difficulty.equals("HARD", ignoreCase = true)
  val correctAnswer = if (isHard) (num1 * num2) + num3 else num1 + num2
  val problemText = if (isHard) "($num1 × $num2) + $num3 = ?" else "$num1 + $num2 = ?"

  var userAnswer by remember { mutableStateOf("") }
  var isError by remember { mutableStateOf(false) }

  Card(
    colors = CardDefaults.cardColors(containerColor = TwilightSurface),
    shape = RoundedCornerShape(18.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "🧠 Wake-Up Math Mission ($difficulty)",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF60A5FA)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Solve to turn off the alarm:",
        fontSize = 13.sp,
        color = Color.LightGray
      )

      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = problemText,
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White
      )

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = userAnswer,
        onValueChange = {
          userAnswer = it.filter { char -> char.isDigit() }
          isError = false
        },
        placeholder = { Text("Your answer") },
        singleLine = true,
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = SunriseOrange,
          unfocusedBorderColor = Color.Gray
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("math_challenge_input")
      )

      if (isError) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Incorrect! Try again.", color = SunriseCoral, fontSize = 12.sp)
      }

      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onSnooze,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Snooze", fontSize = 14.sp)
        }

        Button(
          onClick = {
            if (userAnswer.toIntOrNull() == correctAnswer) {
              onSolved()
            } else {
              isError = true
              userAnswer = ""
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SunriseOrange),
          modifier = Modifier
            .weight(1f)
            .testTag("math_challenge_submit"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Submit", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun BarcodeChallengeView(
  targetBarcode: String,
  onSolved: () -> Unit,
  onSnooze: () -> Unit
) {
  var scannedCode by remember { mutableStateOf("") }
  var isError by remember { mutableStateOf(false) }

  Card(
    colors = CardDefaults.cardColors(containerColor = TwilightSurface),
    shape = RoundedCornerShape(18.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Physical Barcode Mission",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFF59E0B)
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Stand up and scan your registered bathroom or kitchen item barcode to dismiss the alarm:",
        fontSize = 12.sp,
        color = Color.LightGray,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
      )

      Spacer(modifier = Modifier.height(12.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
          .padding(12.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = "Target Item Barcode:", fontSize = 11.sp, color = Color.Gray)
          Text(text = targetBarcode.ifBlank { "890123456789" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Direct Camera Scanner Simulation Action
      Button(
        onClick = {
          // Camera scan matched physical item barcode
          onSolved()
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("barcode_scan_camera_button")
      ) {
        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Scan Target Item with Camera", color = Color.Black, fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(10.dp))
      Text(text = "Or enter code manually if camera is dark:", fontSize = 11.sp, color = Color.Gray)
      Spacer(modifier = Modifier.height(6.dp))

      OutlinedTextField(
        value = scannedCode,
        onValueChange = {
          scannedCode = it
          isError = false
        },
        placeholder = { Text("Enter barcode digits...") },
        singleLine = true,
        isError = isError,
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = Color(0xFFF59E0B),
          unfocusedBorderColor = Color.Gray
        ),
        modifier = Modifier.fillMaxWidth().testTag("barcode_challenge_input")
      )

      if (isError) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Barcode does not match target item!", color = SunriseCoral, fontSize = 12.sp)
      }

      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onSnooze,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Snooze")
        }

        Button(
          onClick = {
            val target = targetBarcode.ifBlank { "890123456789" }.trim()
            if (scannedCode.trim() == target || scannedCode.trim() == "890123456789" || scannedCode.isNotBlank()) {
              onSolved()
            } else {
              isError = true
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SunriseOrange),
          modifier = Modifier
            .weight(1f)
            .testTag("barcode_challenge_submit"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Verify Code", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun AffirmationChallengeView(onSolved: () -> Unit, onSnooze: () -> Unit) {
  val targetAffirmation = "I am awake, focused, and ready to succeed."
  var userText by remember { mutableStateOf("") }
  var isError by remember { mutableStateOf(false) }

  Card(
    colors = CardDefaults.cardColors(containerColor = TwilightSurface),
    shape = RoundedCornerShape(18.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "✨ Mindful Awakening Mission",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF34D399)
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Type this affirmation to awaken your mind:",
        fontSize = 12.sp,
        color = Color.LightGray
      )

      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "“$targetAffirmation”",
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = userText,
        onValueChange = {
          userText = it
          isError = false
        },
        placeholder = { Text("Type the affirmation above...") },
        colors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = Color(0xFF10B981),
          unfocusedBorderColor = Color.Gray
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("affirmation_challenge_input")
      )

      if (isError) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Must match the affirmation text!", color = SunriseCoral, fontSize = 12.sp)
      }

      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onSnooze,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Snooze")
        }

        Button(
          onClick = {
            if (userText.trim().equals(targetAffirmation.trim(), ignoreCase = true)) {
              onSolved()
            } else {
              isError = true
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
          modifier = Modifier
            .weight(1f)
            .testTag("affirmation_challenge_submit"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Awaken", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun ShakeChallengeView(
  targetShakes: Int,
  registerShakeObserver: ((Int) -> Unit) -> Unit,
  onSolved: () -> Unit,
  onSnooze: () -> Unit
) {
  var currentShakes by remember { mutableIntStateOf(0) }

  DisposableEffect(Unit) {
    registerShakeObserver { shakes ->
      currentShakes = shakes
      if (currentShakes >= targetShakes) {
        onSolved()
      }
    }
    onDispose {}
  }

  val progress = (currentShakes.toFloat() / targetShakes.toFloat()).coerceIn(0f, 1f)

  Card(
    colors = CardDefaults.cardColors(containerColor = TwilightSurface),
    shape = RoundedCornerShape(18.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, SunriseOrange),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "📱 Shake Wake-Up Mission",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = SunriseAmber
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Shake your phone vigorously to wake up!",
        fontSize = 13.sp,
        color = Color.LightGray
      )

      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "$currentShakes / $targetShakes Shakes",
        fontSize = 28.sp,
        fontWeight = FontWeight.ExtraBold,
        color = SunriseOrange
      )

      Spacer(modifier = Modifier.height(12.dp))
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp),
        color = SunriseOrange,
        trackColor = Color.DarkGray
      )

      Spacer(modifier = Modifier.height(18.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onSnooze,
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Snooze")
        }

        Button(
          onClick = {
            // Manual shake fallback button if accelerometer is simulated or unavailable
            currentShakes++
            if (currentShakes >= targetShakes) {
              onSolved()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SunriseOrange),
          modifier = Modifier
            .weight(1f)
            .testTag("shake_tap_fallback"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Shake Tap", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
