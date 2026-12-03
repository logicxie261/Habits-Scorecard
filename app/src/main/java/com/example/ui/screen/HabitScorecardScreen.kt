package com.example.ui.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.HabitEntity
import com.example.notifications.HabitNotificationHelper
import com.example.ui.components.CustomDurationDialog
import com.example.ui.components.EditHabitSheet
import com.example.ui.components.HabitEmptyStateCard
import com.example.ui.components.HabitListCard
import com.example.ui.components.HabitListSectionHeader
import com.example.ui.components.HorizontalCategoryStrip
import com.example.ui.components.InfoGuideSheet
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.OneUiNavigationDrawerContent
import com.example.ui.components.OneUiTimePickerDialog
import com.example.ui.components.PillToastOverlay
import com.example.ui.components.QuickAddBottomBar
import com.example.ui.components.ReminderTopBar
import com.example.ui.components.ResetTodaySheet
import com.example.ui.components.SamsungHeadsUpBanner
import com.example.ui.components.SortControlRow
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.HabitScorecardUiState
import com.example.ui.viewmodel.HabitScorecardViewModel
import kotlinx.coroutines.launch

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
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var showQuickTimePicker by remember { mutableStateOf(false) }
    var showQuickCustomDuration by remember { mutableStateOf(false) }
    var hasPromptedNotifPermission by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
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

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val pickedUri = data?.let {
                IntentCompat.getParcelableExtra(
                    it,
                    RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                    Uri::class.java
                )
            }
            if (pickedUri == null) {
                viewModel.selectNotificationSound(
                    uriString = "silent",
                    title = context.getString(R.string.sound_preset_silent)
                )
            } else {
                val resolvedTitle = HabitNotificationHelper.resolveSoundTitle(context, pickedUri)
                viewModel.selectNotificationSound(
                    uriString = pickedUri.toString(),
                    title = resolvedTitle
                )
            }
        }
    }

    val launchRingtonePicker: () -> Unit = {
        val existingUri = HabitNotificationHelper.resolveSoundUri(uiState.notificationSoundUri)
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, context.getString(R.string.notif_pick_sound_title))
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
        }
        runCatching { ringtonePickerLauncher.launch(intent) }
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

    BackHandler(
        enabled = drawerState.isOpen ||
            uiState.isSearchActive ||
            uiState.activeSheet != ActiveSheet.None ||
            showQuickTimePicker ||
            showQuickCustomDuration ||
            uiState.activeHeadsUpHabit != null
    ) {
        when {
            drawerState.isOpen -> coroutineScope.launch { drawerState.close() }
            showQuickCustomDuration -> showQuickCustomDuration = false
            showQuickTimePicker -> showQuickTimePicker = false
            uiState.activeSheet != ActiveSheet.None -> viewModel.closeSheet()
            uiState.isSearchActive -> viewModel.toggleSearchActive(false)
            uiState.activeHeadsUpHabit != null -> viewModel.dismissHeadsUp()
        }
    }

    val pastHeader = stringResource(R.string.section_past_and_active)
    val todayHeader = stringResource(R.string.section_today)
    val completedHeader = stringResource(R.string.section_completed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            OneUiNavigationDrawerContent(
                selectedFilter = uiState.currentFilter,
                dailyScore = uiState.dailyScore,
                completedCount = uiState.completedCount,
                totalCount = uiState.totalCount,
                positiveCount = uiState.positiveCount,
                neutralCount = uiState.neutralCount,
                negativeCount = uiState.negativeCount,
                isDarkTheme = isDarkTheme,
                notificationSoundTitle = uiState.notificationSoundTitle,
                onSelectFilter = { filter ->
                    viewModel.setFilter(filter)
                    coroutineScope.launch { drawerState.close() }
                },
                onOpenNotifications = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.openSheet(ActiveSheet.NotificationCenter)
                },
                onOpenReset = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.openSheet(ActiveSheet.ResetConfirm)
                },
                onToggleTheme = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.toggleDarkMode(isDarkTheme)
                },
                onOpenInfo = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.openSheet(ActiveSheet.InfoGuide)
                }
            )
        }
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = modifier.fillMaxSize()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpandedLayout = maxWidth >= 840.dp

                Box(modifier = Modifier.fillMaxSize()) {
                    if (isExpandedLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.42f)
                                    .padding(bottom = 140.dp)
                            ) {
                                ReminderTopBar(
                                    activeFilter = uiState.currentFilter,
                                    dailyScore = uiState.dailyScore,
                                    isSearchActive = uiState.isSearchActive,
                                    searchQuery = uiState.searchQuery,
                                    isDarkTheme = isDarkTheme,
                                    hasNotificationPermission = uiState.hasNotificationPermission,
                                    onOpenMenu = { coroutineScope.launch { drawerState.open() } },
                                    onToggleSearch = viewModel::toggleSearchActive,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) },
                                    onOpenInfo = { viewModel.openSheet(ActiveSheet.InfoGuide) },
                                    onOpenReset = { viewModel.openSheet(ActiveSheet.ResetConfirm) },
                                    onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalCategoryStrip(
                                    selectedFilter = uiState.currentFilter,
                                    activeReminderCount = uiState.activeReminderCount,
                                    totalCount = uiState.totalCount,
                                    positiveCount = uiState.positiveCount,
                                    neutralCount = uiState.neutralCount,
                                    negativeCount = uiState.negativeCount,
                                    completedCount = uiState.completedCount,
                                    onSelectFilter = viewModel::setFilter,
                                    onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) }
                                )
                            }

                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(top = 6.dp, bottom = 184.dp),
                                modifier = Modifier.weight(0.58f)
                            ) {
                                item {
                                    SortControlRow(
                                        sortMode = uiState.sortMode,
                                        sortAscending = uiState.sortAscending,
                                        onCycleSortMode = viewModel::cycleSortMode,
                                        onToggleDirection = viewModel::toggleSortDirection
                                    )
                                }
                                groupedHabitSections(
                                    uiState = uiState,
                                    pastHeader = pastHeader,
                                    todayHeader = todayHeader,
                                    completedHeader = completedHeader,
                                    maxWidthConstrain = false,
                                    onToggleComplete = viewModel::toggleHabitComplete,
                                    onEditHabit = { viewModel.openSheet(ActiveSheet.EditHabit(it)) },
                                    onToggleReminder = viewModel::toggleHabitReminder,
                                    onCycleScore = viewModel::cycleHabitScore,
                                    onRestartTimer = viewModel::restartDurationTimer
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 184.dp
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            item {
                                Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                    ReminderTopBar(
                                        activeFilter = uiState.currentFilter,
                                        dailyScore = uiState.dailyScore,
                                        isSearchActive = uiState.isSearchActive,
                                        searchQuery = uiState.searchQuery,
                                        isDarkTheme = isDarkTheme,
                                        hasNotificationPermission = uiState.hasNotificationPermission,
                                        onOpenMenu = { coroutineScope.launch { drawerState.open() } },
                                        onToggleSearch = viewModel::toggleSearchActive,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) },
                                        onOpenInfo = { viewModel.openSheet(ActiveSheet.InfoGuide) },
                                        onOpenReset = { viewModel.openSheet(ActiveSheet.ResetConfirm) },
                                        onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) }
                                    )
                                }
                            }

                            item {
                                Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                    HorizontalCategoryStrip(
                                        selectedFilter = uiState.currentFilter,
                                        activeReminderCount = uiState.activeReminderCount,
                                        totalCount = uiState.totalCount,
                                        positiveCount = uiState.positiveCount,
                                        neutralCount = uiState.neutralCount,
                                        negativeCount = uiState.negativeCount,
                                        completedCount = uiState.completedCount,
                                        onSelectFilter = viewModel::setFilter,
                                        onOpenNotifications = { viewModel.openSheet(ActiveSheet.NotificationCenter) }
                                    )
                                }
                            }

                            item {
                                Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                    SortControlRow(
                                        sortMode = uiState.sortMode,
                                        sortAscending = uiState.sortAscending,
                                        onCycleSortMode = viewModel::cycleSortMode,
                                        onToggleDirection = viewModel::toggleSortDirection
                                    )
                                }
                            }

                            groupedHabitSections(
                                uiState = uiState,
                                pastHeader = pastHeader,
                                todayHeader = todayHeader,
                                completedHeader = completedHeader,
                                maxWidthConstrain = true,
                                onToggleComplete = viewModel::toggleHabitComplete,
                                onEditHabit = { viewModel.openSheet(ActiveSheet.EditHabit(it)) },
                                onToggleReminder = viewModel::toggleHabitReminder,
                                onCycleScore = viewModel::cycleHabitScore,
                                onRestartTimer = viewModel::restartDurationTimer
                            )
                        }
                    }

                    // Bottom Samsung Reminder Quick-Add Pill + Circular '+' FAB
                    QuickAddBottomBar(
                        title = uiState.quickAddTitle,
                        time = uiState.quickAddTime,
                        hasCustomTime = uiState.quickAddHasCustomTime,
                        selectedType = uiState.quickAddType,
                        reminderEnabled = uiState.quickAddReminderEnabled,
                        selectedDurationMinutes = uiState.quickAddDurationMinutes,
                        selectedRepeat = uiState.quickAddRepeat,
                        nowMillis = uiState.nowMillis,
                        onTitleChange = viewModel::updateQuickAddTitle,
                        onTimeClick = { showQuickTimePicker = true },
                        onToggleReminder = viewModel::toggleQuickAddReminder,
                        onSelectType = viewModel::selectQuickAddType,
                        onSelectDuration = viewModel::selectQuickAddDuration,
                        onSelectRepeat = viewModel::selectQuickAddRepeat,
                        onOpenCustomDuration = { showQuickCustomDuration = true },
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

    if (showQuickCustomDuration) {
        CustomDurationDialog(
            initialMinutes = if (uiState.quickAddDurationMinutes > 0) uiState.quickAddDurationMinutes else 20,
            onDismiss = { showQuickCustomDuration = false },
            onConfirm = { minutes ->
                viewModel.selectQuickAddDuration(minutes)
                showQuickCustomDuration = false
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
                notificationSoundUri = uiState.notificationSoundUri,
                notificationSoundTitle = uiState.notificationSoundTitle,
                onRequestPermission = requestNotificationAccess,
                onToggleSound = viewModel::toggleReminderSound,
                onSelectPresetSound = viewModel::selectNotificationSound,
                onPickSystemSound = launchRingtonePicker,
                onTriggerTestReminder = viewModel::triggerTestReminder,
                onDismiss = viewModel::closeSheet
            )
        }
        is ActiveSheet.EditHabit -> {
            EditHabitSheet(
                habit = sheet.habit,
                onDismiss = viewModel::closeSheet,
                onDelete = { viewModel.deleteHabit(sheet.habit) },
                onSave = { title, type, time, reminderEnabled, durationMinutes, repeatFrequency ->
                    viewModel.saveHabitEdit(
                        habit = sheet.habit,
                        newTitle = title,
                        newType = type,
                        newTime = time,
                        reminderEnabled = reminderEnabled,
                        durationMinutes = durationMinutes,
                        repeatFrequency = repeatFrequency
                    )
                }
            )
        }
    }
}

private fun LazyListScope.groupedHabitSections(
    uiState: HabitScorecardUiState,
    pastHeader: String,
    todayHeader: String,
    completedHeader: String,
    maxWidthConstrain: Boolean,
    onToggleComplete: (HabitEntity) -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onToggleReminder: (HabitEntity) -> Unit,
    onCycleScore: (HabitEntity) -> Unit,
    onRestartTimer: (HabitEntity) -> Unit
) {
    if (uiState.filteredHabits.isEmpty()) {
        item(key = "empty_state") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                HabitEmptyStateCard(isSearchResult = uiState.searchQuery.isNotBlank())
            }
        }
        return
    }

    if (uiState.pastOrActiveHabits.isNotEmpty()) {
        item(key = "header_past") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                HabitListSectionHeader(title = pastHeader)
            }
        }
        item(key = "card_past") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                HabitListCard(
                    habits = uiState.pastOrActiveHabits,
                    nowMillis = uiState.nowMillis,
                    onToggleComplete = onToggleComplete,
                    onEditHabit = onEditHabit,
                    onToggleReminder = onToggleReminder,
                    onCycleScore = onCycleScore,
                    onRestartTimer = onRestartTimer
                )
            }
        }
    }

    if (uiState.todayHabits.isNotEmpty()) {
        item(key = "header_today") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                Spacer(modifier = Modifier.height(10.dp))
                HabitListSectionHeader(title = todayHeader)
            }
        }
        item(key = "card_today") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                HabitListCard(
                    habits = uiState.todayHabits,
                    nowMillis = uiState.nowMillis,
                    onToggleComplete = onToggleComplete,
                    onEditHabit = onEditHabit,
                    onToggleReminder = onToggleReminder,
                    onCycleScore = onCycleScore,
                    onRestartTimer = onRestartTimer
                )
            }
        }
    }

    if (uiState.completedGroupHabits.isNotEmpty()) {
        item(key = "header_completed") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                Spacer(modifier = Modifier.height(10.dp))
                HabitListSectionHeader(title = completedHeader)
            }
        }
        item(key = "card_completed") {
            SectionWrapper(maxWidthConstrain = maxWidthConstrain) {
                HabitListCard(
                    habits = uiState.completedGroupHabits,
                    nowMillis = uiState.nowMillis,
                    onToggleComplete = onToggleComplete,
                    onEditHabit = onEditHabit,
                    onToggleReminder = onToggleReminder,
                    onCycleScore = onCycleScore,
                    onRestartTimer = onRestartTimer
                )
            }
        }
    }
}

@Composable
private fun SectionWrapper(
    maxWidthConstrain: Boolean,
    content: @Composable () -> Unit
) {
    Column(
        modifier = if (maxWidthConstrain) {
            Modifier.widthIn(max = 600.dp).fillMaxWidth()
        } else {
            Modifier.fillMaxWidth()
        }
    ) {
        content()
    }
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
