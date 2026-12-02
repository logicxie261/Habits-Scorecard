package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.HabitEntity
import com.example.data.model.HabitFilter
import com.example.data.model.HabitType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.HabitRepository
import com.example.notifications.HabitNotificationHelper
import com.example.notifications.HabitReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data object ResetConfirm : ActiveSheet
    data object InfoGuide : ActiveSheet
    data object NotificationCenter : ActiveSheet
    data class EditHabit(val habit: HabitEntity) : ActiveSheet
}

data class ToastBanner(
    val id: Long,
    val message: String
)

data class HabitScorecardUiState(
    val allHabits: List<HabitEntity> = emptyList(),
    val filteredHabits: List<HabitEntity> = emptyList(),
    val currentFilter: HabitFilter = HabitFilter.ALL,
    val totalCount: Int = 0,
    val positiveCount: Int = 0,
    val neutralCount: Int = 0,
    val negativeCount: Int = 0,
    val completedCount: Int = 0,
    val dailyScore: Int = 0,
    val quickAddTitle: String = "",
    val quickAddTime: String = "07:00",
    val quickAddType: HabitType = HabitType.POSITIVE,
    val quickAddReminderEnabled: Boolean = true,
    val isDarkModeOverride: Boolean? = null,
    val isReminderSoundEnabled: Boolean = true,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val activeHeadsUpHabit: HabitEntity? = null,
    val toastBanner: ToastBanner? = null
)

class HabitScorecardViewModel(
    application: Application,
    private val habitRepository: HabitRepository,
    private val preferencesRepository: UserPreferencesRepository
) : AndroidViewModel(application) {

    private val appContext: Context get() = getApplication<Application>().applicationContext

    private val filterFlow = MutableStateFlow(HabitFilter.ALL)
    private val quickTitleFlow = MutableStateFlow("")
    private val quickTimeFlow = MutableStateFlow("07:00")
    private val quickTypeFlow = MutableStateFlow(HabitType.POSITIVE)
    private val quickReminderFlow = MutableStateFlow(true)
    private val activeSheetFlow = MutableStateFlow<ActiveSheet>(ActiveSheet.None)
    private val activeHeadsUpFlow = MutableStateFlow<HabitEntity?>(null)
    private val toastFlow = MutableStateFlow<ToastBanner?>(null)
    private val permissionStateFlow = MutableStateFlow(
        Pair(
            HabitNotificationHelper.hasNotificationPermission(appContext),
            HabitReminderScheduler.canScheduleExactAlarms(appContext)
        )
    )

    private var toastJob: Job? = null
    private var headsUpJob: Job? = null
    private val triggeredForegroundKeys = mutableSetOf<String>()

    private val quickFormFlow = combine(
        quickTitleFlow,
        quickTimeFlow,
        quickTypeFlow,
        quickReminderFlow
    ) { title, time, type, reminder ->
        Quad(title, time, type, reminder)
    }

    private val overlayFlow = combine(
        activeSheetFlow,
        activeHeadsUpFlow,
        toastFlow,
        permissionStateFlow
    ) { sheet, headsUp, toast, perms ->
        Quad(sheet, headsUp, toast, perms)
    }

    val uiState: StateFlow<HabitScorecardUiState> = combine(
        habitRepository.allHabits,
        filterFlow,
        preferencesRepository.preferencesFlow,
        quickFormFlow,
        overlayFlow
    ) { habits, filter, prefs, quickForm, overlays ->
        val sortedHabits = habits.sortedWith(compareBy({ it.time }, { it.createdAt }))
        val positiveCount = sortedHabits.count { it.type == HabitType.POSITIVE }
        val neutralCount = sortedHabits.count { it.type == HabitType.NEUTRAL }
        val negativeCount = sortedHabits.count { it.type == HabitType.NEGATIVE }
        val completedHabits = sortedHabits.filter { it.isCompleted }
        val dailyScore = completedHabits.sumOf { it.type.scoreDelta }

        val filtered = when (filter) {
            HabitFilter.ALL -> sortedHabits
            HabitFilter.POSITIVE -> sortedHabits.filter { it.type == HabitType.POSITIVE }
            HabitFilter.NEUTRAL -> sortedHabits.filter { it.type == HabitType.NEUTRAL }
            HabitFilter.NEGATIVE -> sortedHabits.filter { it.type == HabitType.NEGATIVE }
            HabitFilter.COMPLETED -> completedHabits
        }

        HabitScorecardUiState(
            allHabits = sortedHabits,
            filteredHabits = filtered,
            currentFilter = filter,
            totalCount = sortedHabits.size,
            positiveCount = positiveCount,
            neutralCount = neutralCount,
            negativeCount = negativeCount,
            completedCount = completedHabits.size,
            dailyScore = dailyScore,
            quickAddTitle = quickForm.first,
            quickAddTime = quickForm.second,
            quickAddType = quickForm.third,
            quickAddReminderEnabled = quickForm.fourth,
            isDarkModeOverride = prefs.isDarkModeOverride,
            isReminderSoundEnabled = prefs.isReminderSoundEnabled,
            hasNotificationPermission = overlays.fourth.first,
            canScheduleExactAlarms = overlays.fourth.second,
            activeSheet = overlays.first,
            activeHeadsUpHabit = overlays.second,
            toastBanner = overlays.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitScorecardUiState()
    )

    init {
        HabitNotificationHelper.ensureChannelsExist(appContext)
        viewModelScope.launch {
            val seeded = habitRepository.ensureDefaultHabitsSeeded()
            HabitReminderScheduler.rescheduleAll(appContext, seeded)
        }
        viewModelScope.launch {
            habitRepository.allHabits.collect { habits ->
                val active = activeHeadsUpFlow.value ?: return@collect
                if (active.id == 9999L) return@collect
                val latest = habits.find { it.id == active.id }
                if (latest == null || latest.isCompleted) {
                    activeHeadsUpFlow.value = null
                }
            }
        }
        startForegroundHeadsUpWatcher()
    }

    fun refreshPermissions() {
        permissionStateFlow.value = Pair(
            HabitNotificationHelper.hasNotificationPermission(appContext),
            HabitReminderScheduler.canScheduleExactAlarms(appContext)
        )
    }

    fun setFilter(filter: HabitFilter) {
        filterFlow.value = filter
    }

    fun updateQuickAddTitle(title: String) {
        quickTitleFlow.value = title
    }

    fun updateQuickAddTime(time: String) {
        quickTimeFlow.value = time
    }

    fun selectQuickAddType(type: HabitType) {
        quickTypeFlow.value = type
    }

    fun toggleQuickAddReminder() {
        val next = !quickReminderFlow.value
        quickReminderFlow.value = next
        showToast(
            if (next) R.string.toast_reminder_new_on else R.string.toast_reminder_new_off
        )
    }

    fun addQuickHabit() {
        val title = quickTitleFlow.value.trim()
        if (title.isEmpty()) return
        val time = quickTimeFlow.value.ifBlank { "08:00" }
        val type = quickTypeFlow.value
        val reminder = quickReminderFlow.value

        viewModelScope.launch {
            val inserted = habitRepository.addHabit(
                title = title,
                time = time,
                type = type,
                isReminderEnabled = reminder
            )
            HabitReminderScheduler.scheduleHabitReminder(appContext, inserted)
            quickTitleFlow.value = ""
            if (filterFlow.value != HabitFilter.ALL && filterFlow.value != type.toFilter()) {
                filterFlow.value = HabitFilter.ALL
            }
            if (reminder) {
                showToastText(appContext.getString(R.string.toast_saved_with_reminder, time))
            } else {
                showToast(R.string.toast_saved_habit)
            }
        }
    }

    fun toggleHabitComplete(habit: HabitEntity) {
        val newCompleted = !habit.isCompleted
        viewModelScope.launch {
            val updated = habit.copy(isCompleted = newCompleted)
            habitRepository.updateHabit(updated)
            if (newCompleted) {
                HabitNotificationHelper.cancelNotification(appContext, habit.id)
                if (updated.isReminderEnabled) {
                    HabitReminderScheduler.scheduleHabitReminder(
                        context = appContext,
                        habit = updated,
                        forceTomorrow = true
                    )
                }
            } else if (updated.isReminderEnabled) {
                HabitReminderScheduler.scheduleHabitReminder(appContext, updated)
            }
        }
    }

    fun cycleHabitScore(habit: HabitEntity) {
        val nextType = habit.type.next()
        viewModelScope.launch {
            habitRepository.updateHabit(habit.copy(type = nextType))
            val label = appContext.getString(nextType.labelRes)
            showToastText(appContext.getString(R.string.toast_score_changed, label))
        }
    }

    fun toggleHabitReminder(habit: HabitEntity) {
        val nextReminder = !habit.isReminderEnabled
        viewModelScope.launch {
            val updated = habit.copy(isReminderEnabled = nextReminder)
            habitRepository.updateHabit(updated)
            if (nextReminder) {
                HabitReminderScheduler.scheduleHabitReminder(appContext, updated)
                showToastText(appContext.getString(R.string.toast_reminder_item_on, updated.time))
            } else {
                HabitReminderScheduler.cancelHabitReminder(appContext, updated.id)
                HabitNotificationHelper.cancelNotification(appContext, updated.id)
                showToast(R.string.toast_reminder_item_off)
            }
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            HabitReminderScheduler.cancelHabitReminder(appContext, habit.id)
            HabitNotificationHelper.cancelNotification(appContext, habit.id)
            habitRepository.deleteHabit(habit.id)
            if (activeHeadsUpFlow.value?.id == habit.id) {
                activeHeadsUpFlow.value = null
            }
            showToast(R.string.toast_habit_deleted)
        }
    }

    fun saveHabitEdit(habit: HabitEntity, newTitle: String, newTime: String, reminderEnabled: Boolean) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val updated = habit.copy(
                title = trimmed,
                time = newTime,
                isReminderEnabled = reminderEnabled
            )
            habitRepository.updateHabit(updated)
            HabitReminderScheduler.scheduleHabitReminder(appContext, updated)
            activeSheetFlow.value = ActiveSheet.None
            showToast(R.string.toast_schedule_updated)
        }
    }

    fun confirmResetToday() {
        viewModelScope.launch {
            habitRepository.resetAllCompleted()
            triggeredForegroundKeys.clear()
            val refreshed = habitRepository.getAllHabitsOnce()
            HabitReminderScheduler.rescheduleAll(appContext, refreshed)
            activeSheetFlow.value = ActiveSheet.None
            showToast(R.string.toast_reset_done)
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        val next = !currentlyDark
        viewModelScope.launch {
            preferencesRepository.setDarkMode(next)
            showToast(if (next) R.string.toast_dark_mode else R.string.toast_light_mode)
        }
    }

    fun toggleReminderSound() {
        val next = !uiState.value.isReminderSoundEnabled
        viewModelScope.launch {
            preferencesRepository.setReminderSoundEnabled(next)
            if (next) {
                HabitNotificationHelper.playChimeSound(appContext)
                showToast(R.string.toast_sound_on)
            } else {
                showToast(R.string.toast_sound_off)
            }
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        refreshPermissions()
        if (granted) {
            HabitNotificationHelper.playChimeSound(appContext)
            showToast(R.string.toast_notif_granted)
        } else {
            showToast(R.string.toast_notif_denied)
        }
    }

    fun triggerTestReminder() {
        activeSheetFlow.value = ActiveSheet.None
        val currentHabits = uiState.value.allHabits
        val target = currentHabits.firstOrNull { !it.isCompleted }
            ?: currentHabits.firstOrNull()
            ?: HabitEntity(
                id = 9999L,
                time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                title = "Minum segelas air putih",
                type = HabitType.POSITIVE,
                isCompleted = false,
                isReminderEnabled = true
            )

        showHeadsUpBanner(target)
        if (HabitNotificationHelper.hasNotificationPermission(appContext)) {
            HabitNotificationHelper.showHabitNotification(
                context = appContext,
                habit = target,
                soundEnabled = uiState.value.isReminderSoundEnabled
            )
        } else {
            showToast(R.string.toast_test_banner_needs_perm)
        }
    }

    fun completeActiveHeadsUp() {
        val habit = activeHeadsUpFlow.value ?: return
        activeHeadsUpFlow.value = null
        viewModelScope.launch {
            if (habit.id != 9999L && !habit.isCompleted) {
                habitRepository.setHabitCompleted(habit.id, true)
                HabitNotificationHelper.cancelNotification(appContext, habit.id)
                if (habit.isReminderEnabled) {
                    HabitReminderScheduler.scheduleHabitReminder(
                        context = appContext,
                        habit = habit.copy(isCompleted = true),
                        forceTomorrow = true
                    )
                }
            }
            showToast(R.string.toast_habit_completed)
        }
    }

    fun snoozeActiveHeadsUp() {
        val habit = activeHeadsUpFlow.value ?: return
        activeHeadsUpFlow.value = null
        viewModelScope.launch {
            val snoozedMillis = if (habit.id != 9999L) {
                HabitReminderScheduler.scheduleSnoozeFiveMinutes(appContext, habit.id)
            } else {
                System.currentTimeMillis() + 5 * 60_000L
            }
            val newTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(snoozedMillis))
            if (habit.id != 9999L) {
                habitRepository.updateReminderSchedule(
                    id = habit.id,
                    time = newTime,
                    reminderEnabled = true
                )
                HabitNotificationHelper.cancelNotification(appContext, habit.id)
            }
            showToastText(appContext.getString(R.string.toast_snoozed_to, newTime))
        }
    }

    fun dismissHeadsUp() {
        activeHeadsUpFlow.value = null
        headsUpJob?.cancel()
    }

    fun openSheet(sheet: ActiveSheet) {
        if (sheet == ActiveSheet.NotificationCenter) {
            refreshPermissions()
        }
        activeSheetFlow.value = sheet
    }

    fun closeSheet() {
        activeSheetFlow.value = ActiveSheet.None
    }

    private fun showHeadsUpBanner(habit: HabitEntity) {
        activeHeadsUpFlow.value = habit
        if (uiState.value.isReminderSoundEnabled) {
            HabitNotificationHelper.playChimeSound(appContext)
        }
        headsUpJob?.cancel()
        headsUpJob = viewModelScope.launch {
            delay(15_000L)
            activeHeadsUpFlow.value = null
        }
    }

    private fun startForegroundHeadsUpWatcher() {
        viewModelScope.launch {
            val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            while (true) {
                delay(5_000L)
                val now = Date()
                val currentHHMM = timeFmt.format(now)
                val dateKey = dateFmt.format(now)
                val dueHabit = uiState.value.allHabits.firstOrNull { habit ->
                    val triggerKey = "${dateKey}_${habit.id}_$currentHHMM"
                    habit.isReminderEnabled &&
                        !habit.isCompleted &&
                        habit.time == currentHHMM &&
                        !triggeredForegroundKeys.contains(triggerKey)
                }
                if (dueHabit != null) {
                    triggeredForegroundKeys.add("${dateKey}_${dueHabit.id}_$currentHHMM")
                    showHeadsUpBanner(dueHabit)
                }
            }
        }
    }

    private fun showToast(@StringRes resId: Int) {
        showToastText(appContext.getString(resId))
    }

    private fun showToastText(message: String) {
        toastJob?.cancel()
        toastFlow.value = ToastBanner(id = System.currentTimeMillis(), message = message)
        toastJob = viewModelScope.launch {
            delay(2300L)
            toastFlow.value = null
        }
    }

    private fun HabitType.toFilter(): HabitFilter = when (this) {
        HabitType.POSITIVE -> HabitFilter.POSITIVE
        HabitType.NEUTRAL -> HabitFilter.NEUTRAL
        HabitType.NEGATIVE -> HabitFilter.NEGATIVE
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                val db = AppDatabase.getInstance(app)
                val prefs = UserPreferencesRepository(app)
                val repo = HabitRepository(db.habitDao(), prefs)
                HabitScorecardViewModel(app, repo, prefs)
            }
        }
    }
}
