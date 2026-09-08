package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.alarm.AlarmService
import com.example.data.AppDatabase
import com.example.data.AlarmRepository
import com.example.data.ThemeUnlockRepository
import com.example.data.UserProfileRepository
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmApplication : Application() {
  val database by lazy { AppDatabase.getDatabase(this) }
  val alarmRepository by lazy { AlarmRepository(database.alarmDao()) }
  val userProfileRepository by lazy { UserProfileRepository(this) }
  val themeUnlockRepository by lazy { ThemeUnlockRepository(this) }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannels()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        MobileAds.initialize(this@AlarmApplication) {}
      } catch (e: Exception) {
        android.util.Log.e("AlarmApplication", "Failed to init MobileAds: ${e.message}")
      }
    }
  }

  private fun createNotificationChannels() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        AlarmService.CHANNEL_ID,
        "Active Alarm Notifications",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "High priority notifications for active alarms and voice wake-up"
        setBypassDnd(true)
        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        enableVibration(true)
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }
}
