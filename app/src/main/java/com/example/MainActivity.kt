package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppLanguage
import com.example.data.LocalizationUtils
import com.example.data.StoredStatus
import com.example.data.ThemeMode
import com.example.data.VoiceGender
import com.example.ui.MainViewModel
import com.example.ui.screens.AlarmSetupScreen
import com.example.ui.screens.CategoryPickerScreen
import com.example.ui.screens.CategoryTasksScreen
import com.example.ui.screens.CustomVoiceReminderScreen
import com.example.ui.screens.FinanceDashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReminderManageScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyAlarmTheme

private object Routes {
    const val HOME = "home"
    const val MANAGE = "manage"
    const val FINANCE = "finance"
    const val SETTINGS = "settings"
    const val CATEGORIES = "categories"
    const val CATEGORY_TASKS = "category_tasks/{categoryId}"
    const val SETUP = "setup"
    const val CUSTOM_VOICE = "custom_voice"
}

private data class BottomTab(
    val route: String,
    val labelBn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                )
            }
            MyAlarmTheme(darkTheme = darkTheme) {
                MyAlarmRoot(viewModel = viewModel, isDarkTheme = darkTheme)
            }
        }
    }
}

@Composable
private fun MyAlarmRoot(viewModel: MainViewModel, isDarkTheme: Boolean) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.HOME

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val activeSection by viewModel.selectedHomeSection.collectAsStateWithLifecycle()
    val setupDraft by viewModel.setupDraft.collectAsStateWithLifecycle()
    val voiceStatus by viewModel.voiceStatus.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val lang = settings.language

    // Runtime notification permission request on Android 13+
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val tabs = remember {
        listOf(
            BottomTab(Routes.HOME, "হোম", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
            BottomTab(Routes.MANAGE, "তালিকা", "Reminders", Icons.Rounded.ListAlt, Icons.Outlined.ListAlt),
            BottomTab(Routes.FINANCE, "হিসাব", "Finance", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
            BottomTab(Routes.SETTINGS, "সেটিংস", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings),
        )
    }

    val showChrome = currentRoute in setOf(Routes.HOME, Routes.MANAGE, Routes.FINANCE, Routes.SETTINGS)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && showChrome

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = if (lang == AppLanguage.BN) tab.labelBn else tab.labelEn,
                                    )
                                },
                                label = {
                                    Text(if (lang == AppLanguage.BN) tab.labelBn else tab.labelEn)
                                },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (showChrome) Modifier.statusBarsPadding() else Modifier),
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(Routes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = if (lang == AppLanguage.BN) tab.labelBn else tab.labelEn,
                                    )
                                },
                                label = { Text(if (lang == AppLanguage.BN) tab.labelBn else tab.labelEn) },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.widthIn(max = 760.dp),
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                lang = lang,
                                isDarkTheme = isDarkTheme,
                                stats = stats,
                                reminders = reminders,
                                categories = categories,
                                onToggleThemeMode = {
                                    viewModel.setThemeMode(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                                },
                                onNewReminderClick = { navController.navigate(Routes.CATEGORIES) },
                                onQuickVoiceClick = { navController.navigate(Routes.CUSTOM_VOICE) },
                                onOpenSection = { section ->
                                    viewModel.selectHomeSection(section)
                                    navController.navigate(Routes.MANAGE) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onSearchTaskSelected = { res ->
                                    viewModel.prepareNewReminder(
                                        categoryId = res.category.id,
                                        subcategoryNameBn = res.subcategory.nameBn,
                                        subcategoryNameEn = res.subcategory.nameEn,
                                        title = res.task.title(lang),
                                        isFinancial = res.task.isFinancial || res.category.isFinancialCategory,
                                        isMedical = res.task.isMedical || res.category.isMedicalCategory,
                                    )
                                    navController.navigate(Routes.SETUP)
                                },
                                onEditReminder = { r ->
                                    viewModel.prepareEditReminder(r)
                                    navController.navigate(Routes.SETUP)
                                },
                                onCompleteReminder = { id -> viewModel.markCompleted(id) },
                                onPauseResumeReminder = { r ->
                                    if (r.status == StoredStatus.PAUSED.name) viewModel.resumeReminder(r) else viewModel.pauseReminder(r)
                                },
                                onDuplicateReminder = { r -> viewModel.duplicateReminder(r) },
                                onDeleteReminder = { r -> viewModel.deleteReminder(r) },
                                onPreviewVoice = { r ->
                                    val msg = LocalizationUtils.buildVoiceMessageForReminder(r, lang)
                                    viewModel.previewVoice(
                                        text = msg,
                                        gender = VoiceGender.fromName(r.voiceGender),
                                        speed = r.voiceSpeed,
                                        volume = r.voiceVolume,
                                        preferredVoiceName = r.preferredVoiceName,
                                    )
                                },
                            )
                        }

                        composable(Routes.MANAGE) {
                            ReminderManageScreen(
                                lang = lang,
                                reminders = reminders,
                                history = history,
                                categories = categories,
                                activeSection = activeSection,
                                onChangeSection = { viewModel.selectHomeSection(it) },
                                onNewReminderClick = { navController.navigate(Routes.CATEGORIES) },
                                onEditReminder = { r ->
                                    viewModel.prepareEditReminder(r)
                                    navController.navigate(Routes.SETUP)
                                },
                                onCompleteReminder = { id -> viewModel.markCompleted(id) },
                                onPauseResumeReminder = { r ->
                                    if (r.status == StoredStatus.PAUSED.name) viewModel.resumeReminder(r) else viewModel.pauseReminder(r)
                                },
                                onDuplicateReminder = { r -> viewModel.duplicateReminder(r) },
                                onDeleteReminder = { r -> viewModel.deleteReminder(r) },
                                onPreviewVoice = { r ->
                                    val msg = LocalizationUtils.buildVoiceMessageForReminder(r, lang)
                                    viewModel.previewVoice(
                                        text = msg,
                                        gender = VoiceGender.fromName(r.voiceGender),
                                        speed = r.voiceSpeed,
                                        volume = r.voiceVolume,
                                        preferredVoiceName = r.preferredVoiceName,
                                    )
                                },
                            )
                        }

                        composable(Routes.FINANCE) {
                            FinanceDashboardScreen(
                                lang = lang,
                                stats = stats,
                                reminders = reminders,
                                history = history,
                                onQuickAddBill = { titleBn, titleEn ->
                                    viewModel.prepareNewReminder(
                                        categoryId = "monthly",
                                        subcategoryNameBn = "টাকা-পয়সা ও বিল",
                                        subcategoryNameEn = "Money & Bills",
                                        title = if (lang == AppLanguage.BN) titleBn else titleEn,
                                        isFinancial = true,
                                        isMedical = false,
                                    )
                                    navController.navigate(Routes.SETUP)
                                },
                                onAddCustomFinancial = {
                                    viewModel.prepareNewReminder(
                                        categoryId = "monthly",
                                        subcategoryNameBn = "টাকা-পয়সা ও বিল",
                                        subcategoryNameEn = "Money & Bills",
                                        title = "",
                                        isFinancial = true,
                                        isMedical = false,
                                    )
                                    navController.navigate(Routes.SETUP)
                                },
                                onEditReminder = { r ->
                                    viewModel.prepareEditReminder(r)
                                    navController.navigate(Routes.SETUP)
                                },
                                onMarkPaid = { id -> viewModel.markPaymentPaid(id) },
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                voiceStatus = voiceStatus,
                                isSpeaking = isSpeaking,
                                onSetLanguage = viewModel::setLanguage,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetDefaultGender = viewModel::setDefaultVoiceGender,
                                onSetDefaultStyle = viewModel::setDefaultVoiceStyle,
                                onSetSpeed = viewModel::setDefaultVoiceSpeed,
                                onSetVolume = viewModel::setDefaultVoiceVolume,
                                onSetGreeting = viewModel::setGreetingEnabled,
                                onSetRepeatVoice = viewModel::setRepeatVoiceEnabled,
                                onSetVibration = viewModel::setVibrationEnabled,
                                onPreviewVoice = { text, gender -> viewModel.previewVoice(text, gender) },
                                onStopVoice = viewModel::stopVoicePreview,
                                onRefreshVoices = viewModel::refreshVoiceEngines,
                                onExportBackupJson = { viewModel.exportBackupJson() },
                                onImportBackupJson = viewModel::importBackupJson,
                                onDeleteAllData = viewModel::deleteAllData,
                            )
                        }

                        composable(Routes.CATEGORIES) {
                            CategoryPickerScreen(
                                categories = categories,
                                lang = lang,
                                onBack = { navController.popBackStack() },
                                onSelectCategory = { cat ->
                                    navController.navigate("category_tasks/${cat.id}")
                                },
                                onQuickCustomVoice = { navController.navigate(Routes.CUSTOM_VOICE) },
                            )
                        }

                        composable(
                            route = Routes.CATEGORY_TASKS,
                            arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
                        ) { entry ->
                            val categoryId = entry.arguments?.getString("categoryId") ?: "daily"
                            val cat = categories.firstOrNull { it.id == categoryId } ?: categories.first()
                            CategoryTasksScreen(
                                category = cat,
                                lang = lang,
                                onBack = { navController.popBackStack() },
                                onSelectTask = { sub, task ->
                                    viewModel.prepareNewReminder(
                                        categoryId = cat.id,
                                        subcategoryNameBn = sub.nameBn,
                                        subcategoryNameEn = sub.nameEn,
                                        title = task.title(lang),
                                        isFinancial = task.isFinancial || cat.isFinancialCategory,
                                        isMedical = task.isMedical || cat.isMedicalCategory,
                                    )
                                    navController.navigate(Routes.SETUP)
                                },
                                onAddCustomTask = { subId, bn, en ->
                                    viewModel.addCustomTaskToCategory(cat.id, subId, bn, en)
                                },
                                onEditTaskTemplate = { subId, taskId, bn, en ->
                                    viewModel.editTaskTemplateName(taskId, cat.id, subId, bn, en)
                                },
                            )
                        }

                        composable(Routes.SETUP) {
                            AlarmSetupScreen(
                                draft = setupDraft,
                                lang = lang,
                                voiceStatus = voiceStatus,
                                isSpeaking = isSpeaking,
                                onBack = { navController.popBackStack() },
                                onUpdateDraft = viewModel::updateDraft,
                                onPreviewVoice = { msg ->
                                    viewModel.previewVoice(
                                        text = msg,
                                        gender = setupDraft.voiceGender,
                                        speed = setupDraft.voiceSpeed,
                                        volume = setupDraft.voiceVolume,
                                        preferredVoiceName = setupDraft.preferredVoiceName,
                                    )
                                },
                                onStopVoice = viewModel::stopVoicePreview,
                                onSave = {
                                    viewModel.saveDraft {
                                        navController.popBackStack(Routes.HOME, inclusive = false)
                                    }
                                },
                            )
                        }

                        composable(Routes.CUSTOM_VOICE) {
                            CustomVoiceReminderScreen(
                                lang = lang,
                                defaultGender = settings.defaultVoiceGender,
                                isSpeaking = isSpeaking,
                                onBack = { navController.popBackStack() },
                                onPreviewVoice = { msg, g -> viewModel.previewVoice(msg, g) },
                                onStopVoice = viewModel::stopVoicePreview,
                                onSave = { msg, dateMillis, h, m, g, rep ->
                                    viewModel.saveQuickCustomVoiceReminder(msg, dateMillis, h, m, g, rep) {
                                        navController.popBackStack(Routes.HOME, inclusive = false)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
