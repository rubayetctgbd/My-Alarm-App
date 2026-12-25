package com.example

import android.app.Application
import com.example.alarm.AlarmPlaybackService
import com.example.alarm.BengaliVoiceEngine
import com.example.data.AppDatabase
import com.example.data.ReminderRepository
import com.example.data.SettingsDataStore

class AppContainer(app: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(app) }
    val repository: ReminderRepository by lazy { ReminderRepository(app, database.reminderDao()) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(app) }
    val previewVoiceEngine: BengaliVoiceEngine by lazy { BengaliVoiceEngine(app) }
}

class MyAlarmApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        AlarmPlaybackService.ensureChannels(this)
    }
}
