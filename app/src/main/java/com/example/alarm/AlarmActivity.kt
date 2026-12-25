package com.example.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.MyAlarmApp
import com.example.data.AppLanguage
import com.example.data.CategoryCatalog
import com.example.data.LocalizationUtils
import com.example.data.ReminderEntity
import com.example.data.ThemeMode
import com.example.data.VoiceGender
import com.example.ui.theme.LocalStatusColors
import com.example.ui.theme.MyAlarmTheme
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            )
        }
        enableEdgeToEdge()

        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        val app = application as MyAlarmApp

        setContent {
            var reminder by remember { mutableStateOf<ReminderEntity?>(null) }
            var lang by remember { mutableStateOf(AppLanguage.BN) }
            var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(reminderId) {
                val s = app.container.settingsDataStore.getSettingsOnce()
                lang = s.language
                themeMode = s.themeMode
                if (reminderId > 0L) {
                    reminder = app.container.repository.getReminderById(reminderId)
                }
            }

            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            MyAlarmTheme(darkTheme = darkTheme) {
                AlarmRingingScreen(
                    reminder = reminder,
                    lang = lang,
                    onReplayVoice = {
                        val replay = Intent(this@AlarmActivity, AlarmPlaybackService::class.java).apply {
                            action = AlarmPlaybackService.ACTION_REPLAY
                        }
                        try { startService(replay) } catch (_: Exception) {}
                    },
                    onComplete = {
                        stopPlaybackService()
                        scope.launch {
                            if (reminderId > 0L) app.container.repository.markCompleted(reminderId)
                            finish()
                        }
                    },
                    onSnooze = { mins ->
                        stopPlaybackService()
                        scope.launch {
                            if (reminderId > 0L) app.container.repository.snoozeReminder(reminderId, mins)
                            finish()
                        }
                    },
                    onDoLater = {
                        stopPlaybackService()
                        scope.launch {
                            if (reminderId > 0L) app.container.repository.snoozeReminder(reminderId, 60)
                            finish()
                        }
                    },
                    onDismissToday = {
                        stopPlaybackService()
                        scope.launch {
                            if (reminderId > 0L) app.container.repository.dismissForToday(reminderId)
                            finish()
                        }
                    },
                )
            }
        }
    }

    private fun stopPlaybackService() {
        val stopIntent = Intent(this, AlarmPlaybackService::class.java).apply {
            action = AlarmPlaybackService.ACTION_STOP
        }
        try {
            startService(stopIntent)
        } catch (_: Exception) {
        }
    }
}

@Composable
private fun AlarmRingingScreen(
    reminder: ReminderEntity?,
    lang: AppLanguage,
    onReplayVoice: () -> Unit,
    onComplete: () -> Unit,
    onSnooze: (Int) -> Unit,
    onDoLater: () -> Unit,
    onDismissToday: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val pulse = rememberInfiniteTransition(label = "bell_pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "bell_scale",
    )

    val title = reminder?.title ?: if (lang == AppLanguage.BN) "রিমাইন্ডার" else "Reminder"
    val categoryName = reminder?.let { CategoryCatalog.categoryById(it.categoryId).name(lang) } ?: ""
    val timeText = reminder?.let { LocalizationUtils.formatTime(it.hour, it.minute, lang) } ?: ""
    val voiceText = reminder?.let { LocalizationUtils.buildVoiceMessageForReminder(it, lang) } ?: ""
    val voiceGenderLabel = reminder?.let { VoiceGender.fromName(it.voiceGender).label(lang) } ?: ""

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (categoryName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(124.dp)
                    .scale(scale)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(46.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            if (timeText.isNotBlank()) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))

            if (voiceText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "“$voiceText”",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        TextButton(
                            onClick = onReplayVoice,
                            modifier = Modifier.testTag("alarm_replay_voice_button"),
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                if (lang == AppLanguage.BN) "আবার শুনুন ($voiceGenderLabel)" else "Replay ($voiceGenderLabel)",
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // 1. সম্পন্ন হয়েছে
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("alarm_complete_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = statusColors.completed),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.size(10.dp))
                Text(
                    text = if (lang == AppLanguage.BN) "সম্পন্ন হয়েছে" else "Mark Completed",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (lang == AppLanguage.BN) "পরে মনে করিয়ে দিন" else "Remind me later",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))

            // 2. ৫ মিনিট পরে, 3. ১০ মিনিট পরে
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledTonalButton(
                    onClick = { onSnooze(5) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_snooze_5_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (lang == AppLanguage.BN) "৫ মিনিট পরে" else "5 min later")
                }
                FilledTonalButton(
                    onClick = { onSnooze(10) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_snooze_10_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Snooze, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (lang == AppLanguage.BN) "১০ মিনিট পরে" else "10 min later")
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4. ৩০ মিনিট পরে, 5. পরে করব
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onSnooze(30) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_snooze_30_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(if (lang == AppLanguage.BN) "৩০ মিনিট পরে" else "30 min later")
                }
                OutlinedButton(
                    onClick = onDoLater,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("alarm_do_later_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(if (lang == AppLanguage.BN) "পরে করব" else "Do later")
                }
            }

            Spacer(Modifier.height(10.dp))

            // 6. আজকের জন্য বন্ধ
            TextButton(
                onClick = onDismissToday,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("alarm_dismiss_today_button"),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(
                    text = if (lang == AppLanguage.BN) "আজকের জন্য বন্ধ" else "Dismiss for today",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
