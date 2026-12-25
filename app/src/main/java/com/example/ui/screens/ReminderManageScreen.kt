package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CategoryDef
import com.example.data.DisplayStatus
import com.example.data.HomeSectionFilter
import com.example.data.LocalizationUtils
import com.example.data.RecurrenceCalculator
import com.example.data.ReminderEntity
import com.example.data.ReminderHistoryEntity
import com.example.data.StoredStatus
import com.example.ui.components.EmptyRemindersView
import com.example.ui.components.ReminderCard
import com.example.ui.components.StatusBadgeDot
import com.example.ui.theme.LocalStatusColors

@Composable
fun ReminderManageScreen(
    lang: AppLanguage,
    reminders: List<ReminderEntity>,
    history: List<ReminderHistoryEntity>,
    categories: List<CategoryDef>,
    activeSection: HomeSectionFilter,
    onChangeSection: (HomeSectionFilter) -> Unit,
    onNewReminderClick: () -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onCompleteReminder: (Long) -> Unit,
    onPauseResumeReminder: (ReminderEntity) -> Unit,
    onDuplicateReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onPreviewVoice: (ReminderEntity) -> Unit,
) {
    val statusColors = LocalStatusColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Active list, 1 = History
    var search by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    val now = System.currentTimeMillis()
    val todayStart = RecurrenceCalculator.startOfDayMillis(now)
    val todayEnd = RecurrenceCalculator.endOfDayMillis(now)
    val tomorrowStart = todayStart + 86_400_000L
    val tomorrowEnd = todayEnd + 86_400_000L
    val weekEnd = todayEnd + (6 * 86_400_000L)
    val monthEnd = todayEnd + (30 * 86_400_000L)

    val filtered = remember(reminders, activeSection, search, selectedCategoryId, now) {
        val q = search.trim().lowercase()
        reminders.filter { r ->
            if (selectedCategoryId != null && r.categoryId != selectedCategoryId) return@filter false
            if (q.isNotEmpty()) {
                val hit = r.title.lowercase().contains(q) ||
                    r.description.lowercase().contains(q) ||
                    r.subcategoryNameBn.lowercase().contains(q) ||
                    r.subcategoryNameEn.lowercase().contains(q)
                if (!hit) return@filter false
            }
            val display = r.effectiveDisplayStatus(now)
            val target = r.snoozeUntilMillis ?: r.nextTriggerMillis
            when (activeSection) {
                HomeSectionFilter.ALL -> true
                HomeSectionFilter.TODAY -> target in todayStart..todayEnd && r.status != StoredStatus.PAUSED.name
                HomeSectionFilter.TOMORROW -> target in tomorrowStart..tomorrowEnd && display == DisplayStatus.UPCOMING
                HomeSectionFilter.THIS_WEEK -> target in todayStart..weekEnd && display == DisplayStatus.UPCOMING
                HomeSectionFilter.THIS_MONTH -> target in todayStart..monthEnd && display == DisplayStatus.UPCOMING
                HomeSectionFilter.IMPORTANT -> r.isImportant && display != DisplayStatus.COMPLETED
                HomeSectionFilter.PENDING -> display == DisplayStatus.UPCOMING || display == DisplayStatus.OVERDUE
                HomeSectionFilter.COMPLETED -> display == DisplayStatus.COMPLETED
                HomeSectionFilter.OVERDUE -> display == DisplayStatus.OVERDUE
            }
        }
    }

    val completedCount = reminders.count { it.effectiveDisplayStatus(now) == DisplayStatus.COMPLETED }
    val upcomingCount = reminders.count { it.effectiveDisplayStatus(now) == DisplayStatus.UPCOMING }
    val overdueCount = reminders.count { it.effectiveDisplayStatus(now) == DisplayStatus.OVERDUE }
    val pausedCount = reminders.count { it.effectiveDisplayStatus(now) == DisplayStatus.PAUSED }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (lang == AppLanguage.BN) "সব রিমাইন্ডার" else "All Reminders",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            FilledTonalButton(
                onClick = onNewReminderClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("manage_add_button"),
            ) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (lang == AppLanguage.BN) "নতুন" else "New")
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (lang == AppLanguage.BN) "রিমাইন্ডার তালিকা" else "Reminders") },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (lang == AppLanguage.BN) "সম্পন্ন ইতিহাস" else "History") },
                icon = { Icon(Icons.Rounded.History, null, modifier = Modifier.size(18.dp)) },
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Status legend bar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        StatusBadgeDot(statusColors.completed, if (lang == AppLanguage.BN) "সম্পন্ন" else "Done", LocalizationUtils.formatNumber(completedCount, lang))
                        StatusBadgeDot(statusColors.upcoming, if (lang == AppLanguage.BN) "আসন্ন" else "Upcoming", LocalizationUtils.formatNumber(upcomingCount, lang))
                        StatusBadgeDot(statusColors.overdue, if (lang == AppLanguage.BN) "মেয়াদ উত্তীর্ণ" else "Overdue", LocalizationUtils.formatNumber(overdueCount, lang))
                        StatusBadgeDot(statusColors.paused, if (lang == AppLanguage.BN) "বিরতি" else "Paused", LocalizationUtils.formatNumber(pausedCount, lang))
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = {
                            Text(if (lang == AppLanguage.BN) "রিমাইন্ডার খুঁজুন..." else "Search reminders...")
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            if (search.isNotEmpty()) {
                                IconButton(onClick = { search = "" }) {
                                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_clear_search))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manage_search_input"),
                    )
                }

                // Section filter chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HomeSectionFilter.entries.forEach { sec ->
                            FilterChip(
                                selected = activeSection == sec,
                                onClick = { onChangeSection(sec) },
                                label = { Text(sec.label(lang)) },
                            )
                        }
                    }
                }

                // Category filter chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null },
                            label = { Text(if (lang == AppLanguage.BN) "সব বিভাগ" else "All Categories") },
                        )
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = {
                                    selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id
                                },
                                label = { Text(cat.name(lang)) },
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyRemindersView(
                            title = if (lang == AppLanguage.BN) "এই তালিকায় কোনো রিমাইন্ডার নেই" else "No reminders match this filter",
                            subtitle = if (lang == AppLanguage.BN) "ফিল্টার পরিবর্তন করুন অথবা নতুন রিমাইন্ডার তৈরি করুন।" else "Try clearing filters or create a new reminder.",
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            lang = lang,
                            onEdit = { onEditReminder(reminder) },
                            onComplete = { onCompleteReminder(reminder.id) },
                            onPauseResume = { onPauseResumeReminder(reminder) },
                            onDuplicate = { onDuplicateReminder(reminder) },
                            onDelete = { onDeleteReminder(reminder) },
                            onPreviewVoice = { onPreviewVoice(reminder) },
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (history.isEmpty()) {
                    item {
                        EmptyRemindersView(
                            title = if (lang == AppLanguage.BN) "কোনো সম্পন্ন ইতিহাস এখনো নেই" else "No completed history yet",
                            subtitle = if (lang == AppLanguage.BN) "রিমাইন্ডার সম্পন্ন করলে তা এখানে সংরক্ষিত থাকবে।" else "Completed tasks and paid bills will appear here.",
                        )
                    }
                } else {
                    items(history, key = { it.id }) { entry ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = statusColors.completed,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall)
                                    val dateStr = LocalizationUtils.formatShortDate(entry.occurredAtMillis, lang)
                                    val timeStr = LocalizationUtils.formatTimeFromMillis(entry.occurredAtMillis, lang)
                                    Text(
                                        text = "$dateStr • $timeStr",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (entry.amount != null && entry.amount > 0.0) {
                                    Text(
                                        text = LocalizationUtils.formatCurrency(entry.amount, lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = statusColors.completed,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
