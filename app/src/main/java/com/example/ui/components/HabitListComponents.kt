package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.NegativeRose
import com.example.ui.theme.NeutralSlate
import com.example.ui.theme.OneUiBlue
import com.example.ui.theme.PositiveEmerald

@Composable
fun HabitListSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = oneUi.textMuted
        )
        Text(
            text = stringResource(R.string.score_legend_hint),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = oneUi.textMuted
        )
    }
}

@Composable
fun HabitListCard(
    habits: List<HabitEntity>,
    onToggleComplete: (HabitEntity) -> Unit,
    onEditHabit: (HabitEntity) -> Unit,
    onToggleReminder: (HabitEntity) -> Unit,
    onCycleScore: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    if (habits.isEmpty()) {
        Surface(
            color = oneUi.surfaceCard,
            shape = MaterialTheme.shapes.large,
            shadowElevation = if (oneUi.isDark) 0.dp else 1.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 36.dp),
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
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = oneUi.textMuted,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.empty_state_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = oneUi.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.empty_state_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = oneUi.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    Surface(
        color = oneUi.surfaceCard,
        shape = MaterialTheme.shapes.large,
        shadowElevation = if (oneUi.isDark) 0.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            habits.forEachIndexed { index, habit ->
                HabitRowItem(
                    habit = habit,
                    onToggleComplete = { onToggleComplete(habit) },
                    onEditTime = { onEditHabit(habit) },
                    onToggleReminder = { onToggleReminder(habit) },
                    onCycleScore = { onCycleScore(habit) },
                    onDelete = { onDeleteHabit(habit) }
                )
                if (index < habits.lastIndex) {
                    HorizontalDivider(
                        color = oneUi.divider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitRowItem(
    habit: HabitEntity,
    onToggleComplete: () -> Unit,
    onEditTime: () -> Unit,
    onToggleReminder: () -> Unit,
    onCycleScore: () -> Unit,
    onDelete: () -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val checkScale by animateFloatAsState(
        targetValue = if (habit.isCompleted) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )
    val checkBgColor by animateColorAsState(
        targetValue = if (habit.isCompleted) OneUiBlue else Color.Transparent,
        label = "checkBgColor"
    )

    val (badgeBg, badgeTextColor) = when (habit.type) {
        HabitType.POSITIVE -> PositiveEmerald.copy(alpha = 0.15f) to oneUi.positiveText
        HabitType.NEGATIVE -> NegativeRose.copy(alpha = 0.15f) to oneUi.negativeText
        HabitType.NEUTRAL -> NeutralSlate.copy(alpha = 0.15f) to oneUi.neutralText
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleComplete)
            .padding(start = 10.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
            .testTag("habit_row_${habit.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circular Checkbox (48dp touch target)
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
                    .size(24.dp)
                    .scale(checkScale)
                    .clip(CircleShape)
                    .background(checkBgColor)
                    .then(
                        if (!habit.isCompleted) {
                            Modifier.border(2.dp, oneUi.textMuted.copy(alpha = 0.7f), CircleShape)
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
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Title + Time pill + Category label
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = habit.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (habit.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (habit.isCompleted) oneUi.textMuted else oneUi.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = oneUi.surfaceMuted,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEditTime)
                        .testTag("habit_time_chip_${habit.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = oneUi.textSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = habit.time,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = oneUi.textSecondary
                        )
                    }
                }

                Text(
                    text = "• ${stringResource(habit.type.labelRes)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    color = badgeTextColor.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Action cluster: Reminder bell, Interactive Score Badge, Delete
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    tint = if (habit.isReminderEnabled) OneUiBlue else oneUi.textMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onCycleScore)
                    .padding(4.dp)
                    .testTag("habit_score_badge_${habit.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = habit.type.symbol,
                        color = badgeTextColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("habit_delete_${habit.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_habit),
                    tint = oneUi.textMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun QuickAddBottomBar(
    title: String,
    time: String,
    selectedType: HabitType,
    reminderEnabled: Boolean,
    onTitleChange: (String) -> Unit,
    onTimeClick: () -> Unit,
    onToggleReminder: () -> Unit,
    onSelectType: (HabitType) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    val bgColor = MaterialTheme.colorScheme.background

    Box(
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
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            color = oneUi.surfaceCard,
            shape = MaterialTheme.shapes.extraLarge,
            shadowElevation = if (oneUi.isDark) 4.dp else 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 10.dp)
            ) {
                // Row 1: Time pill + Text input + Bell toggle + Submit arrow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = oneUi.surfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onTimeClick)
                            .testTag("quick_add_time_button")
                    ) {
                        Text(
                            text = time,
                            style = MaterialTheme.typography.labelMedium,
                            color = oneUi.textPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (title.isEmpty()) {
                            Text(
                                text = stringResource(R.string.quick_add_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = oneUi.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = title,
                            onValueChange = onTitleChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = oneUi.textPrimary),
                            cursorBrush = SolidColor(OneUiBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_add_title_input")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (reminderEnabled) OneUiBlue.copy(alpha = 0.14f) else oneUi.surfaceMuted
                            )
                            .clickable(onClick = onToggleReminder)
                            .testTag("quick_add_reminder_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (reminderEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.NotificationsOff
                            },
                            contentDescription = stringResource(R.string.cd_toggle_reminder),
                            tint = if (reminderEnabled) OneUiBlue else oneUi.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    val canSubmit = title.isNotBlank()
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (canSubmit) OneUiBlue else OneUiBlue.copy(alpha = 0.55f))
                            .clickable(enabled = canSubmit, onClick = onSubmit)
                            .testTag("quick_add_submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = stringResource(R.string.cd_save_habit),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = oneUi.divider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Row 2: Score type selector chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.quick_add_score_label),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = oneUi.textMuted,
                        modifier = Modifier.padding(end = 2.dp)
                    )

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
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else oneUi.textSecondary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else oneUi.textSecondary
            )
        }
    }
}
