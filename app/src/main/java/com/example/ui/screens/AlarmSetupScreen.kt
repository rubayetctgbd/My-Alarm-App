package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Man
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.alarm.VoiceEngineStatus
import com.example.data.AppLanguage
import com.example.data.CategoryCatalog
import com.example.data.FoodTiming
import com.example.data.LocalizationUtils
import com.example.data.RecurrenceCalculator
import com.example.data.RepeatType
import com.example.data.VoiceGender
import com.example.data.VoiceStyle
import com.example.ui.SetupDraft

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmSetupScreen(
    draft: SetupDraft,
    lang: AppLanguage,
    voiceStatus: VoiceEngineStatus,
    isSpeaking: Boolean,
    onBack: () -> Unit,
    onUpdateDraft: ((SetupDraft) -> SetupDraft) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onStopVoice: () -> Unit,
    onSave: () -> Unit,
) {
    val context = LocalContext.current
    val category = remember(draft.categoryId) { CategoryCatalog.categoryById(draft.categoryId) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showSpecificDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomAdvanceDialog by remember { mutableStateOf(false) }

    val previewMessage = remember(
        draft.title,
        draft.voiceStyle,
        draft.greetingEnabled,
        draft.customVoiceMessage,
        draft.medicineName,
        draft.medicineDosage,
        draft.foodTimingName,
        draft.amountText,
        draft.recipient,
        lang,
    ) {
        LocalizationUtils.buildVoiceMessage(
            title = draft.title.ifBlank { if (lang == AppLanguage.BN) "আপনার কাজ" else "your task" },
            voiceStyle = draft.voiceStyle,
            greetingEnabled = draft.greetingEnabled,
            customVoiceMessage = draft.customVoiceMessage,
            medicineName = draft.medicineName,
            medicineDosage = draft.medicineDosage,
            foodTiming = FoodTiming.fromName(draft.foodTimingName),
            amount = draft.amountText.toDoubleOrNull(),
            recipient = draft.recipient,
            lang = lang,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (draft.editingId == 0L) {
                                if (lang == AppLanguage.BN) "অ্যালার্ম সেট করুন" else "Set Up Alarm"
                            } else {
                                if (lang == AppLanguage.BN) "রিমাইন্ডার সম্পাদনা" else "Edit Reminder"
                            },
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = category.name(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onStopVoice()
                        onBack()
                    }, modifier = Modifier.testTag("setup_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = {
                            onStopVoice()
                            onSave()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("setup_save_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.BN) "রিমাইন্ডার সংরক্ষণ করুন" else "Save Reminder",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Task name & description
            item {
                SetupSectionCard(title = if (lang == AppLanguage.BN) "কাজের তথ্য" else "Task Details") {
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { txt -> onUpdateDraft { it.copy(title = txt) } },
                        label = { Text(if (lang == AppLanguage.BN) "কাজের নাম" else "Task Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_title_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.description,
                        onValueChange = { txt -> onUpdateDraft { it.copy(description = txt) } },
                        label = { Text(if (lang == AppLanguage.BN) "অতিরিক্ত বিবরণ (ঐচ্ছিক)" else "Notes / Description (optional)") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_description_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (lang == AppLanguage.BN) "গুরুত্বপূর্ণ কাজ হিসেবে চিহ্নিত করুন" else "Mark as important",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Switch(
                            checked = draft.isImportant,
                            onCheckedChange = { v -> onUpdateDraft { it.copy(isImportant = v) } },
                        )
                    }
                }
            }

            // 2. Date & Time Selection
            item {
                SetupSectionCard(title = if (lang == AppLanguage.BN) "তারিখ ও সময়" else "Date & Time") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("setup_date_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = LocalizationUtils.formatShortDate(draft.dateMillis, lang),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("setup_time_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.Schedule, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = LocalizationUtils.formatTime(draft.hour, draft.minute, lang),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 3. Repeat Frequency ("কতদিন পরপর মনে করিয়ে দেবে?")
            item {
                SetupSectionCard(
                    title = if (lang == AppLanguage.BN) "কতদিন পরপর মনে করিয়ে দেবে?" else "Repeat Frequency",
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RepeatType.entries.forEach { rt ->
                            FilterChip(
                                selected = draft.repeatType == rt,
                                onClick = { onUpdateDraft { it.copy(repeatType = rt) } },
                                label = { Text(rt.label(lang), style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("repeat_chip_${rt.name.lowercase()}"),
                            )
                        }
                    }

                    // Specific Weekdays selector
                    AnimatedVisibility(visible = draft.repeatType == RepeatType.SPECIFIC_WEEKDAYS) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = if (lang == AppLanguage.BN) "সপ্তাহের দিনগুলো নির্বাচন করুন" else "Select weekdays",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            val labels = if (lang == AppLanguage.BN) LocalizationUtils.weekdayShortBn else LocalizationUtils.weekdayShortEn
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..7).forEach { isoDay ->
                                    val selected = isoDay in draft.selectedWeekdays
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateDraft { cur ->
                                                val next = cur.selectedWeekdays.toMutableSet()
                                                if (!next.add(isoDay)) next.remove(isoDay)
                                                cur.copy(selectedWeekdays = next)
                                            }
                                        },
                                        label = { Text(labels[isoDay - 1]) },
                                    )
                                }
                            }
                        }
                    }

                    // Monthly day selector
                    AnimatedVisibility(
                        visible = draft.repeatType in setOf(
                            RepeatType.MONTHLY,
                            RepeatType.EVERY_2_MONTHS,
                            RepeatType.EVERY_3_MONTHS,
                            RepeatType.EVERY_6_MONTHS,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = if (lang == AppLanguage.BN) {
                                    "মাসের তারিখ: ${LocalizationUtils.formatNumber(draft.monthlyDay, lang)} তারিখ"
                                } else {
                                    "Day of month: ${draft.monthlyDay}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..31).forEach { day ->
                                    FilterChip(
                                        selected = draft.monthlyDay == day,
                                        onClick = { onUpdateDraft { it.copy(monthlyDay = day) } },
                                        label = { Text(LocalizationUtils.formatNumber(day, lang)) },
                                    )
                                }
                            }
                        }
                    }

                    // Yearly month + day selector
                    AnimatedVisibility(visible = draft.repeatType == RepeatType.YEARLY) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = if (lang == AppLanguage.BN) {
                                    "বছরের মাস ও তারিখ: ${LocalizationUtils.formatNumber(draft.yearlyDay, lang)} ${LocalizationUtils.monthName(draft.yearlyMonth, lang)}"
                                } else {
                                    "Yearly date: ${draft.yearlyDay} ${LocalizationUtils.monthName(draft.yearlyMonth, lang)}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..12).forEach { m ->
                                    FilterChip(
                                        selected = draft.yearlyMonth == m,
                                        onClick = { onUpdateDraft { it.copy(yearlyMonth = m) } },
                                        label = { Text(LocalizationUtils.monthName(m, lang)) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                (1..31).forEach { d ->
                                    FilterChip(
                                        selected = draft.yearlyDay == d,
                                        onClick = { onUpdateDraft { it.copy(yearlyDay = d) } },
                                        label = { Text(LocalizationUtils.formatNumber(d, lang)) },
                                    )
                                }
                            }
                        }
                    }

                    // Custom interval days
                    AnimatedVisibility(visible = draft.repeatType == RepeatType.CUSTOM_DAYS) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            OutlinedTextField(
                                value = draft.customIntervalDays.toString(),
                                onValueChange = { s ->
                                    val n = s.filter { it.isDigit() }.toIntOrNull() ?: 1
                                    onUpdateDraft { it.copy(customIntervalDays = n.coerceIn(1, 365)) }
                                },
                                label = { Text(if (lang == AppLanguage.BN) "কত দিন পরপর? (দিন সংখ্যা)" else "Repeat every (days)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Specific multiple dates
                    AnimatedVisibility(visible = draft.repeatType == RepeatType.SPECIFIC_DATES) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            FilledTonalButton(
                                onClick = { showSpecificDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (lang == AppLanguage.BN) "তারিখ যোগ করুন" else "Add Date")
                            }
                            if (draft.specificDates.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    draft.specificDates.forEach { key ->
                                        val millis = RecurrenceCalculator.parseDateKey(key) ?: System.currentTimeMillis()
                                        FilterChip(
                                            selected = true,
                                            onClick = {
                                                onUpdateDraft { cur ->
                                                    cur.copy(specificDates = cur.specificDates - key)
                                                }
                                            },
                                            label = { Text(LocalizationUtils.formatShortDate(millis, lang)) },
                                            trailingIcon = { Icon(Icons.Rounded.Close, null, modifier = Modifier.size(14.dp)) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Financial Details (Bills & Installments)
            item {
                SetupSectionCard(
                    title = if (lang == AppLanguage.BN) "বিল বা কিস্তির তথ্য (ঐচ্ছিক)" else "Bill / Payment Details (optional)",
                    leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp)) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            if (lang == AppLanguage.BN) "এটি আর্থিক বিল বা কিস্তির হিসাবের সাথে রাখুন" else "Track in Financial Dashboard",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Switch(
                            checked = draft.isFinancial,
                            onCheckedChange = { v -> onUpdateDraft { it.copy(isFinancial = v) } },
                        )
                    }
                    AnimatedVisibility(visible = draft.isFinancial) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedTextField(
                                value = draft.amountText,
                                onValueChange = { txt -> onUpdateDraft { it.copy(amountText = txt.filter { ch -> ch.isDigit() || ch == '.' }) } },
                                label = { Text(if (lang == AppLanguage.BN) "টাকার পরিমাণ (৳)" else "Amount (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = draft.recipient,
                                onValueChange = { txt -> onUpdateDraft { it.copy(recipient = txt) } },
                                label = { Text(if (lang == AppLanguage.BN) "প্রাপক / প্রতিষ্ঠান" else "Recipient / Provider") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = draft.paymentReference,
                                onValueChange = { txt -> onUpdateDraft { it.copy(paymentReference = txt) } },
                                label = { Text(if (lang == AppLanguage.BN) "বিল/গ্রাহক নম্বর (ঐচ্ছিক)" else "Payment Reference (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = if (lang == AppLanguage.BN) "নোট: এটি শুধু মনে রাখার ও হিসাব রাখার ব্যবস্থা। কোনো ব্যাংক পাসওয়ার্ড দেবেন না।" else "Note: Reminder tracking only. Never enter banking passwords.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // 5. Medical Details (optional, shown prominently for health tasks)
            if (draft.isMedical) {
                item {
                    SetupSectionCard(
                        title = if (lang == AppLanguage.BN) "ওষুধের তথ্য (চিকিৎসকের নির্দেশনা অনুযায়ী)" else "Medication Details (As Prescribed)",
                        leadingIcon = { Icon(Icons.Rounded.MedicalServices, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp)) },
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = draft.medicineName,
                                onValueChange = { txt -> onUpdateDraft { it.copy(medicineName = txt) } },
                                label = { Text(if (lang == AppLanguage.BN) "ওষুধের নাম" else "Medicine Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = draft.medicineDosage,
                                onValueChange = { txt -> onUpdateDraft { it.copy(medicineDosage = txt) } },
                                label = { Text(if (lang == AppLanguage.BN) "চিকিৎসকের দেওয়া মাত্রা" else "Dosage entered by you") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FoodTiming.entries.forEach { ft ->
                                    FilterChip(
                                        selected = draft.foodTimingName == ft.name,
                                        onClick = { onUpdateDraft { it.copy(foodTimingName = ft.name) } },
                                        label = { Text(ft.label(lang)) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Voice Alarm System (Honest Male/Female Selection + Preview)
            item {
                SetupSectionCard(
                    title = if (lang == AppLanguage.BN) "বাংলা ভয়েস অ্যালার্ম" else "Bengali Voice Alarm",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VoiceGenderOptionCard(
                            label = VoiceGender.MALE.label(lang),
                            icon = Icons.Rounded.Man,
                            selected = draft.voiceGender == VoiceGender.MALE,
                            onClick = { onUpdateDraft { it.copy(voiceGender = VoiceGender.MALE, preferredVoiceName = "") } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_voice_male_button"),
                        )
                        VoiceGenderOptionCard(
                            label = VoiceGender.FEMALE.label(lang),
                            icon = Icons.Rounded.Woman,
                            selected = draft.voiceGender == VoiceGender.FEMALE,
                            onClick = { onUpdateDraft { it.copy(voiceGender = VoiceGender.FEMALE, preferredVoiceName = "") } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_voice_female_button"),
                        )
                    }

                    // Honest status notice about installed Bengali voices
                    if (voiceStatus.isReady && !voiceStatus.hasDistinctMultipleVoices) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (lang == AppLanguage.BN) {
                                        if (voiceStatus.hasBengaliSupport) {
                                            "আপনার ফোনে এখন আলাদা পুরুষ ও নারী বাংলা ভয়েস ইনস্টল করা নেই। আপাতত পিচ-প্রোফাইল দিয়ে পার্থক্য করা হচ্ছে। ভালো বাংলা কণ্ঠের জন্য ফোনের TTS সেটিংস থেকে বাংলা ভয়েস ডাউনলোড করুন।"
                                        } else {
                                            "আপনার ফোনে বাংলা ভয়েস ডেটা এখনো ইনস্টল করা নেই। ফোনের TTS সেটিংস থেকে বাংলা (বাংলাদেশ) ভয়েস ইনস্টল করুন।"
                                        }
                                    } else {
                                        if (voiceStatus.hasBengaliSupport) {
                                            "Only one Bengali engine voice was detected on this device; distinct male/female voices require downloading additional voices in TTS Settings."
                                        } else {
                                            "Bengali TTS voice data is not installed yet on this device. Install Bengali (Bangladesh) in TTS Settings for offline speech."
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                TextButton(
                                    onClick = {
                                        try {
                                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                        } catch (_: Exception) {
                                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                        }
                                    },
                                ) {
                                    Text(if (lang == AppLanguage.BN) "TTS সেটিংস খুলুন" else "Open TTS Settings")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (lang == AppLanguage.BN) "ভয়েস বার্তার ধরন" else "Message Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoiceStyle.entries.forEach { vs ->
                            FilterChip(
                                selected = draft.voiceStyle == vs,
                                onClick = { onUpdateDraft { it.copy(voiceStyle = vs) } },
                                label = { Text(vs.label(lang)) },
                            )
                        }
                    }

                    AnimatedVisibility(visible = draft.voiceStyle == VoiceStyle.CUSTOM) {
                        OutlinedTextField(
                            value = draft.customVoiceMessage,
                            onValueChange = { txt -> onUpdateDraft { it.copy(customVoiceMessage = txt) } },
                            label = { Text(if (lang == AppLanguage.BN) "নিজের ভয়েস বার্তা লিখুন" else "Custom spoken message") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "“$previewMessage”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            FilledTonalButton(
                                onClick = {
                                    if (isSpeaking) onStopVoice() else onPreviewVoice(previewMessage)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("setup_preview_voice_button"),
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isSpeaking) {
                                        if (lang == AppLanguage.BN) "বন্ধ করুন" else "Stop"
                                    } else {
                                        if (lang == AppLanguage.BN) "ভয়েস শুনুন (প্রিভিউ)" else "Preview Voice"
                                    },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(if (lang == AppLanguage.BN) "সালাম/শুভেচ্ছা বলুন" else "Include greeting", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = draft.greetingEnabled,
                            onCheckedChange = { v -> onUpdateDraft { it.copy(greetingEnabled = v) } },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(if (lang == AppLanguage.BN) "বার্তা পুনরায় বলুন (সর্বোচ্চ ৩ বার)" else "Repeat voice (up to 3x)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = draft.repeatVoiceEnabled,
                            onCheckedChange = { v -> onUpdateDraft { it.copy(repeatVoiceEnabled = v) } },
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (lang == AppLanguage.BN) {
                            "কথার গতি: ${LocalizationUtils.localizeDigits("%.1f".format(draft.voiceSpeed), lang)}x"
                        } else {
                            "Voice speed: ${"%.1f".format(draft.voiceSpeed)}x"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Slider(
                        value = draft.voiceSpeed,
                        onValueChange = { v -> onUpdateDraft { it.copy(voiceSpeed = v) } },
                        valueRange = 0.65f..1.4f,
                    )

                    Text(
                        text = if (lang == AppLanguage.BN) {
                            "ভয়েস ভলিউম: ${LocalizationUtils.formatNumber((draft.voiceVolume * 100).toInt(), lang)}%"
                        } else {
                            "Voice volume: ${(draft.voiceVolume * 100).toInt()}%"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Slider(
                        value = draft.voiceVolume,
                        onValueChange = { v -> onUpdateDraft { it.copy(voiceVolume = v) } },
                        valueRange = 0.3f..1.0f,
                    )
                }
            }

            // 7. Advance Reminder System (Multiple advance alerts)
            item {
                SetupSectionCard(
                    title = if (lang == AppLanguage.BN) "অগ্রিম সতর্কবার্তা" else "Advance Reminders",
                    leadingIcon = { Icon(Icons.Rounded.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) },
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) "একাধিক দিন নির্বাচন করতে পারবেন:" else "Select one or more days before due date:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    val standardDays = listOf(1, 3, 5, 7, 15, 30)
                    val customExtras = draft.advanceDays.filter { it !in standardDays }.sorted()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        (standardDays + customExtras).forEach { d ->
                            val selected = d in draft.advanceDays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateDraft { cur ->
                                        val next = cur.advanceDays.toMutableSet()
                                        if (!next.add(d)) next.remove(d)
                                        cur.copy(advanceDays = next)
                                    }
                                },
                                label = {
                                    Text(
                                        if (lang == AppLanguage.BN) "${LocalizationUtils.formatNumber(d, lang)} দিন আগে" else "$d day(s) before",
                                    )
                                },
                            )
                        }
                        FilterChip(
                            selected = false,
                            onClick = { showCustomAdvanceDialog = true },
                            label = { Text(if (lang == AppLanguage.BN) "+ কাস্টম দিন" else "+ Custom") },
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = draft.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { picked ->
                        val dayStart = RecurrenceCalculator.startOfDayMillis(picked)
                        onUpdateDraft { it.copy(dateMillis = dayStart) }
                    }
                    showDatePicker = false
                }) { Text(if (lang == AppLanguage.BN) "ঠিক আছে" else "OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
                }
            },
        ) { DatePicker(state = state) }
    }

    if (showSpecificDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = draft.dateMillis)
        DatePickerDialog(
            onDismissRequest = { showSpecificDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { picked ->
                        val key = RecurrenceCalculator.formatDateKey(picked)
                        onUpdateDraft { cur -> cur.copy(specificDates = (cur.specificDates + key).distinct().sorted()) }
                    }
                    showSpecificDatePicker = false
                }) { Text(if (lang == AppLanguage.BN) "যোগ করুন" else "Add") }
            },
            dismissButton = {
                TextButton(onClick = { showSpecificDatePicker = false }) {
                    Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
                }
            },
        ) { DatePicker(state = state) }
    }

    if (showTimePicker) {
        val tpState = rememberTimePickerState(
            initialHour = draft.hour,
            initialMinute = draft.minute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(if (lang == AppLanguage.BN) "সময় নির্বাচন করুন" else "Select Time") },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = tpState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateDraft { it.copy(hour = tpState.hour, minute = tpState.minute) }
                    showTimePicker = false
                }) { Text(if (lang == AppLanguage.BN) "ঠিক আছে" else "OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
                }
            },
        )
    }

    if (showCustomAdvanceDialog) {
        var daysText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomAdvanceDialog = false },
            title = { Text(if (lang == AppLanguage.BN) "কত দিন আগে মনে করিয়ে দেবে?" else "Custom days before") },
            text = {
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(if (lang == AppLanguage.BN) "দিন সংখ্যা (যেমন ১০)" else "Days (e.g. 10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val n = daysText.toIntOrNull()
                        if (n != null && n in 1..365) {
                            onUpdateDraft { cur -> cur.copy(advanceDays = cur.advanceDays + n) }
                        }
                        showCustomAdvanceDialog = false
                    },
                ) { Text(if (lang == AppLanguage.BN) "যোগ করুন" else "Add") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomAdvanceDialog = false }) {
                    Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
                }
            },
        )
    }
}

@Composable
private fun SetupSectionCard(
    title: String,
    leadingIcon: (@Composable () -> Unit)? = null,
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
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun VoiceGenderOptionCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
