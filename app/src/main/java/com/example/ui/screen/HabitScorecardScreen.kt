package com.example.ui.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.HabitFilter
import com.example.ui.components.CategorySummaryGrid
import com.example.ui.components.EditHabitSheet
import com.example.ui.components.HabitListCard
import com.example.ui.components.HabitListSectionHeader
import com.example.ui.components.HeroScoreHeader
import com.example.ui.components.InfoGuideSheet
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.OneUiTimePickerDialog
import com.example.ui.components.PillToastOverlay
import com.example.ui.components.QuickAddBottomBar
import com.example.ui.components.ResetTodaySheet
import com.example.ui.components.SamsungHeadsUpBanner
import com.example.ui.components.StickyCompactHeader
import com.example.ui.components.TopUtilityBar
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.HabitScorecardUiState
import com.example.ui.viewmodel.HabitScorecardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HabitScorecardScreen(
    uiState: HabitScorecardUiState,
    isDarkTheme: Boolean,
    viewModel: HabitScorecardViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()
    var showQuickTimePicker by remember { mutableStateOf(false) }

    var hasPromptedNotifPermission by remember { mutableStateOf(false) }
    var formattedDate by remember { mutableStateOf(formatTodayIndonesian()) }

    // Refresh permission state and date label when returning from system settings or after midnight
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
                formattedDate = formatTodayIndonesian()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val activity = context as? Activity
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            if (!canAskAgain && hasPromptedNotifPermission) {
                openAppNotificationSettings(context)
            }
        }
        hasPromptedNotifPermission = true
        viewModel.onNotificationPermissionResult(granted)
    }

    val requestNotificationAccess: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (uiState.hasNotificationPermission) {
                openAppNotificationSettings(context)
            } else {
                val activity = context as? Activity
                val canAskAgain = activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                if (hasPromptedNotifPermission && !canAskAgain) {
                    openAppNotificationSettings(context)
                } else {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            openAppNotificationSettings(context)
        }
    }

    // Back handling for open sheets, picker, or active heads-up banner
    BackHandler(
        enabled = uiState.activeSheet != ActiveSheet.None ||
            showQuickTimePicker ||
            uiState.activeHeadsUpHabit != null
    ) {
        when {
            showQuickTimePicker -> showQuickTimePicker = false
            uiState.activeSheet != ActiveSheet.None -> viewModel.closeSheet()
            uiState.activeHeadsUpHabit != null -> viewModel.dismissHeadsUp()
        }
    }

    val isScrolledPastHero by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 180
        }
    }
    val heroCollapseFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 180f).coerceIn(0f, 1f)
        }
    }
    val formattedScore = if (uiState.dailyScore > 0) "+${uiState.dailyScore}" else uiState.dailyScore.toString()
    val sectionTitle = when (uiState.currentFilter) {
        HabitFilter.ALL -> stringResource(R.string.section_all_habits)
        HabitFilter.POSITIVE -> stringResource(R.string.section_positive_habits)
        HabitFilter.NEUTRAL -> stringResource(R.string.section_neutral_habits)
        HabitFilter.NEGATIVE -> stringResource(R.string.section_negative_habits)
        HabitFilter.COMPLETED -> stringResource(R.string.section_completed_habits)
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedLayout = maxWidth >= 840.dp

            Box(modifier = Modifier.fillMaxSize()) {
                if (isExpandedLayout) {
                    // Adaptive two-pane layout for tablets/foldables
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.44f)
                                .padding(bottom = 120.dp)
                        ) {
                            TopUtilityBar(
                                dateLabel = formattedDate,
                                isDarkTheme = isDarkTheme,
                                hasNotificationPermission = uiState.hasNotificationPermission,
                                onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) },
                                onOpenInfo = { viewModel.openSheet(ActiveSheet.InfoGuide) },
                                onOpenReset = { viewModel.openSheet(ActiveSheet.ResetConfirm) },
                                onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) }
                            )
                            HeroScoreHeader(
                                dailyScore = uiState.dailyScore,
                                completedCount = uiState.completedCount,
                                totalCount = uiState.totalCount,
                                collapseFraction = 0f
                            )
                            CategorySummaryGrid(
                                selectedFilter = uiState.currentFilter,
                                totalCount = uiState.totalCount,
                                positiveCount = uiState.positiveCount,
                                neutralCount = uiState.neutralCount,
                                negativeCount = uiState.negativeCount,
                                completedCount = uiState.completedCount,
                                onSelectFilter = viewModel::setFilter
                            )
                        }

                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(top = 12.dp, bottom = 156.dp),
                            modifier = Modifier.weight(0.56f)
                        ) {
                            item {
                                HabitListSectionHeader(title = sectionTitle)
                            }
                            item {
                                HabitListCard(
                                    habits = uiState.filteredHabits,
                                    onToggleComplete = viewModel::toggleHabitComplete,
                                    onEditHabit = { viewModel.openSheet(ActiveSheet.EditHabit(it)) },
                                    onToggleReminder = viewModel::toggleHabitReminder,
                                    onCycleScore = viewModel::cycleHabitScore,
                                    onDeleteHabit = viewModel::deleteHabit
                                )
                            }
                        }
                    }
                } else {
                    // Mobile One UI centered layout
                    LazyColumn(
                        state = listState,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 164.dp
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        item {
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                TopUtilityBar(
                                    dateLabel = formattedDate,
                                    isDarkTheme = isDarkTheme,
                                    hasNotificationPermission = uiState.hasNotificationPermission,
                                    onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) },
                                    onOpenInfo = { viewModel.openSheet(ActiveSheet.InfoGuide) },
                                    onOpenReset = { viewModel.openSheet(ActiveSheet.ResetConfirm) },
                                    onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) }
                                )
                            }
                        }

                        item {
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                HeroScoreHeader(
                                    dailyScore = uiState.dailyScore,
                                    completedCount = uiState.completedCount,
                                    totalCount = uiState.totalCount,
                                    collapseFraction = heroCollapseFraction
                                )
                            }
                        }

                        item {
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                CategorySummaryGrid(
                                    selectedFilter = uiState.currentFilter,
                                    totalCount = uiState.totalCount,
                                    positiveCount = uiState.positiveCount,
                                    neutralCount = uiState.neutralCount,
                                    negativeCount = uiState.negativeCount,
                                    completedCount = uiState.completedCount,
                                    onSelectFilter = viewModel::setFilter
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                HabitListSectionHeader(title = sectionTitle)
                            }
                        }

                        item {
                            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                HabitListCard(
                                    habits = uiState.filteredHabits,
                                    onToggleComplete = viewModel::toggleHabitComplete,
                                    onEditHabit = { viewModel.openSheet(ActiveSheet.EditHabit(it)) },
                                    onToggleReminder = viewModel::toggleHabitReminder,
                                    onCycleScore = viewModel::cycleHabitScore,
                                    onDeleteHabit = viewModel::deleteHabit
                                )
                            }
                        }
                    }

                    StickyCompactHeader(
                        visible = isScrolledPastHero,
                        formattedScore = formattedScore,
                        isDarkTheme = isDarkTheme,
                        hasNotificationPermission = uiState.hasNotificationPermission,
                        onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) },
                        onOpenReset = { viewModel.openSheet(ActiveSheet.ResetConfirm) },
                        onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }

                // Bottom Thumb-Friendly Quick-Add Bar
                QuickAddBottomBar(
                    title = uiState.quickAddTitle,
                    time = uiState.quickAddTime,
                    selectedType = uiState.quickAddType,
                    reminderEnabled = uiState.quickAddReminderEnabled,
                    onTitleChange = viewModel::updateQuickAddTitle,
                    onTimeClick = { showQuickTimePicker = true },
                    onToggleReminder = viewModel::toggleQuickAddReminder,
                    onSelectType = viewModel::selectQuickAddType,
                    onSubmit = viewModel::addQuickHabit,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 632.dp)
                )

                // Top In-App Samsung Heads-Up Reminder Banner
                SamsungHeadsUpBanner(
                    habit = uiState.activeHeadsUpHabit,
                    onDismiss = viewModel::dismissHeadsUp,
                    onSnooze = viewModel::snoozeActiveHeadsUp,
                    onComplete = viewModel::completeActiveHeadsUp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Top Pill Toast Feedback
                PillToastOverlay(
                    toast = uiState.toastBanner,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }

    if (showQuickTimePicker) {
        OneUiTimePickerDialog(
            initialTime = uiState.quickAddTime,
            onDismiss = { showQuickTimePicker = false },
            onConfirm = { picked ->
                viewModel.updateQuickAddTime(picked)
                showQuickTimePicker = false
            }
        )
    }

    when (val sheet = uiState.activeSheet) {
        ActiveSheet.None -> Unit
        ActiveSheet.ResetConfirm -> {
            ResetTodaySheet(
                onDismiss = viewModel::closeSheet,
                onConfirmReset = viewModel::confirmResetToday
            )
        }
        ActiveSheet.InfoGuide -> {
            InfoGuideSheet(onDismiss = viewModel::closeSheet)
        }
        ActiveSheet.NotificationCenter -> {
            NotificationCenterSheet(
                hasNotificationPermission = uiState.hasNotificationPermission,
                isSoundEnabled = uiState.isReminderSoundEnabled,
                onRequestPermission = requestNotificationAccess,
                onToggleSound = viewModel::toggleReminderSound,
                onTriggerTestReminder = viewModel::triggerTestReminder,
                onDismiss = viewModel::closeSheet
            )
        }
        is ActiveSheet.EditHabit -> {
            EditHabitSheet(
                habit = sheet.habit,
                onDismiss = viewModel::closeSheet,
                onSave = { title, time, reminderEnabled ->
                    viewModel.saveHabitEdit(sheet.habit, title, time, reminderEnabled)
                }
            )
        }
    }
}

private fun formatTodayIndonesian(): String {
    val localeId = Locale.forLanguageTag("id-ID")
    return SimpleDateFormat("EEEE, d MMMM", localeId).format(Date())
}

private fun openAppNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    }
    runCatching { context.startActivity(intent) }.onFailure {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        runCatching { context.startActivity(fallback) }
    }
}
