package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
      Log.d("BootReceiver", "Device rebooted, rescheduling enabled alarms")
      val pendingResult = goAsync()
      CoroutineScope(Dispatchers.IO).launch {
        try {
          val database = AppDatabase.getDatabase(context)
          val enabledAlarms = database.alarmDao().getEnabledAlarms()
          val scheduler = AlarmScheduler(context)
          for (alarm in enabledAlarms) {
            scheduler.schedule(alarm)
          }
          Log.d("BootReceiver", "Successfully rescheduled ${enabledAlarms.size} alarms")
        } catch (e: Exception) {
          Log.e("BootReceiver", "Error rescheduling alarms on boot", e)
        } finally {
          pendingResult.finish()
        }
      }
    }
  }
}
