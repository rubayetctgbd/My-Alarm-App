package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Man
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Woman
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.LocalizationUtils
import com.example.data.RecurrenceCalculator
import com.example.data.RepeatType
import com.example.data.VoiceGender
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomVoiceReminderScreen(
    lang: AppLanguage,
    defaultGender: VoiceGender,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onPreviewVoice: (String, VoiceGender) -> Unit,
    onStopVoice: () -> Unit,
    onSave: (message: String, dateMillis: Long, hour: Int, minute: Int, gender: VoiceGender, repeat: RepeatType) -> Unit,
) {
    val tomorrow = remember { RecurrenceCalculator.startOfDayMillis(System.currentTimeMillis() + 86_400_000L) }
    var message by remember { mutableStateOf("") }
    var dateMillis by remember { mutableLongStateOf(tomorrow) }
    var hour by remember { mutableIntStateOf(8) }
    var minute by remember { mutableIntStateOf(0) }
    var gender by remember { mutableStateOf(defaultGender) }
    var repeatType by remember { mutableStateOf(RepeatType.ONCE) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val quickExamples = remember(lang) {
        if (lang == AppLanguage.BN) {
            listOf(
                "আগামীকাল সকালে আমাকে বাজারে যাওয়ার কথা মনে করিয়ে দিও।",
                "বিকাল ৫টায় গুরুত্বপূর্ণ ফোন করার কথা মনে করিয়ে দিও।",
                "রাতে দরজা ও গ্যাসের চুলা পরীক্ষা করার কথা মনে করিয়ে দিও।",
            )
        } else {
            listOf(
                "Remind me to go grocery shopping tomorrow morning.",
                "Remind me to make an important phone call at 5 PM.",
                "Remind me to check the doors and gas stove tonight.",
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (lang == AppLanguage.BN) "কাস্টম ভয়েস রিমাইন্ডার" else "Custom Voice Reminder",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onStopVoice()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (lang == AppLanguage.BN) "কী মনে করিয়ে দেব?" else "What should I remind you?",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = {
                            Text(
                                if (lang == AppLanguage.BN) {
                                    "আগামীকাল সকালে আমাকে বাজারে যাওয়ার কথা মনে করিয়ে দিও।"
                                } else {
                                    "e.g., Remind me to go to the market tomorrow morning."
                                },
                            )
                        },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_voice_message_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (lang == AppLanguage.BN) "উদাহরণ (ট্যাপ করে বসান):" else "Quick examples:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    quickExamples.forEach { ex ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { message = ex },
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = "“$ex”",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.BN) "তারিখ ও সময়" else "Date & Time",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = dateMillis == RecurrenceCalculator.startOfDayMillis(System.currentTimeMillis()),
                            onClick = { dateMillis = RecurrenceCalculator.startOfDayMillis(System.currentTimeMillis()) },
                            label = { Text(if (lang == AppLanguage.BN) "আজ" else "Today") },
                        )
                        FilterChip(
                            selected = dateMillis == tomorrow,
                            onClick = { dateMillis = tomorrow },
                            label = { Text(if (lang == AppLanguage.BN) "আগামীকাল" else "Tomorrow") },
                        )
                        FilterChip(
                            selected = hour == 8 && minute == 0,
                            onClick = { hour = 8; minute = 0 },
                            label = { Text(if (lang == AppLanguage.BN) "সকাল ৮টা" else "8 AM") },
                        )
                        FilterChip(
                            selected = hour == 18 && minute == 0,
                            onClick = { hour = 18; minute = 0 },
                            label = { Text(if (lang == AppLanguage.BN) "সন্ধ্যা ৬টা" else "6 PM") },
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(LocalizationUtils.formatShortDate(dateMillis, lang), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(LocalizationUtils.formatTime(hour, minute, lang), maxLines = 1)
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(RepeatType.ONCE, RepeatType.DAILY, RepeatType.WEEKLY, RepeatType.MONTHLY).forEach { rt ->
                            FilterChip(
                                selected = repeatType == rt,
                                onClick = { repeatType = rt },
                                label = { Text(rt.label(lang)) },
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == AppLanguage.BN) "কণ্ঠ নির্বাচন ও প্রিভিউ" else "Voice & Preview",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = gender == VoiceGender.MALE,
                            onClick = { gender = VoiceGender.MALE },
                            label = { Text(VoiceGender.MALE.label(lang)) },
                            leadingIcon = { Icon(Icons.Rounded.Man, null, modifier = Modifier.size(18.dp)) },
                        )
                        FilterChip(
                            selected = gender == VoiceGender.FEMALE,
                            onClick = { gender = VoiceGender.FEMALE },
                            label = { Text(VoiceGender.FEMALE.label(lang)) },
                            leadingIcon = { Icon(Icons.Rounded.Woman, null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            if (isSpeaking) {
                                onStopVoice()
                            } else {
                                val sample = message.ifBlank { quickExamples.first() }
                                val spoken = if (lang == AppLanguage.BN && !sample.contains("আসসালামু")) {
                                    "আসসালামু আলাইকুম। $sample"
                                } else {
                                    sample
                                }
                                onPreviewVoice(spoken, gender)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSpeaking) {
                                if (lang == AppLanguage.BN) "বন্ধ করুন" else "Stop"
                            } else {
                                if (lang == AppLanguage.BN) "ভয়েস শুনুন" else "Preview Voice"
                            },
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onStopVoice()
                    onSave(message, dateMillis, hour, minute, gender, repeatType)
                },
                enabled = message.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("custom_voice_save_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (lang == AppLanguage.BN) "ভয়েস রিমাইন্ডার সংরক্ষণ করুন" else "Save Voice Reminder",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateMillis = RecurrenceCalculator.startOfDayMillis(it) }
                    showDatePicker = false
                }) { Text(if (lang == AppLanguage.BN) "ঠিক আছে" else "OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel") }
            },
        ) { DatePicker(state = state) }
    }

    if (showTimePicker) {
        val cal = Calendar.getInstance()
        val tpState = rememberTimePickerState(
            initialHour = hour.takeIf { it in 0..23 } ?: cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(if (lang == AppLanguage.BN) "সময় নির্বাচন করুন" else "Select Time") },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                Button(onClick = {
                    hour = tpState.hour
                    minute = tpState.minute
                    showTimePicker = false
                }) { Text(if (lang == AppLanguage.BN) "ঠিক আছে" else "OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel") }
            },
        )
    }
}
