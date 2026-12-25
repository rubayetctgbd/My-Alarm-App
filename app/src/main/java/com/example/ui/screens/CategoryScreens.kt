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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CategoryDef
import com.example.data.LocalizationUtils
import com.example.data.SubcategoryDef
import com.example.data.TaskTemplate
import com.example.ui.components.categoryVisualFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerScreen(
    categories: List<CategoryDef>,
    lang: AppLanguage,
    onBack: () -> Unit,
    onSelectCategory: (CategoryDef) -> Unit,
    onQuickCustomVoice: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(categories, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) categories else categories.filter { cat ->
            cat.nameBn.lowercase().contains(q) ||
                cat.nameEn.lowercase().contains(q) ||
                cat.subcategories.any { s ->
                    s.nameBn.lowercase().contains(q) ||
                        s.nameEn.lowercase().contains(q) ||
                        s.tasks.any { t ->
                            t.titleBn.lowercase().contains(q) || t.titleEn.lowercase().contains(q)
                        }
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.BN) "কাজের ধরন বেছে নিন" else "Choose a Category",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = if (lang == AppLanguage.BN) "ধাপ ১: বিভাগ নির্বাচন করুন" else "Step 1: Select a category",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("categories_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(if (lang == AppLanguage.BN) "কোন কাজটি মনে রাখতে চান?" else "Search categories or tasks...")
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
                        .testTag("categories_search_input"),
                )
            }

            // Quick custom voice reminder card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onQuickCustomVoice)
                        .testTag("categories_quick_voice_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp)),
                        ) {
                            Icon(Icons.Rounded.Mic, null, tint = MaterialTheme.colorScheme.onSecondary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLanguage.BN) "কাস্টম ভয়েস রিমাইন্ডার" else "Custom Voice Reminder",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (lang == AppLanguage.BN) "নিজের ভাষায় লিখে সরাসরি রিমাইন্ডার বানান" else "Type anything and speak it in Bengali",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { category ->
                val vis = categoryVisualFor(category.id)
                val taskCount = category.subcategories.sumOf { it.tasks.size }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectCategory(category) }
                        .testTag("category_card_${category.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .background(vis.bgColor, RoundedCornerShape(16.dp)),
                        ) {
                            Icon(vis.icon, contentDescription = null, tint = vis.fgColor, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.name(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (lang == AppLanguage.BN) {
                                    "${LocalizationUtils.formatNumber(taskCount, lang)} টি কাজের তালিকা"
                                } else {
                                    "$taskCount tasks available"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryTasksScreen(
    category: CategoryDef,
    lang: AppLanguage,
    onBack: () -> Unit,
    onSelectTask: (SubcategoryDef, TaskTemplate) -> Unit,
    onAddCustomTask: (subcategoryId: String, titleBn: String, titleEn: String) -> Unit,
    onEditTaskTemplate: (subcategoryId: String, taskId: String, titleBn: String, titleEn: String) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var showAddDialogForSub by remember { mutableStateOf<SubcategoryDef?>(null) }
    var editingTaskPair by remember { mutableStateOf<Pair<SubcategoryDef, TaskTemplate>?>(null) }

    val vis = categoryVisualFor(category.id)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(category.name(lang), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (lang == AppLanguage.BN) "ধাপ ২: কাজটি বেছে নিন" else "Step 2: Pick a task",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tasks_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (category.isMedicalCategory) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (lang == AppLanguage.BN) {
                                "সতর্কতা: এই অ্যাপ কোনো ওষুধ বা মাত্রা নির্ধারণ করে না। অনুগ্রহ করে আপনার চিকিৎসকের নির্দেশনা অনুযায়ী সময়সূচি দিন।"
                            } else {
                                "Notice: This app never prescribes medication or dosage. Enter schedules only as directed by your healthcare professional."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(if (lang == AppLanguage.BN) "এই বিভাগে কাজ খুঁজুন..." else "Search tasks in this category...")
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
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            category.subcategories.forEach { sub ->
                val tasks = sub.tasks.filter { t ->
                    val q = search.trim().lowercase()
                    q.isEmpty() || t.titleBn.lowercase().contains(q) || t.titleEn.lowercase().contains(q)
                }
                item(key = "sub_${sub.id}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = sub.name(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(
                            onClick = { showAddDialogForSub = sub },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (lang == AppLanguage.BN) "নতুন কাজ" else "Add Task", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                items(tasks, key = { "${sub.id}_${it.id}" }) { task ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectTask(sub, task) }
                            .testTag("task_item_${task.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(vis.bgColor, RoundedCornerShape(10.dp)),
                            ) {
                                Icon(vis.icon, null, tint = vis.fgColor, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = task.title(lang),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { editingTaskPair = sub to task },
                                modifier = Modifier.testTag("edit_task_${task.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    showAddDialogForSub?.let { sub ->
        TaskNameDialog(
            title = if (lang == AppLanguage.BN) "নতুন কাজ যোগ করুন" else "Add Custom Task",
            initialBn = "",
            initialEn = "",
            lang = lang,
            onDismiss = { showAddDialogForSub = null },
            onSave = { bn, en ->
                onAddCustomTask(sub.id, bn, en)
                showAddDialogForSub = null
            },
        )
    }

    editingTaskPair?.let { (sub, task) ->
        TaskNameDialog(
            title = if (lang == AppLanguage.BN) "কাজের নাম সম্পাদনা করুন" else "Edit Task Name",
            initialBn = task.titleBn,
            initialEn = task.titleEn,
            lang = lang,
            onDismiss = { editingTaskPair = null },
            onSave = { bn, en ->
                onEditTaskTemplate(sub.id, task.id, bn, en)
                editingTaskPair = null
            },
        )
    }
}

@Composable
private fun TaskNameDialog(
    title: String,
    initialBn: String,
    initialEn: String,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var textBn by remember { mutableStateOf(initialBn) }
    var textEn by remember { mutableStateOf(initialEn) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = textBn,
                    onValueChange = { textBn = it },
                    label = { Text(if (lang == AppLanguage.BN) "কাজের নাম (বাংলা)" else "Task Name (Bengali)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = textEn,
                    onValueChange = { textEn = it },
                    label = { Text(if (lang == AppLanguage.BN) "ইংরেজি নাম (ঐচ্ছিক)" else "English Name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (textBn.isNotBlank()) onSave(textBn.trim(), textEn.trim()) },
                enabled = textBn.isNotBlank(),
            ) {
                Text(if (lang == AppLanguage.BN) "সংরক্ষণ করুন" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (lang == AppLanguage.BN) "বাতিল" else "Cancel")
            }
        },
    )
}
