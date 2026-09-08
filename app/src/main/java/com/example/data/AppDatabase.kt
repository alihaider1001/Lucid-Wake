package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [AlarmEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
  abstract fun alarmDao(): AlarmDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "personalized_alarm_database"
        )
        .fallbackToDestructiveMigration()
        .addCallback(object : Callback() {
          override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Prepopulate with a helpful default personalized alarm
            CoroutineScope(Dispatchers.IO).launch {
              INSTANCE?.alarmDao()?.insertAlarm(
                AlarmEntity(
                  hour = 7,
                  minute = 0,
                  label = "Morning Kickstart",
                  isEnabled = true,
                  daysOfWeek = "WEEKDAYS",
                  personaId = "COACH",
                  customGreeting = "Rise and shine {name}! Today is a brand new opportunity. Remember your goal: {goal}. Let's make every minute count!",
                  challengeType = "MATH",
                  soundTone = "SUNRISE",
                  vibrate = true,
                  snoozeMinutes = 10
                )
              )
            }
          }
        })
        .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
