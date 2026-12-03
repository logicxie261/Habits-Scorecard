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
import com.example.data.model.RepeatFrequency
import com.example.data.model.SortMode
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
    val pastOrActiveHabits: List<HabitEntity> = emptyList(),
    val todayHabits: List<HabitEntity> = emptyList(),
    val completedGroupHabits: List<HabitEntity> = emptyList(),
    val currentFilter: HabitFilter = HabitFilter.ALL,
    val sortMode: SortMode = SortMode.TIME,
    val sortAscending: Boolean = true,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val totalCount: Int = 0,
    val activeReminderCount: Int = 0,
    val positiveCount: Int = 0,
    val neutralCount: Int = 0,
    val negativeCount: Int = 0,
    val completedCount: Int = 0,
    val dailyScore: Int = 0,
    val quickAddTitle: String = "",
    val quickAddTime: String = "",
    val quickAddHasCustomTime: Boolean = false,
    val quickAddType: HabitType = HabitType.POSITIVE,
    val quickAddReminderEnabled: Boolean = true,
    val quickAddDurationMinutes: Int = 0,
    val quickAddRepeat: RepeatFrequency = RepeatFrequency.DAILY,
    val nowMillis: Long = System.currentTimeMillis(),
    val isDarkModeOverride: Boolean? = null,
    val isReminderSoundEnabled: Boolean = true,
    val notificationSoundUri: String? = null,
    val notificationSoundTitle: String = "Default Sistem",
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
    private val sortModeFlow = MutableStateFlow(SortMode.TIME)
    private val sortAscFlow = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val isSearchActiveFlow = MutableStateFlow(false)

    private val quickTitleFlow = MutableStateFlow("")
    private val quickTimeFlow = MutableStateFlow(currentHHmm())
    private val quickHasCustomTimeFlow = MutableStateFlow(false)
    private val quickTypeFlow = MutableStateFlow(HabitType.POSITIVE)
    private val quickReminderFlow = MutableStateFlow(true)
    private val quickDurationFlow = MutableStateFlow(0)
    private val quickRepeatFlow = MutableStateFlow(RepeatFrequency.DAILY)
    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())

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

    private data class ListControlsState(
        val filter: HabitFilter,
        val sortMode: SortMode,
        val sortAsc: Boolean,
        val searchQuery: String,
        val isSearchActive: Boolean
    )

    private data class QuickFormState(
        val title: String,
        val time: String,
        val hasCustomTime: Boolean,
        val type: HabitType,
        val reminder: Boolean,
        val durationMinutes: Int,
        val repeat: RepeatFrequency
    )

    private data class OverlayState(
        val sheet: ActiveSheet,
        val headsUp: HabitEntity?,
        val toast: ToastBanner?,
        val perms: Pair<Boolean, Boolean>,
        val nowMillis: Long
    )

    private val listControlsFlow = combine(
        filterFlow,
        sortModeFlow,
        sortAscFlow,
        searchQueryFlow,
        isSearchActiveFlow
    ) { filter, sortMode, sortAsc, query, searchActive ->
        ListControlsState(filter, sortMode, sortAsc, query, searchActive)
    }

    private val quickFormFlow = combine(
        combine(quickTitleFlow, quickTimeFlow, quickHasCustomTimeFlow) { title, time, custom ->
            Triple(title, time, custom)
        },
        combine(quickTypeFlow, quickReminderFlow, quickDurationFlow, quickRepeatFlow) { type, reminder, duration, repeat ->
            Quad(type, reminder, duration, repeat)
        }
    ) { first, second ->
        QuickFormState(
            title = first.first,
            time = first.second,
            hasCustomTime = first.third,
            type = second.first,
            reminder = second.second,
            durationMinutes = second.third,
            repeat = second.fourth
        )
    }

    private val overlayFlow = combine(
        activeSheetFlow,
        activeHeadsUpFlow,
        toastFlow,
        permissionStateFlow,
        nowMillisFlow
    ) { sheet, headsUp, toast, perms, nowMillis ->
        OverlayState(sheet, headsUp, toast, perms, nowMillis)
    }

    val uiState: StateFlow<HabitScorecardUiState> = combine(
        habitRepository.allHabits,
        listControlsFlow,
        preferencesRepository.preferencesFlow,
        quickFormFlow,
        overlayFlow
    ) { habits, controls, prefs, quickForm, overlays ->
        val comparator: Comparator<HabitEntity> = when (controls.sortMode) {
            SortMode.TIME -> compareBy<HabitEntity> { it.time }.thenBy { it.createdAt }
            SortMode.SCORE -> compareByDescending<HabitEntity> { it.type.scoreDelta }.thenBy { it.time }
            SortMode.TITLE -> compareBy<HabitEntity> { it.title.lowercase(Locale.getDefault()) }.thenBy { it.time }
        }
        val sortedHabits = habits.sortedWith(if (controls.sortAsc) comparator else comparator.reversed())

        val positiveCount = sortedHabits.count { it.type == HabitType.POSITIVE }
        val neutralCount = sortedHabits.count { it.type == HabitType.NEUTRAL }
        val negativeCount = sortedHabits.count { it.type == HabitType.NEGATIVE }
        val completedList = sortedHabits.filter { it.isCompleted }
        val activeReminderCount = sortedHabits.count { it.isReminderEnabled && !it.isCompleted }
        val dailyScore = completedList.sumOf { it.type.scoreDelta }

        val byCategory = when (controls.filter) {
            HabitFilter.ALL -> sortedHabits
            HabitFilter.POSITIVE -> sortedHabits.filter { it.type == HabitType.POSITIVE }
            HabitFilter.NEUTRAL -> sortedHabits.filter { it.type == HabitType.NEUTRAL }
            HabitFilter.NEGATIVE -> sortedHabits.filter { it.type == HabitType.NEGATIVE }
            HabitFilter.COMPLETED -> completedList
        }

        val q = controls.searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            byCategory
        } else {
            byCategory.filter { it.title.contains(q, ignoreCase = true) }
        }

        val currentTimeStr = currentHHmm(overlays.nowMillis)
        val uncompleted = filtered.filter { !it.isCompleted }
        val completedGroup = filtered.filter { it.isCompleted }
        val pastOrActive = uncompleted.filter { habit ->
            (habit.isDurationTimer && habit.timerEndAtMillis != null) || habit.time < currentTimeStr
        }
        val todayUpcoming = uncompleted.filter { habit ->
            !((habit.isDurationTimer && habit.timerEndAtMillis != null) || habit.time < currentTimeStr)
        }

        HabitScorecardUiState(
            allHabits = sortedHabits,
            filteredHabits = filtered,
            pastOrActiveHabits = pastOrActive,
            todayHabits = todayUpcoming,
            completedGroupHabits = completedGroup,
            currentFilter = controls.filter,
            sortMode = controls.sortMode,
            sortAscending = controls.sortAsc,
            searchQuery = controls.searchQuery,
            isSearchActive = controls.isSearchActive,
            totalCount = sortedHabits.size,
            activeReminderCount = activeReminderCount,
            positiveCount = positiveCount,
            neutralCount = neutralCount,
            negativeCount = negativeCount,
            completedCount = completedList.size,
            dailyScore = dailyScore,
            quickAddTitle = quickForm.title,
            quickAddTime = quickForm.time,
            quickAddHasCustomTime = quickForm.hasCustomTime,
            quickAddType = quickForm.type,
            quickAddReminderEnabled = quickForm.reminder,
            quickAddDurationMinutes = quickForm.durationMinutes,
            quickAddRepeat = quickForm.repeat,
            nowMillis = overlays.nowMillis,
            isDarkModeOverride = prefs.isDarkModeOverride,
            isReminderSoundEnabled = prefs.isReminderSoundEnabled,
            notificationSoundUri = prefs.notificationSoundUri,
            notificationSoundTitle = prefs.notificationSoundTitle,
            hasNotificationPermission = overlays.perms.first,
            canScheduleExactAlarms = overlays.perms.second,
            activeSheet = overlays.sheet,
            activeHeadsUpHabit = overlays.headsUp,
            toastBanner = overlays.toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitScorecardUiState(quickAddTime = currentHHmm())
    )

    init {
        viewModelScope.launch {
            val (soundEnabled, soundUri) = preferencesRepository.getSoundSettings()
            HabitNotificationHelper.ensureChannelExists(appContext, soundEnabled, soundUri)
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
        startLiveClockAndTimerWatcher()
    }

    fun refreshPermissions() {
        permissionStateFlow.value = Pair(
            HabitNotificationHelper.hasNotificationPermission(appContext),
            HabitReminderScheduler.canScheduleExactAlarms(appContext)
        )
        if (!quickHasCustomTimeFlow.value) {
            quickTimeFlow.value = currentHHmm()
        }
        nowMillisFlow.value = System.currentTimeMillis()
    }

    fun setFilter(filter: HabitFilter) {
        filterFlow.value = filter
    }

    fun cycleSortMode() {
        sortModeFlow.value = when (sortModeFlow.value) {
            SortMode.TIME -> SortMode.SCORE
            SortMode.SCORE -> SortMode.TITLE
            SortMode.TITLE -> SortMode.TIME
        }
    }

    fun toggleSortDirection() {
        sortAscFlow.value = !sortAscFlow.value
    }

    fun toggleSearchActive(active: Boolean) {
        isSearchActiveFlow.value = active
        if (!active) searchQueryFlow.value = ""
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun updateQuickAddTitle(title: String) {
        quickTitleFlow.value = title
    }

    fun updateQuickAddTime(time: String) {
        quickTimeFlow.value = time
        quickHasCustomTimeFlow.value = true
    }

    fun selectQuickAddType(type: HabitType) {
        quickTypeFlow.value = type
    }

    fun selectQuickAddDuration(minutes: Int) {
        val safeMinutes = minutes.coerceAtLeast(0)
        quickDurationFlow.value = safeMinutes
        if (safeMinutes > 0) {
            quickReminderFlow.value = true
            quickRepeatFlow.value = RepeatFrequency.ONCE
        }
    }

    fun selectQuickAddRepeat(repeat: RepeatFrequency) {
        quickRepeatFlow.value = repeat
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

        val now = System.currentTimeMillis()
        val time = if (quickHasCustomTimeFlow.value) {
            quickTimeFlow.value.ifBlank { currentHHmm(now) }
        } else {
            currentHHmm(now)
        }
        val type = quickTypeFlow.value
        val duration = quickDurationFlow.value
        val repeat = quickRepeatFlow.value
        val reminder = if (duration > 0) true else quickReminderFlow.value
        val timerEndAt = if (duration > 0) {
            HabitReminderScheduler.computeTimerEndMillis(duration, now)
        } else {
            null
        }

        viewModelScope.launch {
            val inserted = habitRepository.addHabit(
                title = title,
                time = time,
                type = type,
                isReminderEnabled = reminder,
                durationMinutes = duration,
                timerEndAtMillis = timerEndAt,
                repeatFrequency = repeat
            )
            HabitReminderScheduler.scheduleHabitReminder(appContext, inserted)

            quickTitleFlow.value = ""
            quickHasCustomTimeFlow.value = false
            quickTimeFlow.value = currentHHmm()
            quickDurationFlow.value = 0
            quickRepeatFlow.value = RepeatFrequency.DAILY

            if (filterFlow.value != HabitFilter.ALL && filterFlow.value != type.toFilter()) {
                filterFlow.value = HabitFilter.ALL
            }

            when {
                duration > 0 -> showToastText(appContext.getString(R.string.toast_saved_with_timer, time, duration))
                reminder -> showToastText(appContext.getString(R.string.toast_saved_with_reminder, time))
                else -> showToast(R.string.toast_saved_habit)
            }
        }
    }

    fun toggleHabitComplete(habit: HabitEntity) {
        val newCompleted = !habit.isCompleted
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = if (newCompleted) {
                habit.copy(isCompleted = true, timerEndAtMillis = null)
            } else if (habit.isDurationTimer && habit.isReminderEnabled) {
                habit.copy(
                    isCompleted = false,
                    time = currentHHmm(now),
                    timerEndAtMillis = HabitReminderScheduler.computeTimerEndMillis(habit.durationMinutes, now)
                )
            } else {
                habit.copy(isCompleted = false)
            }
            habitRepository.updateHabit(updated)

            if (newCompleted) {
                HabitNotificationHelper.cancelNotification(appContext, habit.id)
                HabitReminderScheduler.cancelHabitReminder(appContext, habit.id)
                if (!updated.isDurationTimer && updated.isReminderEnabled) {
                    HabitReminderScheduler.scheduleHabitReminder(
                        context = appContext,
                        habit = updated,
                        forceNextCycle = true
                    )
                }
            } else if (updated.isReminderEnabled) {
                HabitReminderScheduler.scheduleHabitReminder(appContext, updated)
            }
        }
    }

    fun restartDurationTimer(habit: HabitEntity) {
        if (habit.durationMinutes <= 0) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = habit.copy(
                time = currentHHmm(now),
                isCompleted = false,
                isReminderEnabled = true,
                timerEndAtMillis = HabitReminderScheduler.computeTimerEndMillis(habit.durationMinutes, now)
            )
            habitRepository.updateHabit(updated)
            HabitNotificationHelper.cancelNotification(appContext, habit.id)
            HabitReminderScheduler.scheduleHabitReminder(appContext, updated)
            showToastText(appContext.getString(R.string.toast_timer_restarted, habit.durationMinutes))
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
            val now = System.currentTimeMillis()
            val nextEndAt = if (nextReminder && habit.isDurationTimer && !habit.isCompleted) {
                habit.timerEndAtMillis?.takeIf { it > now }
                    ?: HabitReminderScheduler.computeTimerEndMillis(habit.durationMinutes, now)
            } else if (!nextReminder && habit.isDurationTimer) {
                null
            } else {
                habit.timerEndAtMillis
            }
            val updated = habit.copy(isReminderEnabled = nextReminder, timerEndAtMillis = nextEndAt)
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
            if (activeSheetFlow.value is ActiveSheet.EditHabit) {
                activeSheetFlow.value = ActiveSheet.None
            }
            showToast(R.string.toast_habit_deleted)
        }
    }

    fun saveHabitEdit(
        habit: HabitEntity,
        newTitle: String,
        newType: HabitType,
        newTime: String,
        reminderEnabled: Boolean,
        durationMinutes: Int,
        repeatFrequency: RepeatFrequency
    ) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val safeDuration = durationMinutes.coerceAtLeast(0)
            val now = System.currentTimeMillis()
            val newEndAt = if (safeDuration > 0 && reminderEnabled && !habit.isCompleted) {
                if (safeDuration == habit.durationMinutes && habit.timerEndAtMillis != null && habit.timerEndAtMillis > now) {
                    habit.timerEndAtMillis
                } else {
                    HabitReminderScheduler.computeTimerEndMillis(safeDuration, now)
                }
            } else {
                null
            }

            val updated = habit.copy(
                title = trimmed,
                type = newType,
                time = newTime,
                isReminderEnabled = reminderEnabled,
                durationMinutes = safeDuration,
                timerEndAtMillis = newEndAt,
                repeatFrequency = repeatFrequency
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
        val soundUri = uiState.value.notificationSoundUri
        viewModelScope.launch {
            preferencesRepository.setReminderSoundEnabled(next)
            HabitNotificationHelper.ensureChannelExists(appContext, next, soundUri)
            if (next) {
                HabitNotificationHelper.playChimeSound(appContext, soundUri)
                showToast(R.string.toast_sound_on)
            } else {
                showToast(R.string.toast_sound_off)
            }
        }
    }

    fun selectNotificationSound(uriString: String?, title: String) {
        viewModelScope.launch {
            val isSilent = uriString == "silent"
            preferencesRepository.setNotificationSound(uriString, title)
            if (isSilent) {
                preferencesRepository.setReminderSoundEnabled(false)
            } else {
                preferencesRepository.setReminderSoundEnabled(true)
                HabitNotificationHelper.ensureChannelExists(appContext, true, uriString)
                HabitNotificationHelper.playChimeSound(appContext, uriString)
            }
            showToastText(appContext.getString(R.string.toast_sound_changed, title))
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        refreshPermissions()
        if (granted) {
            HabitNotificationHelper.playChimeSound(appContext, uiState.value.notificationSoundUri)
            showToast(R.string.toast_notif_granted)
        } else {
            showToast(R.string.toast_notif_denied)
        }
    }

    fun triggerTestReminder() {
        activeSheetFlow.value = ActiveSheet.None
        val currentHabits = uiState.value.allHabits
        val target = currentHabits.firstOrNull { !it.isCompleted && it.isDurationTimer }
            ?: currentHabits.firstOrNull { !it.isCompleted }
            ?: currentHabits.firstOrNull()
            ?: HabitEntity(
                id = 9999L,
                time = currentHHmm(),
                title = "Main HP",
                type = HabitType.NEGATIVE,
                isCompleted = false,
                isReminderEnabled = true,
                durationMinutes = 30
            )

        showHeadsUpBanner(target)
        if (HabitNotificationHelper.hasNotificationPermission(appContext)) {
            HabitNotificationHelper.showHabitNotification(
                context = appContext,
                habit = target,
                soundEnabled = uiState.value.isReminderSoundEnabled,
                soundUriString = uiState.value.notificationSoundUri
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
                HabitReminderScheduler.cancelHabitReminder(appContext, habit.id)
                if (!habit.isDurationTimer && habit.isReminderEnabled) {
                    HabitReminderScheduler.scheduleHabitReminder(
                        context = appContext,
                        habit = habit.copy(isCompleted = true),
                        forceNextCycle = true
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
            val newTime = currentHHmm(snoozedMillis)
            if (habit.id != 9999L) {
                if (habit.isDurationTimer) {
                    habitRepository.updateDurationTimer(
                        id = habit.id,
                        timerEndAtMillis = snoozedMillis,
                        reminderEnabled = true
                    )
                } else {
                    habitRepository.updateReminderSchedule(
                        id = habit.id,
                        time = newTime,
                        reminderEnabled = true
                    )
                }
                HabitNotificationHelper.cancelNotification(appContext, habit.id)
            }
            val toastMsg = if (habit.isDurationTimer) {
                appContext.getString(R.string.toast_extended_5m, newTime)
            } else {
                appContext.getString(R.string.toast_snoozed_to, newTime)
            }
            showToastText(toastMsg)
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
            HabitNotificationHelper.playChimeSound(appContext, uiState.value.notificationSoundUri)
        }
        headsUpJob?.cancel()
        headsUpJob = viewModelScope.launch {
            delay(20_000L)
            activeHeadsUpFlow.value = null
        }
    }

    private fun startLiveClockAndTimerWatcher() {
        viewModelScope.launch {
            val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            while (true) {
                val now = System.currentTimeMillis()
                nowMillisFlow.value = now
                val currentTimeStr = currentHHmm(now)
                if (!quickHasCustomTimeFlow.value && quickTimeFlow.value != currentTimeStr) {
                    quickTimeFlow.value = currentTimeStr
                }

                val dateKey = dateFmt.format(Date(now))
                val habits = uiState.value.allHabits

                val dueTimer = habits.firstOrNull { habit ->
                    val endAt = habit.timerEndAtMillis ?: return@firstOrNull false
                    val key = "timer_${habit.id}_$endAt"
                    habit.isDurationTimer &&
                        habit.isReminderEnabled &&
                        !habit.isCompleted &&
                        now >= endAt &&
                        !triggeredForegroundKeys.contains(key)
                }

                if (dueTimer != null) {
                    triggeredForegroundKeys.add("timer_${dueTimer.id}_${dueTimer.timerEndAtMillis}")
                    showHeadsUpBanner(dueTimer)
                } else {
                    val dueDaily = habits.firstOrNull { habit ->
                        val key = "${dateKey}_${habit.id}_$currentTimeStr"
                        !habit.isDurationTimer &&
                            habit.isReminderEnabled &&
                            !habit.isCompleted &&
                            habit.time == currentTimeStr &&
                            !triggeredForegroundKeys.contains(key)
                    }
                    if (dueDaily != null) {
                        triggeredForegroundKeys.add("${dateKey}_${dueDaily.id}_$currentTimeStr")
                        showHeadsUpBanner(dueDaily)
                    }
                }

                val hasRunningTimer = habits.any {
                    it.isDurationTimer && !it.isCompleted && it.timerEndAtMillis != null
                }
                delay(if (hasRunningTimer) 1_000L else 4_000L)
            }
        }
    }

    private fun currentHHmm(millis: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
    }

    private fun showToast(@StringRes resId: Int) {
        showToastText(appContext.getString(resId))
    }

    private fun showToastText(message: String) {
        toastJob?.cancel()
        toastFlow.value = ToastBanner(id = System.currentTimeMillis(), message = message)
        toastJob = viewModelScope.launch {
            delay(2400L)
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
