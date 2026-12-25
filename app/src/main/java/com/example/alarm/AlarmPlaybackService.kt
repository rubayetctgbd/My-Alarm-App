package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.MyAlarmApp
import com.example.R
import com.example.data.CategoryCatalog
import com.example.data.LocalizationUtils
import com.example.data.VoiceGender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AlarmPlaybackService : Service() {
    companion object {
        const val CHANNEL_ALARM_ID = "my_alarm_ringing_channel"
        const val CHANNEL_ADVANCE_ID = "my_alarm_advance_channel"
        const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.example.myalarm.SERVICE_STOP"
        const val ACTION_REPLAY = "com.example.myalarm.SERVICE_REPLAY"
        private const val MAX_VOICE_REPEATS = 3

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val alarmChannel = NotificationChannel(
                    CHANNEL_ALARM_ID,
                    context.getString(R.string.notification_channel_alarm_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_alarm_desc)
                    enableVibration(true)
                    setSound(null, null) // Spoken Bengali voice handles sound cleanly
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                val advanceChannel = NotificationChannel(
                    CHANNEL_ADVANCE_ID,
                    context.getString(R.string.notification_channel_advance_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_advance_desc)
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(alarmChannel)
                nm.createNotificationChannel(advanceChannel)
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var voiceEngine: BengaliVoiceEngine? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var currentRepeatCount = 0
    private var repeatRunnable: Runnable? = null

    private var lastTitle: String = ""
    private var lastMessage: String = ""
    private var lastGender: VoiceGender = VoiceGender.FEMALE
    private var lastSpeed: Float = 0.92f
    private var lastVolume: Float = 1.0f
    private var lastPreferredVoice: String = ""
    private var lastShouldRepeat: Boolean = true
    private var lastLangCode: String = "bn"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannels(this)
        voiceEngine = BengaliVoiceEngine(this)
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as? Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            ACTION_REPLAY -> {
                currentRepeatCount = 0
                if (lastMessage.isNotBlank()) {
                    speakOnce()
                }
                return START_NOT_STICKY
            }
        }

        val reminderId = intent?.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L) ?: -1L
        val isAdvance = intent?.getBooleanExtra(AlarmScheduler.EXTRA_IS_ADVANCE, false) ?: false
        val advanceDays = intent?.getIntExtra(AlarmScheduler.EXTRA_ADVANCE_DAYS, 0) ?: 0

        if (reminderId <= 0L) {
            stopSelf()
            return START_NOT_STICKY
        }

        val initialNotif = buildAlarmNotification(
            reminderId = reminderId,
            title = "My Alarm",
            subtitle = "রিমাইন্ডার বেজেছে",
            isAdvance = isAdvance,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                initialNotif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
            )
        } else {
            startForeground(NOTIFICATION_ID, initialNotif)
        }

        serviceScope.launch {
            val app = application as MyAlarmApp
            val reminder = app.container.repository.getReminderById(reminderId)
            val settings = app.container.settingsDataStore.getSettingsOnce()
            if (reminder == null) {
                stopPlaybackAndSelf()
                return@launch
            }

            val lang = settings.language
            lastLangCode = lang.code
            val categoryName = CategoryCatalog.categoryById(reminder.categoryId).name(lang)
            val timeStr = LocalizationUtils.formatTime(reminder.hour, reminder.minute, lang)
            val subtitle = if (isAdvance) {
                "অগ্রিম রিমাইন্ডার • $categoryName"
            } else {
                "$timeStr • $categoryName"
            }

            lastTitle = reminder.title
            lastMessage = LocalizationUtils.buildVoiceMessageForReminder(
                reminder = reminder,
                lang = lang,
                isAdvanceAlert = isAdvance,
                advanceDaysBefore = advanceDays,
            )
            lastGender = VoiceGender.fromName(reminder.voiceGender)
            lastSpeed = reminder.voiceSpeed
            lastVolume = reminder.voiceVolume
            lastPreferredVoice = reminder.preferredVoiceName.ifBlank {
                if (lastGender == VoiceGender.MALE) settings.preferredMaleVoiceName else settings.preferredFemaleVoiceName
            }
            lastShouldRepeat = reminder.repeatVoiceEnabled && !isAdvance
            currentRepeatCount = 0

            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(
                NOTIFICATION_ID,
                buildAlarmNotification(reminderId, reminder.title, subtitle, isAdvance),
            )

            if (settings.vibrationEnabled) {
                startGentleVibration()
            }

            speakOnce()

            // Auto-open full screen AlarmActivity if allowed
            if (!isAdvance) {
                try {
                    val activityIntent = Intent(this@AlarmPlaybackService, AlarmActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        putExtra(AlarmScheduler.EXTRA_REMINDER_ID, reminderId)
                        putExtra(AlarmScheduler.EXTRA_IS_ADVANCE, false)
                    }
                    startActivity(activityIntent)
                } catch (_: Exception) {
                    // Full-screen notification intent serves as safe fallback on Android 14+
                }
            }
        }

        return START_NOT_STICKY
    }

    private fun speakOnce() {
        val lang = com.example.data.AppLanguage.fromCode(lastLangCode)
        voiceEngine?.speak(
            text = lastMessage,
            gender = lastGender,
            speed = lastSpeed,
            volume = lastVolume,
            preferredVoiceName = lastPreferredVoice,
            lang = lang,
            useAlarmStream = true,
            onComplete = {
                currentRepeatCount++
                if (lastShouldRepeat && currentRepeatCount < MAX_VOICE_REPEATS) {
                    repeatRunnable?.let { handler.removeCallbacks(it) }
                    val next = Runnable { speakOnce() }
                    repeatRunnable = next
                    handler.postDelayed(next, 4_000L)
                } else {
                    stopVibration()
                }
            },
        )
    }

    private fun startGentleVibration() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val pattern = longArrayOf(0, 450, 350, 450, 1200)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            v.vibrate(pattern, -1)
        }
    }

    private fun stopVibration() {
        try {
            vibrator?.cancel()
        } catch (_: Exception) {
        }
    }

    private fun buildAlarmNotification(
        reminderId: Long,
        title: String,
        subtitle: String,
        isAdvance: Boolean,
    ): Notification {
        val fullScreenIntent = Intent(this, AlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(AlarmScheduler.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmScheduler.EXTRA_IS_ADVANCE, isAdvance)
        }
        val fullScreenPending = PendingIntent.getActivity(
            this,
            reminderId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val completeIntent = Intent(this, AlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_COMPLETE_ALARM
            putExtra(AlarmScheduler.EXTRA_REMINDER_ID, reminderId)
        }
        val completePending = PendingIntent.getBroadcast(
            this,
            (reminderId + 1000).toInt(),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val snoozeIntent = Intent(this, AlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_SNOOZE_ALARM
            putExtra(AlarmScheduler.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 10)
        }
        val snoozePending = PendingIntent.getBroadcast(
            this,
            (reminderId + 2000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channel = if (isAdvance) CHANNEL_ADVANCE_ID else CHANNEL_ALARM_ID
        val builder = NotificationCompat.Builder(this, channel)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(fullScreenPending)
            .addAction(0, "সম্পন্ন হয়েছে", completePending)
            .addAction(0, "১০ মি. পরে", snoozePending)

        if (!isAdvance) {
            builder.setFullScreenIntent(fullScreenPending, true)
                .setOngoing(true)
        }
        return builder.build()
    }

    private fun stopPlaybackAndSelf() {
        repeatRunnable?.let { handler.removeCallbacks(it) }
        stopVibration()
        voiceEngine?.stop()
        val nm = getSystemService(NotificationManager::class.java)
        nm?.cancel(NOTIFICATION_ID)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        repeatRunnable?.let { handler.removeCallbacks(it) }
        stopVibration()
        voiceEngine?.shutdown()
        serviceScope.cancel()
        super.onDestroy()
    }
}
