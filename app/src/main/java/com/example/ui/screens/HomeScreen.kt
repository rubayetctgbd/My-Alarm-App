package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CategoryCatalog
import com.example.data.CategoryDef
import com.example.data.DisplayStatus
import com.example.data.HomeSectionFilter
import com.example.data.LocalizationUtils
import com.example.data.ReminderEntity
import com.example.data.SearchTaskResult
import com.example.ui.DashboardStats
import com.example.ui.components.EmptyRemindersView
import com.example.ui.components.ReminderCard
import com.example.ui.components.categoryVisualFor
import com.example.ui.theme.LocalStatusColors

private data class HomeSectionItem(
    val filter: HomeSectionFilter,
    val count: Int,
    val icon: ImageVector,
    val accent: Color,
    val accentBg: Color,
)

@Composable
fun HomeScreen(
    lang: AppLanguage,
    isDarkTheme: Boolean,
    stats: DashboardStats,
    reminders: List<ReminderEntity>,
    categories: List<CategoryDef>,
    onToggleThemeMode: () -> Unit,
    onNewReminderClick: () -> Unit,
    onQuickVoiceClick: () -> Unit,
    onOpenSection: (HomeSectionFilter) -> Unit,
    onSearchTaskSelected: (SearchTaskResult) -> Unit,
    onEditReminder: (ReminderEntity) -> Unit,
    onCompleteReminder: (Long) -> Unit,
    onPauseResumeReminder: (ReminderEntity) -> Unit,
    onDuplicateReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onPreviewVoice: (ReminderEntity) -> Unit,
) {
    val statusColors = LocalStatusColors.current
    var searchQuery by remember { mutableStateOf("") }
    val searchResults = remember(searchQuery, categories) {
        if (searchQuery.isBlank()) emptyList() else CategoryCatalog.searchTasks(searchQuery, categories).take(12)
    }
    val matchingSavedReminders = remember(searchQuery, reminders) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList() else reminders.filter {
            it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
        }
    }

    val upcomingPreview = remember(reminders) {
        reminders.filter {
            val s = it.effectiveDisplayStatus()
            s == DisplayStatus.UPCOMING || s == DisplayStatus.OVERDUE
        }.take(5)
    }

    val now = remember { System.currentTimeMillis() }
    val todayLabel = remember(lang) { LocalizationUtils.formatFullDateWithDay(now, lang) }
    val greeting = remember(lang) { LocalizationUtils.greetingForNow(lang) }
    val totalActivePlusDone = stats.pendingCount + stats.completedCount
    val completionFraction = if (totalActivePlusDone > 0) stats.completedCount.toFloat() / totalActivePlusDone else 0f

    val sections = remember(stats, statusColors) {
        listOf(
            HomeSectionItem(HomeSectionFilter.TODAY, stats.todayTotal, Icons.Rounded.Today, statusColors.upcoming, statusColors.upcomingBg),
            HomeSectionItem(HomeSectionFilter.TOMORROW, stats.tomorrowTotal, Icons.Rounded.WbTwilight, Color(0xFF2C5B94), Color(0xFFE0ECFB)),
            HomeSectionItem(HomeSectionFilter.THIS_WEEK, stats.weekTotal, Icons.Rounded.DateRange, Color(0xFF0E6B5C), Color(0xFFD7F2EB)),
            HomeSectionItem(HomeSectionFilter.THIS_MONTH, stats.monthTotal, Icons.Rounded.CalendarMonth, Color(0xFF5E3A8C), Color(0xFFEFE6F9)),
            HomeSectionItem(HomeSectionFilter.IMPORTANT, stats.importantCount, Icons.Rounded.Star, Color(0xFFB55D14), Color(0xFFFDE8CF)),
            HomeSectionItem(HomeSectionFilter.PENDING, stats.pendingCount, Icons.Rounded.PendingActions, statusColors.overdue, statusColors.overdueBg),
            HomeSectionItem(HomeSectionFilter.COMPLETED, stats.completedCount, Icons.Rounded.CheckCircle, statusColors.completed, statusColors.completedBg),
            HomeSectionItem(HomeSectionFilter.ALL, stats.allCount, Icons.Rounded.ListAlt, Color(0xFF1F5D78), Color(0xFFDCEEF5)),
        )
    }

    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_home_banner_1798201205156) else null
    val previewLogo = if (LocalInspectionMode.current) painterResource(R.drawable.ic_my_alarm_logo_1798201203636) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Brand Hero Header with serene sunrise banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 1.dp,
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_home_banner_1798201205156,
                        contentDescription = stringResource(R.string.cd_home_banner),
                        placeholder = previewBanner,
                        error = previewBanner,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.55f,
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    ),
                                ),
                            ),
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = R.drawable.ic_my_alarm_logo_1798201203636,
                                contentDescription = stringResource(R.string.cd_app_logo),
                                placeholder = previewLogo,
                                error = previewLogo,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "My Alarm",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (lang == AppLanguage.BN) {
                                        stringResource(R.string.app_tagline_bn)
                                    } else {
                                        stringResource(R.string.app_tagline_en)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = onToggleThemeMode,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                        CircleShape,
                                    )
                                    .testTag("home_theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = if (isDarkTheme) {
                                        if (lang == AppLanguage.BN) "লাইট মোড চালু করুন" else "Switch to light mode"
                                    } else {
                                        if (lang == AppLanguage.BN) "ডার্ক মোড চালু করুন" else "Switch to dark mode"
                                    },
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = todayLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                        )

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HeroMetricPill(
                                label = if (lang == AppLanguage.BN) "আজকের মোট" else "Today",
                                value = LocalizationUtils.formatNumber(stats.todayTotal, lang),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            HeroMetricPill(
                                label = if (lang == AppLanguage.BN) "সম্পন্ন" else "Done",
                                value = LocalizationUtils.formatNumber(stats.completedCount, lang),
                                color = statusColors.completed,
                                modifier = Modifier.weight(1f),
                            )
                            HeroMetricPill(
                                label = if (lang == AppLanguage.BN) "বাকি আছে" else "Pending",
                                value = LocalizationUtils.formatNumber(stats.pendingCount, lang),
                                color = statusColors.upcoming,
                                modifier = Modifier.weight(1f),
                            )
                            HeroMetricPill(
                                label = if (lang == AppLanguage.BN) "মেয়াদ উত্তীর্ণ" else "Overdue",
                                value = LocalizationUtils.formatNumber(stats.overdueCount, lang),
                                color = statusColors.overdue,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (totalActivePlusDone > 0) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { completionFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = statusColors.completed,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            )
                        }
                    }
                }
            }
        }

        // Large Primary CTA + Quick Voice Reminder Shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onNewReminderClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("home_new_reminder_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.BN) "+ নতুন রিমাইন্ডার" else "+ New Reminder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onQuickVoiceClick)
                        .testTag("home_quick_voice_button"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = if (lang == AppLanguage.BN) "কাস্টম ভয়েস রিমাইন্ডার" else "Custom voice reminder",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }

        // Prominent Search Bar ("কোন কাজটি মনে রাখতে চান?")
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (lang == AppLanguage.BN) "কোন কাজটি মনে রাখতে চান?" else "What task do you want to remember?",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input"),
            )
        }

        // Live Search Results (when user types)
        if (searchQuery.isNotBlank()) {
            if (matchingSavedReminders.isNotEmpty()) {
                item {
                    Text(
                        text = if (lang == AppLanguage.BN) "সংরক্ষিত রিমাইন্ডার" else "Saved Reminders",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(matchingSavedReminders, key = { "saved_${it.id}" }) { r ->
                    ReminderCard(
                        reminder = r,
                        lang = lang,
                        onEdit = { onEditReminder(r) },
                        onComplete = { onCompleteReminder(r.id) },
                        onPauseResume = { onPauseResumeReminder(r) },
                        onDuplicate = { onDuplicateReminder(r) },
                        onDelete = { onDeleteReminder(r) },
                        onPreviewVoice = { onPreviewVoice(r) },
                    )
                }
            }

            item {
                Text(
                    text = if (lang == AppLanguage.BN) "কাজের তালিকা থেকে ফলাফল" else "Task Suggestions",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (searchResults.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = if (lang == AppLanguage.BN) {
                                    "কোনো মিল পাওয়া যায়নি। চাইলে এটি নতুন রিমাইন্ডার হিসেবে যোগ করুন।"
                                } else {
                                    "No matching template found. Add it as a custom reminder."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val customCat = CategoryCatalog.categoryById("custom")
                                    val sub = customCat.subcategories.first()
                                    onSearchTaskSelected(
                                        SearchTaskResult(
                                            category = customCat,
                                            subcategory = sub,
                                            task = com.example.data.TaskTemplate(
                                                id = "search_custom",
                                                titleBn = searchQuery.trim(),
                                                titleEn = searchQuery.trim(),
                                                isCustom = true,
                                            ),
                                        ),
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (lang == AppLanguage.BN) "\"${searchQuery.trim()}\" যোগ করুন" else "Add \"${searchQuery.trim()}\"")
                            }
                        }
                    }
                }
            } else {
                items(searchResults, key = { "${it.category.id}_${it.task.id}" }) { res ->
                    val vis = categoryVisualFor(res.category.id)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSearchTaskSelected(res) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(vis.bgColor, RoundedCornerShape(12.dp)),
                            ) {
                                Icon(vis.icon, contentDescription = null, tint = vis.fgColor, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = res.task.title(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${res.category.name(lang)} • ${res.subcategory.name(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        } else {
            // Overdue alert banner if any overdue exists
            if (stats.overdueCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenSection(HomeSectionFilter.OVERDUE) },
                        shape = RoundedCornerShape(18.dp),
                        color = statusColors.overdueBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = statusColors.overdue,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.BN) {
                                        "${LocalizationUtils.formatNumber(stats.overdueCount, lang)} টি কাজের সময় পেরিয়ে গেছে"
                                    } else {
                                        "${stats.overdueCount} overdue reminder(s)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = statusColors.overdue,
                                )
                                Text(
                                    text = if (lang == AppLanguage.BN) "দেখতে ও সম্পন্ন করতে ট্যাপ করুন" else "Tap to review and complete",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = statusColors.overdue.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }

            // 8 Main Dashboard Sections (2-column clean grid)
            item {
                Text(
                    text = if (lang == AppLanguage.BN) "রিমাইন্ডার বিভাগ" else "Dashboard Sections",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (rowItems in sections.chunked(2)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (item in rowItems) {
                                DashboardSectionCard(
                                    item = item,
                                    lang = lang,
                                    onClick = { onOpenSection(item.filter) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Upcoming reminders preview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) "আসন্ন রিমাইন্ডার" else "Upcoming Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (reminders.isNotEmpty()) {
                        TextButton(onClick = { onOpenSection(HomeSectionFilter.ALL) }) {
                            Text(if (lang == AppLanguage.BN) "সব দেখুন" else "See all")
                        }
                    }
                }
            }

            if (upcomingPreview.isEmpty()) {
                item {
                    EmptyRemindersView(
                        title = if (lang == AppLanguage.BN) {
                            "কোনো রিমাইন্ডার এখনো সেট করা হয়নি"
                        } else {
                            "No reminders scheduled yet"
                        },
                        subtitle = if (lang == AppLanguage.BN) {
                            "উপরের “+ নতুন রিমাইন্ডার” বাটনে ট্যাপ করে মাত্র ১৫ সেকেন্ডে আপনার প্রথম ভয়েস রিমাইন্ডার তৈরি করুন।"
                        } else {
                            "Tap “+ New Reminder” above to create your first Bengali voice reminder in seconds."
                        },
                        action = {
                            Button(
                                onClick = onNewReminderClick,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (lang == AppLanguage.BN) "রিমাইন্ডার শুরু করুন" else "Create First Reminder")
                            }
                        },
                    )
                }
            } else {
                items(upcomingPreview, key = { it.id }) { reminder ->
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
    }
}

@Composable
private fun HeroMetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DashboardSectionCard(
    item: HomeSectionItem,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_section_${item.filter.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .background(item.accentBg, RoundedCornerShape(12.dp)),
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = LocalizationUtils.formatNumber(item.count, lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.filter.label(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
