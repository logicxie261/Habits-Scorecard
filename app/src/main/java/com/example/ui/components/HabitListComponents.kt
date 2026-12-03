package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HabitEntity
import com.example.data.model.HabitType
import com.example.data.model.RepeatFrequency
import com.example.ui.theme.CompletedAmber
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.NegativeRose
import com.example.ui.theme.NeutralSlate
import com.example.ui.theme.OneUiBlue
import com.example.ui.theme.OneUiReminderIndigo
import com.example.ui.theme.OneUiReminderTimeOrange
import com.example.ui.theme.OneUiReminderTimeOrangeDark
import com.example.ui.theme.PositiveEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PRESET_DURATIONS = listOf(0, 15, 30, 45, 60)

@Composable
fun HabitListSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = oneUi.textPrimary
        )
    }
}

@Composable
fun HabitEmptyStateCard(
    isSearchResult: Boolean,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    Surface(
        color = oneUi.surfaceCard,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = if (oneUi.isDark) 0.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(oneUi.surfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSearchResult) Icons.Rounded.SearchOff else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = oneUi.textMuted,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(
                    if (isSearchResult) R.string.search_empty_title else R.string.empty_state_title
                ),
                style = MaterialTheme.typography.titleMedium,
                color = oneUi.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isSearchResult) R.string.search_empty_subtitle else R.string.empty_state_subtitle
                ),
                style = MaterialTheme.typography.bodySmall,
                color = oneUi.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HabitListCard(
    habits: List<HabitEntity>,
    nowMillis: Long,
    onToggleComplete: (HabitEntity) -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onToggleReminder: (HabitEntity) -> Unit,
    onCycleScore: (HabitEntity) -> Unit,
    onRestartTimer: (HabitEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Surface(
        color = oneUi.surfaceCard,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = if (oneUi.isDark) 0.dp else 0.8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            habits.forEachIndexed { index, habit ->
                HabitRowItem(
                    habit = habit,
                    nowMillis = nowMillis,
                    onToggleComplete = { onToggleComplete(habit) },
                    onEditHabit = { onEditHabit(habit) },
                    onToggleReminder = { onToggleReminder(habit) },
                    onCycleScore = { onCycleScore(habit) },
                    onRestartTimer = { onRestartTimer(habit) }
                )
                if (index < habits.lastIndex) {
                    HorizontalDivider(
                        color = oneUi.divider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(start = 56.dp, end = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitRowItem(
    habit: HabitEntity,
    nowMillis: Long,
    onToggleComplete: () -> Unit,
    onEditHabit: () -> Unit,
    onToggleReminder: () -> Unit,
    onCycleScore: () -> Unit,
    onRestartTimer: () -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val checkScale by animateFloatAsState(
        targetValue = if (habit.isCompleted) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )
    val checkBgColor by animateColorAsState(
        targetValue = if (habit.isCompleted) OneUiReminderIndigo else Color.Transparent,
        label = "checkBgColor"
    )

    val (badgeBg, badgeTextColor) = when (habit.type) {
        HabitType.POSITIVE -> PositiveEmerald.copy(alpha = 0.14f) to oneUi.positiveText
        HabitType.NEGATIVE -> NegativeRose.copy(alpha = 0.14f) to oneUi.negativeText
        HabitType.NEUTRAL -> NeutralSlate.copy(alpha = 0.14f) to oneUi.neutralText
    }

    val endAt = habit.timerEndAtMillis
    val isActiveTimer = habit.isDurationTimer && !habit.isCompleted && endAt != null
    val remainingMs = if (endAt != null && isActiveTimer) (endAt - nowMillis).coerceAtLeast(0L) else 0L
    val isTimerElapsed = isActiveTimer && remainingMs == 0L

    val warmTimeColor = if (oneUi.isDark) OneUiReminderTimeOrangeDark else OneUiReminderTimeOrange
    val timeStatusText = when {
        isActiveTimer && isTimerElapsed -> stringResource(R.string.timer_elapsed_label)
        isActiveTimer -> "${stringResource(R.string.time_started_format, habit.time)} • ${
            stringResource(R.string.timer_remaining_format, formatCountdown(remainingMs))
        }"
        habit.isDurationTimer -> "${stringResource(R.string.time_started_format, habit.time)} (${habit.durationMinutes}m)"
        else -> stringResource(R.string.time_today_format, habit.time)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditHabit)
            .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
            .testTag("habit_row_${habit.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Circular Ring Checkbox (48dp touch target)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleComplete)
                    .testTag("habit_checkbox_${habit.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .scale(checkScale)
                        .clip(CircleShape)
                        .background(checkBgColor)
                        .then(
                            if (!habit.isCompleted) {
                                Modifier.border(
                                    1.8.dp,
                                    OneUiReminderIndigo.copy(alpha = 0.75f),
                                    CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (habit.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.cd_mark_complete),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Title + Warm Amber Timestamp + Repeat & Score row
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp, start = 2.dp, end = 4.dp)
            ) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (habit.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (habit.isCompleted) oneUi.textMuted else oneUi.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = timeStatusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = when {
                        isTimerElapsed -> oneUi.negativeText
                        habit.isCompleted -> oneUi.textMuted
                        else -> warmTimeColor
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (habit.repeatFrequency != RepeatFrequency.ONCE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = oneUi.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(habit.repeatFrequency.labelRes),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = oneUi.textSecondary
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(habit.repeatFrequency.labelRes),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = oneUi.textMuted
                        )
                    }

                    if (habit.isDurationTimer && !isActiveTimer) {
                        Surface(
                            color = OneUiBlue.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onRestartTimer)
                                .testTag("habit_restart_timer_${habit.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    tint = OneUiBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.btn_restart_timer),
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    color = OneUiBlue
                                )
                            }
                        }
                    }
                }
            }

            // Right cluster: Score cycle badge + Reminder bell toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onCycleScore)
                        .testTag("habit_score_badge_${habit.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = habit.type.symbol,
                            color = badgeTextColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onToggleReminder,
                    modifier = Modifier.testTag("habit_bell_${habit.id}")
                ) {
                    Icon(
                        imageVector = if (habit.isReminderEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Outlined.NotificationsOff
                        },
                        contentDescription = stringResource(R.string.cd_toggle_reminder),
                        tint = if (habit.isReminderEnabled) OneUiBlue else oneUi.textMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        if (isActiveTimer && habit.durationMinutes > 0) {
            val totalMs = (habit.durationMinutes * 60_000L).coerceAtLeast(1L)
            val progress = (1f - (remainingMs.toFloat() / totalMs.toFloat())).coerceIn(0f, 1f)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (isTimerElapsed) NegativeRose else OneUiBlue,
                trackColor = oneUi.surfaceMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 50.dp, end = 12.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
fun QuickAddBottomBar(
    title: String,
    time: String,
    hasCustomTime: Boolean,
    selectedType: HabitType,
    reminderEnabled: Boolean,
    selectedDurationMinutes: Int,
    selectedRepeat: RepeatFrequency,
    nowMillis: Long,
    onTitleChange: (String) -> Unit,
    onTimeClick: () -> Unit,
    onToggleReminder: () -> Unit,
    onSelectType: (HabitType) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectRepeat: (RepeatFrequency) -> Unit,
    onOpenCustomDuration: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    val bgColor = MaterialTheme.colorScheme.background
    var showOptionsTray by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val targetStopTime = if (selectedDurationMinutes > 0 && !hasCustomTime) {
        SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date(nowMillis + selectedDurationMinutes * 60_000L))
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgColor.copy(alpha = 0f),
                        bgColor.copy(alpha = 0.94f),
                        bgColor
                    )
                )
            )
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Expandable quick options tray (Score, Duration, Repeat, Time, Alarm)
        AnimatedVisibility(
            visible = showOptionsTray || title.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = oneUi.surfaceCard,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = if (oneUi.isDark) 4.dp else 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: Score choices + Time chip + Bell toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScoreChoiceChip(
                            symbol = "+",
                            label = stringResource(R.string.filter_positive),
                            selected = selectedType == HabitType.POSITIVE,
                            activeColor = PositiveEmerald,
                            onClick = { onSelectType(HabitType.POSITIVE) },
                            modifier = Modifier.testTag("quick_add_type_positive")
                        )
                        ScoreChoiceChip(
                            symbol = "=",
                            label = stringResource(R.string.filter_neutral),
                            selected = selectedType == HabitType.NEUTRAL,
                            activeColor = NeutralSlate,
                            onClick = { onSelectType(HabitType.NEUTRAL) },
                            modifier = Modifier.testTag("quick_add_type_neutral")
                        )
                        ScoreChoiceChip(
                            symbol = "−",
                            label = stringResource(R.string.filter_negative),
                            selected = selectedType == HabitType.NEGATIVE,
                            activeColor = NegativeRose,
                            onClick = { onSelectType(HabitType.NEGATIVE) },
                            modifier = Modifier.testTag("quick_add_type_negative")
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Surface(
                            color = if (reminderEnabled) OneUiBlue.copy(alpha = 0.14f) else oneUi.surfaceMuted,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleReminder)
                                .testTag("quick_add_reminder_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (reminderEnabled) {
                                        Icons.Rounded.NotificationsActive
                                    } else {
                                        Icons.Outlined.NotificationsOff
                                    },
                                    contentDescription = stringResource(R.string.cd_toggle_reminder),
                                    tint = if (reminderEnabled) OneUiBlue else oneUi.textMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    // Row 2: Duration limit chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.quick_add_duration_label),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = oneUi.textMuted
                            )
                        }
                        items(PRESET_DURATIONS) { minutes ->
                            val isSelected = selectedDurationMinutes == minutes
                            val label = if (minutes == 0) {
                                stringResource(R.string.duration_none)
                            } else {
                                stringResource(R.string.duration_minutes_short, minutes)
                            }
                            DurationChip(
                                label = label,
                                selected = isSelected,
                                activeColor = if (minutes == 0) NeutralSlate else OneUiBlue,
                                onClick = { onSelectDuration(minutes) },
                                modifier = Modifier.testTag("quick_add_duration_$minutes")
                            )
                        }
                        item {
                            val isCustomActive = selectedDurationMinutes > 0 && selectedDurationMinutes !in PRESET_DURATIONS
                            DurationChip(
                                label = if (isCustomActive) {
                                    stringResource(R.string.duration_minutes_short, selectedDurationMinutes)
                                } else {
                                    stringResource(R.string.duration_custom)
                                },
                                selected = isCustomActive,
                                activeColor = CompletedAmber,
                                onClick = onOpenCustomDuration,
                                modifier = Modifier.testTag("quick_add_duration_custom")
                            )
                        }
                    }

                    // Row 3: Repeat frequency chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = oneUi.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        items(RepeatFrequency.entries) { freq ->
                            DurationChip(
                                label = stringResource(freq.labelRes),
                                selected = selectedRepeat == freq,
                                activeColor = OneUiReminderIndigo,
                                onClick = { onSelectRepeat(freq) },
                                modifier = Modifier.testTag("quick_add_repeat_${freq.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Bottom Samsung Reminder Row: [ Tambah pengingat…  HH:mm ]   (+)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = oneUi.surfaceCard,
                shape = RoundedCornerShape(28.dp),
                shadowElevation = if (oneUi.isDark) 3.dp else 6.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (title.isEmpty()) {
                            Text(
                                text = stringResource(R.string.quick_add_placeholder),
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                                color = oneUi.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.5.sp,
                                color = oneUi.textPrimary
                            ),
                            cursorBrush = SolidColor(OneUiBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                onSubmit()
                                showOptionsTray = false
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { if (it.isFocused) showOptionsTray = true }
                                .testTag("quick_add_title_input")
                        )
                    }

                    // Live auto clock chip (or custom picked time)
                    Surface(
                        color = if (hasCustomTime) OneUiBlue.copy(alpha = 0.14f) else oneUi.surfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onTimeClick)
                            .testTag("quick_add_time_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (hasCustomTime) OneUiBlue else oneUi.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (targetStopTime != null) "$time→$targetStopTime" else time,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                color = if (hasCustomTime) OneUiBlue else oneUi.textPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = { showOptionsTray = !showOptionsTray },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("quick_add_options_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_more_options),
                            tint = if (showOptionsTray) OneUiBlue else oneUi.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Circular '+' / '↑' FAB matching the uploaded Samsung Reminder screenshot
            val canSubmit = title.isNotBlank()
            Surface(
                color = if (canSubmit) OneUiBlue else oneUi.surfaceCard,
                shape = CircleShape,
                shadowElevation = if (oneUi.isDark) 4.dp else 7.dp,
                border = if (!canSubmit) {
                    BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                } else {
                    null
                },
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (canSubmit) {
                            onSubmit()
                            showOptionsTray = false
                        } else {
                            showOptionsTray = true
                            focusRequester.requestFocus()
                        }
                    }
                    .testTag("quick_add_submit_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (canSubmit) Icons.Rounded.ArrowUpward else Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_save_habit),
                        tint = if (canSubmit) Color.White else oneUi.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreChoiceChip(
    symbol: String,
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    Surface(
        color = if (selected) activeColor else oneUi.surfaceMuted,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else oneUi.textSecondary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = if (selected) Color.White else oneUi.textSecondary
            )
        }
    }
}

@Composable
fun DurationChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    Surface(
        color = if (selected) activeColor else oneUi.surfaceMuted,
        shape = RoundedCornerShape(50),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            color = if (selected) Color.White else oneUi.textSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

private fun formatCountdown(remainingMs: Long): String {
    val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%dj %02dm", hours, minutes)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
