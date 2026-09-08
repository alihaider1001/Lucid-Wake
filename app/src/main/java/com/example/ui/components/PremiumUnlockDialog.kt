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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * PremiumUnlockDialog
 *
 * An AdMob-compliant, OLED Dark themed dialog for unlocking premium circadian visual themes
 * in Lucid Wake via a rewarded video advertisement.
 *
 * AdMob Compliance:
 * - Completely transparent value exchange: clearly communicates that watching a 15-second
 *   rewarded video ad unlocks the selected environment for 24 hours.
 * - Primary CTA explicitly states "Watch Video & Unlock" with video indicator.
 * - Non-coercive dismissal with "Not Now" secondary action.
 *
 * @param isAdLoaded Determines if the rewarded ad is preloaded and ready to play.
 * @param themeNameToUnlock The display name of the premium theme (e.g. "OLED Deep Dark", "Muted Sage Green").
 * @param onWatchAdClick Invoked when the user confirms consent to view the rewarded video ad.
 * @param onDismiss Invoked when the dialog is dismissed or "Not Now" is clicked.
 */
@Composable
fun PremiumUnlockDialog(
  isAdLoaded: Boolean,
  themeNameToUnlock: String,
  onWatchAdClick: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  // Brand color constants
  val oledBlack = Color(0xFF000000)
  val warmAmber = Color(0xFFF59E0B)
  val warmAmberDark = Color(0xFFD97706)
  val softBlue = Color(0xFF38BDF8)
  val primaryText = Color(0xFFFFFFFF)
  val mutedText = Color(0xFFAAAAAA)
  val cardBorder = Color(0xFF1E293B)
  val subtleGlow = Color(0xFFF59E0B).copy(alpha = 0.15f)

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = oledBlack,
    shape = RoundedCornerShape(28.dp),
    modifier = modifier
      .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
      .testTag("premium_unlock_dialog"),
    icon = {
      // Premium Emblem: OLED black badge with amber/blue circadian geometric accents
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(68.dp)
          .background(
            brush = Brush.radialGradient(
              colors = listOf(subtleGlow, Color(0xFF0F172A), oledBlack)
            ),
            shape = CircleShape
          )
          .border(
            width = 1.5.dp,
            brush = Brush.linearGradient(
              listOf(warmAmber, softBlue.copy(alpha = 0.5f))
            ),
            shape = CircleShape
          )
      ) {
        // Shield + Lock Icon suggesting premium protected feature
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = warmAmber.copy(alpha = 0.25f),
            modifier = Modifier.size(38.dp)
          )
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Premium Locked Theme",
            tint = warmAmber,
            modifier = Modifier.size(22.dp)
          )
        }
      }
    },
    title = {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Unlock Lucid Premium",
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp
          ),
          color = primaryText,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        // AdMob Transparency Chip
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131A27))
            .border(1.dp, softBlue.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.Schedule,
              contentDescription = null,
              tint = softBlue,
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Rewarded Video • 24-Hour Access",
              color = softBlue,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "Watch a quick 15-second video to experience the full $themeNameToUnlock environment for 24 hours.",
          style = MaterialTheme.typography.bodyMedium.copy(
            lineHeight = 20.sp,
            fontSize = 14.sp
          ),
          color = mutedText,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Value exchange callout highlight
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0B111A))
            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .background(warmAmber, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Theme: $themeNameToUnlock",
              color = primaryText,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onWatchAdClick,
        enabled = isAdLoaded,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = warmAmber,
          contentColor = oledBlack,
          disabledContainerColor = Color(0xFF242424),
          disabledContentColor = Color(0xFF666666)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("watch_ad_button")
      ) {
        if (isAdLoaded) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              tint = oledBlack,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Watch Video & Unlock",
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              ),
              color = oledBlack
            )
          }
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
              color = Color(0xFF888888)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Loading Video Ad...",
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp
              ),
              color = Color(0xFF888888)
            )
          }
        }
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .testTag("dismiss_dialog_button")
      ) {
        Text(
          text = "Not Now",
          style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
          ),
          color = mutedText
        )
      }
    }
  )
}
