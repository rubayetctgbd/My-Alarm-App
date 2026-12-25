package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Man
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Woman
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alarm.AlarmScheduler
import com.example.alarm.VoiceEngineStatus
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.LocalizationUtils
import com.example.data.ThemeMode
import com.example.data.VoiceGender
import com.example.data.VoiceStyle
import com.example.ui.theme.LocalStatusColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    voiceStatus: VoiceEngineStatus,
    isSpeaking: Boolean,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDefaultGender: (VoiceGender) -> Unit,
    onSetDefaultStyle: (VoiceStyle) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetGreeting: (Boolean) -> Unit,
    onSetRepeatVoice: (Boolean) -> Unit,
    onSetVibration: (Boolean) -> Unit,
    onPreviewVoice: (String, VoiceGender) -> Unit,
    onStopVoice: () -> Unit,
    onRefreshVoices: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: (String) -> Unit,
    onDeleteAllData: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val statusColors = LocalStatusColors.current
    val lang = settings.language
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val exactAlarmAllowed = remember { AlarmScheduler.canScheduleExactAlarms(context) }
    val batteryIgnored = remember {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) {
                onImportBackupJson(content)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = if (lang == AppLanguage.BN) "সেটিংস ও ভয়েস" else "Settings & Voice",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Language
        item {
            SettingsCard(
                title = if (lang == AppLanguage.BN) "ভাষা (Language)" else "Language",
                icon = Icons.Rounded.Language,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLanguage.entries.forEach { l ->
                        FilterChip(
                            selected = settings.language == l,
                            onClick = { onSetLanguage(l) },
                            label = { Text(l.label) },
                            modifier = Modifier.testTag("settings_lang_${l.code}"),
                        )
                    }
                }
            }
        }

        // Theme Mode
        item {
            SettingsCard(
                title = if (lang == AppLanguage.BN) "থিম (আলো / অন্ধকার)" else "Appearance",
                icon = Icons.Rounded.Palette,
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.SYSTEM,
                        onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                        label = { Text(if (lang == AppLanguage.BN) "সিস্টেম" else "System") },
                    )
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.LIGHT,
                        onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                        label = { Text(if (lang == AppLanguage.BN) "হালকা মোড" else "Light") },
                    )
                    FilterChip(
                        selected = settings.themeMode == ThemeMode.DARK,
                        onClick = { onSetThemeMode(ThemeMode.DARK) },
                        label = { Text(if (lang == AppLanguage.BN) "ডার্ক মোড" else "Dark") },
                    )
                }
            }
        }

        // Voice Settings
        item {
            SettingsCard(
                title = if (lang == AppLanguage.BN) "বাংলা ভয়েস সেটিংস" else "Bengali Voice Settings",
                icon = Icons.Rounded.RecordVoiceOver,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = settings.defaultVoiceGender == VoiceGender.MALE,
                        onClick = { onSetDefaultGender(VoiceGender.MALE) },
                        label = { Text(VoiceGender.MALE.label(lang)) },
                        leadingIcon = { Icon(Icons.Rounded.Man, null, modifier = Modifier.size(18.dp)) },
                    )
                    FilterChip(
                        selected = settings.defaultVoiceGender == VoiceGender.FEMALE,
                        onClick = { onSetDefaultGender(VoiceGender.FEMALE) },
                        label = { Text(VoiceGender.FEMALE.label(lang)) },
                        leadingIcon = { Icon(Icons.Rounded.Woman, null, modifier = Modifier.size(18.dp)) },
                    )
                }

                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(VoiceStyle.SHORT, VoiceStyle.DETAILED).forEach { st ->
                        FilterChip(
                            selected = settings.defaultVoiceStyle == st,
                            onClick = { onSetDefaultStyle(st) },
                            label = { Text(st.label(lang)) },
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                val sampleText = if (lang == AppLanguage.BN) {
                    "আসসালামু আলাইকুম। আজ আপনার ইন্টারনেট বিল দেওয়ার তারিখ। আপনার মনে আছে তো? আমি আপনাকে মনে করিয়ে দিচ্ছি, দয়া করে কাজটি করে নিন।"
                } else {
                    "Assalamu Alaikum. Today is your internet bill due date. Please remember to complete it on time."
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            if (isSpeaking) onStopVoice() else onPreviewVoice(sampleText, VoiceGender.MALE)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (lang == AppLanguage.BN) "পুরুষ নমুনা" else "Male Sample")
                    }
                    FilledTonalButton(
                        onClick = {
                            if (isSpeaking) onStopVoice() else onPreviewVoice(sampleText, VoiceGender.FEMALE)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (lang == AppLanguage.BN) "নারী নমুনা" else "Female Sample")
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (lang == AppLanguage.BN) {
                        "কথার গতি: ${LocalizationUtils.localizeDigits("%.1f".format(settings.defaultVoiceSpeed), lang)}x"
                    } else {
                        "Speed: ${"%.1f".format(settings.defaultVoiceSpeed)}x"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = settings.defaultVoiceSpeed,
                    onValueChange = onSetSpeed,
                    valueRange = 0.65f..1.4f,
                )

                Text(
                    text = if (lang == AppLanguage.BN) {
                        "ভলিউম: ${LocalizationUtils.formatNumber((settings.defaultVoiceVolume * 100).toInt(), lang)}%"
                    } else {
                        "Volume: ${(settings.defaultVoiceVolume * 100).toInt()}%"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = settings.defaultVoiceVolume,
                    onValueChange = onSetVolume,
                    valueRange = 0.3f..1.0f,
                )

                SettingsToggleRow(
                    label = if (lang == AppLanguage.BN) "সালাম/শুভেচ্ছা চালু রাখুন" else "Greeting on",
                    checked = settings.greetingEnabled,
                    onCheckedChange = onSetGreeting,
                )
                SettingsToggleRow(
                    label = if (lang == AppLanguage.BN) "ভয়েস পুনরায় বলুন (৩ বার)" else "Repeat voice (3x)",
                    checked = settings.repeatVoiceEnabled,
                    onCheckedChange = onSetRepeatVoice,
                )
                SettingsToggleRow(
                    label = if (lang == AppLanguage.BN) "হালকা ভাইব্রেশন" else "Gentle vibration",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = onSetVibration,
                )

                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (lang == AppLanguage.BN) {
                                "শনাক্তকৃত বাংলা ভয়েস: ${LocalizationUtils.formatNumber(voiceStatus.bengaliVoices.size, lang)} টি" +
                                    if (voiceStatus.hasOfflineBengaliVoice) " (অফলাইন সমর্থিত)" else ""
                            } else {
                                "Detected Bengali voices: ${voiceStatus.bengaliVoices.size}" +
                                    if (voiceStatus.hasOfflineBengaliVoice) " (Offline ready)" else ""
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = onRefreshVoices) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (lang == AppLanguage.BN) "রিফ্রেশ" else "Refresh")
                            }
                            TextButton(onClick = {
                                try {
                                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                } catch (_: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            }) {
                                Text(if (lang == AppLanguage.BN) "TTS ভয়েস ডাউনলোড" else "TTS Settings")
                            }
                        }
                    }
                }
            }
        }

        // Background Alarm Reliability
        item {
            SettingsCard(
                title = if (lang == AppLanguage.BN) "অ্যালার্ম নির্ভরযোগ্যতা ও অনুমতি" else "Alarm Reliability & Permissions",
                icon = Icons.Rounded.AlarmOn,
            ) {
                Text(
                    text = if (lang == AppLanguage.BN) {
                        "অ্যাপ বন্ধ থাকলেও বা ফোন রিস্টার্ট হলেও ঠিক সময়ে অ্যালার্ম বাজার জন্য নিচের সেটিংসগুলো চালু রাখুন।"
                    } else {
                        "Keep these enabled so alarms trigger reliably even when closed or after reboot."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        Uri.parse("package:${context.packageName}"),
                                    ),
                                )
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.AlarmOn, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (exactAlarmAllowed) {
                                if (lang == AppLanguage.BN) "সঠিক সময়ের অ্যালার্ম চালু আছে" else "Exact Alarms Allowed"
                            } else {
                                if (lang == AppLanguage.BN) "সঠিক সময়ের অ্যালার্ম অনুমতি দিন" else "Allow Exact Alarms"
                            },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                OutlinedButton(
                    onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        } catch (_: Exception) {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (batteryIgnored) {
                            if (lang == AppLanguage.BN) "ব্যাটারি অপ্টিমাইজেশন বন্ধ আছে" else "Battery Optimization Unrestricted"
                        } else {
                            if (lang == AppLanguage.BN) "ব্যাটারি সেটিংস (Unrestricted রাখুন)" else "Battery Optimization Guide"
                        },
                    )
                }
            }
        }

        // Backup & Restore + Privacy
        item {
            SettingsCard(
                title = if (lang == AppLanguage.BN) "ব্যাকআপ, পুনরুদ্ধার ও নিরাপত্তা" else "Backup, Restore & Privacy",
                icon = Icons.Rounded.Security,
            ) {
                Text(
                    text = if (lang == AppLanguage.BN) {
                        "সব রিমাইন্ডার আপনার ফোনের লোকাল ডাটাবেজে নিরাপদে সংরক্ষিত থাকে। কোনো অ্যাকাউন্ট ছাড়াই ব্যাকআপ ও রিস্টোর করতে পারবেন।"
                    } else {
                        "All reminders are stored privately on your device. Export or restore JSON backups anytime without creating an account."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = { exportLauncher.launch("my_alarm_backup.json") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.BN) "এক্সপোর্ট" else "Export")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.Upload, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang == AppLanguage.BN) "রিস্টোর" else "Restore")
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_delete_all_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = statusColors.overdue),
                    border = BorderStroke(1.dp, statusColors.overdue.copy(alpha = 0.5f)),
                ) {
                    Icon(Icons.Rounded.DeleteForever, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (lang == AppLanguage.BN) "সব তথ্য মুছে ফেলুন" else "Delete All Data")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (lang == AppLanguage.BN) "সব তথ্য মুছে ফেলবেন?" else "Delete all data?") },
            text = {
                Text(
                    if (lang == AppLanguage.BN) {
                        "এতে আপনার সব রিমাইন্ডার, ইতিহাস ও কাস্টম কাজ স্থায়ীভাবে মুছে যাবে।"
                    } else {
                        "This permanently removes all reminders, history, and custom tasks from this device."
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = statusColors.overdue),
                ) {
                    Text(if (lang == AppLanguage.BN) "হ্যাঁ, মুছে ফেলুন" else "Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
