package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
import com.example.ui.theme.PositiveEmerald
import com.example.ui.viewmodel.ToastBanner

private val EDIT_PRESET_DURATIONS = listOf(0, 15, 30, 45, 60)

@Composable
fun SamsungHeadsUpBanner(
    habit: HabitEntity?,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    AnimatedVisibility(
        visible = habit != null,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (habit != null) {
            val isTimer = habit.isDurationTimer
            val accentColor = if (isTimer) NegativeRose else OneUiBlue

            Surface(
                color = oneUi.surfaceCard.copy(alpha = 0.97f),
                shape = MaterialTheme.shapes.large,
                shadowElevation = 14.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isTimer) NegativeRose.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("heads_up_reminder_banner")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTimer) Icons.Rounded.TimerOff else Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTimer) {
                                    stringResource(R.string.reminder_timer_banner_tag, habit.durationMinutes).uppercase()
                                } else {
                                    stringResource(R.string.reminder_banner_tag, habit.time).uppercase()
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isTimer) {
                                    stringResource(R.string.reminder_timer_stop_title, habit.title)
                                } else {
                                    habit.title
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = oneUi.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTimer) {
                                    stringResource(R.string.reminder_timer_stop_body, habit.time, habit.durationMinutes)
                                } else {
                                    stringResource(
                                        R.string.reminder_category_format,
                                        stringResource(habit.type.labelRes)
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = oneUi.textSecondary
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_dismiss_banner),
                                tint = oneUi.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = oneUi.divider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSnooze,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = oneUi.surfaceMuted,
                                contentColor = oneUi.textPrimary
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("banner_snooze_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Snooze,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(if (isTimer) R.string.action_extend_5m else R.string.action_snooze_5m),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        Button(
                            onClick = onComplete,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("banner_complete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(if (isTimer) R.string.action_stop_done else R.string.action_complete),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PillToastOverlay(
    toast: ToastBanner?,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 56.dp, start = 20.dp, end = 20.dp)
    ) {
        if (toast != null) {
            Surface(
                color = if (oneUi.isDark) Color(0xFFF4F4F5) else Color(0xFF18181B),
                contentColor = if (oneUi.isDark) Color(0xFF18181B) else Color.White,
                shape = RoundedCornerShape(50),
                shadowElevation = 8.dp
            ) {
                Text(
                    text = toast.message,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetTodaySheet(
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = oneUi.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.reset_modal_title),
                style = MaterialTheme.typography.titleLarge,
                color = oneUi.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.reset_modal_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = oneUi.textSecondary
            )
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = oneUi.surfaceMuted,
                        contentColor = oneUi.textPrimary
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.btn_cancel), style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onConfirmReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OneUiBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.btn_reset_now), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoGuideSheet(onDismiss: () -> Unit) {
    val oneUi = LocalOneUiColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = oneUi.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(R.drawable.habit_scorecard_logo_icon),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = stringResource(R.string.info_modal_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = oneUi.textPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = oneUi.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.info_modal_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = oneUi.textSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))

            GuideScoreRow(
                symbol = "+",
                badgeColor = PositiveEmerald,
                title = stringResource(R.string.info_positive_title),
                description = stringResource(R.string.info_positive_desc),
                titleColor = oneUi.positiveText
            )
            Spacer(modifier = Modifier.height(10.dp))
            GuideScoreRow(
                symbol = "=",
                badgeColor = NeutralSlate,
                title = stringResource(R.string.info_neutral_title),
                description = stringResource(R.string.info_neutral_desc),
                titleColor = oneUi.neutralText
            )
            Spacer(modifier = Modifier.height(10.dp))
            GuideScoreRow(
                symbol = "−",
                badgeColor = NegativeRose,
                title = stringResource(R.string.info_negative_title),
                description = stringResource(R.string.info_negative_desc),
                titleColor = oneUi.negativeText
            )

            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OneUiBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(stringResource(R.string.btn_understand), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun GuideScoreRow(
    symbol: String,
    badgeColor: Color,
    title: String,
    description: String,
    titleColor: Color
) {
    val oneUi = LocalOneUiColors.current
    Surface(
        color = badgeColor.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = symbol,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = titleColor
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = oneUi.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    hasNotificationPermission: Boolean,
    isSoundEnabled: Boolean,
    notificationSoundUri: String?,
    notificationSoundTitle: String,
    onRequestPermission: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectPresetSound: (uriString: String?, title: String) -> Unit,
    onPickSystemSound: () -> Unit,
    onTriggerTestReminder: () -> Unit,
    onDismiss: () -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val defaultLabel = stringResource(R.string.sound_preset_default)
    val alarmLabel = stringResource(R.string.sound_preset_alarm)
    val ringtoneLabel = stringResource(R.string.sound_preset_ringtone)
    val silentLabel = stringResource(R.string.sound_preset_silent)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = oneUi.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(OneUiBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = OneUiBlue,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.notif_modal_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = oneUi.textPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = oneUi.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // System permission card
            Surface(
                color = oneUi.surfaceMuted,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = stringResource(R.string.notif_system_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = oneUi.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                if (hasNotificationPermission) R.string.notif_status_granted else R.string.notif_status_denied
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = oneUi.textSecondary
                        )
                    }

                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasNotificationPermission) {
                                PositiveEmerald.copy(alpha = 0.16f)
                            } else {
                                OneUiBlue
                            },
                            contentColor = if (hasNotificationPermission) oneUi.positiveText else Color.White
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("notif_permission_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (hasNotificationPermission) R.string.btn_allowed else R.string.btn_allow
                            ),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sound toggle card
            Surface(
                color = oneUi.surfaceMuted,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleSound)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.notif_sound_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = oneUi.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.notif_sound_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = oneUi.textSecondary
                        )
                    }
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = OneUiBlue
                        ),
                        modifier = Modifier.testTag("notif_sound_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Custom Notification Sound Picker Card
            Surface(
                color = oneUi.surfaceMuted,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = OneUiBlue,
                                modifier = Modifier.size(19.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.notif_pick_sound_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = oneUi.textPrimary
                                )
                                Text(
                                    text = notificationSoundTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OneUiBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onPickSystemSound,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, OneUiBlue),
                            modifier = Modifier.testTag("notif_pick_sound_button")
                        ) {
                            Text(
                                text = stringResource(R.string.notif_pick_sound_button),
                                style = MaterialTheme.typography.labelMedium,
                                color = OneUiBlue
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            DurationChip(
                                label = defaultLabel,
                                selected = isSoundEnabled && (notificationSoundUri == null || notificationSoundUri == "default"),
                                activeColor = OneUiBlue,
                                onClick = { onSelectPresetSound("default", defaultLabel) },
                                modifier = Modifier.testTag("sound_preset_default")
                            )
                        }
                        item {
                            DurationChip(
                                label = alarmLabel,
                                selected = isSoundEnabled && notificationSoundUri == "alarm",
                                activeColor = OneUiBlue,
                                onClick = { onSelectPresetSound("alarm", alarmLabel) },
                                modifier = Modifier.testTag("sound_preset_alarm")
                            )
                        }
                        item {
                            DurationChip(
                                label = ringtoneLabel,
                                selected = isSoundEnabled && notificationSoundUri == "ringtone",
                                activeColor = OneUiBlue,
                                onClick = { onSelectPresetSound("ringtone", ringtoneLabel) },
                                modifier = Modifier.testTag("sound_preset_ringtone")
                            )
                        }
                        item {
                            DurationChip(
                                label = silentLabel,
                                selected = !isSoundEnabled || notificationSoundUri == "silent",
                                activeColor = NeutralSlate,
                                onClick = { onSelectPresetSound("silent", silentLabel) },
                                modifier = Modifier.testTag("sound_preset_silent")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTriggerTestReminder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OneUiBlue.copy(alpha = 0.14f),
                        contentColor = OneUiBlue
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.btn_test_notif), style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OneUiBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.btn_done), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitSheet(
    habit: HabitEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (
        title: String,
        type: HabitType,
        time: String,
        reminderEnabled: Boolean,
        durationMinutes: Int,
        repeatFrequency: RepeatFrequency
    ) -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(habit.id) { mutableStateOf(habit.title) }
    var selectedType by remember(habit.id) { mutableStateOf(habit.type) }
    var time by remember(habit.id) { mutableStateOf(habit.time) }
    var reminderEnabled by remember(habit.id) { mutableStateOf(habit.isReminderEnabled) }
    var durationMinutes by remember(habit.id) { mutableIntStateOf(habit.durationMinutes) }
    var repeatFrequency by remember(habit.id) { mutableStateOf(habit.repeatFrequency) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomDuration by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = oneUi.surfaceCard,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.edit_modal_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = oneUi.textPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = oneUi.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.edit_field_title).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = oneUi.textMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = oneUi.surfaceMuted,
                    unfocusedContainerColor = oneUi.surfaceMuted,
                    focusedBorderColor = OneUiBlue,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_habit_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.edit_field_type).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = oneUi.textMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitType.entries.forEach { habitType ->
                    val typeColor = when (habitType) {
                        HabitType.POSITIVE -> PositiveEmerald
                        HabitType.NEUTRAL -> NeutralSlate
                        HabitType.NEGATIVE -> NegativeRose
                    }
                    val selected = selectedType == habitType
                    Surface(
                        color = if (selected) typeColor else oneUi.surfaceMuted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedType = habitType }
                            .testTag("edit_habit_type_${habitType.name.lowercase()}")
                    ) {
                        Text(
                            text = "${habitType.symbol} ${stringResource(habitType.labelRes).substringBefore(" ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else oneUi.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.edit_field_time).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = oneUi.textMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = oneUi.surfaceMuted,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { showTimePicker = true }
                            .testTag("edit_habit_time_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = time,
                                style = MaterialTheme.typography.bodyLarge,
                                color = oneUi.textPrimary
                            )
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = OneUiBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.edit_field_alarm).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = oneUi.textMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = if (reminderEnabled) OneUiBlue.copy(alpha = 0.14f) else oneUi.surfaceMuted,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { reminderEnabled = !reminderEnabled }
                            .testTag("edit_habit_alarm_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    if (reminderEnabled) R.string.alarm_active else R.string.alarm_off
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (reminderEnabled) OneUiBlue else oneUi.textMuted
                            )
                            Icon(
                                imageVector = if (reminderEnabled) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Outlined.NotificationsOff
                                },
                                contentDescription = null,
                                tint = if (reminderEnabled) OneUiBlue else oneUi.textMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.edit_field_repeat).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = oneUi.textMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(RepeatFrequency.entries) { freq ->
                    DurationChip(
                        label = stringResource(freq.labelRes),
                        selected = repeatFrequency == freq,
                        activeColor = OneUiReminderIndigo,
                        onClick = { repeatFrequency = freq },
                        modifier = Modifier.testTag("edit_habit_repeat_${freq.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.edit_field_duration).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = oneUi.textMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(EDIT_PRESET_DURATIONS) { minutes ->
                    val label = if (minutes == 0) {
                        stringResource(R.string.duration_none)
                    } else {
                        stringResource(R.string.duration_minutes_short, minutes)
                    }
                    DurationChip(
                        label = label,
                        selected = durationMinutes == minutes,
                        activeColor = if (minutes == 0) NeutralSlate else OneUiBlue,
                        onClick = {
                            durationMinutes = minutes
                            if (minutes > 0) reminderEnabled = true
                        }
                    )
                }
                item {
                    val isCustom = durationMinutes > 0 && durationMinutes !in EDIT_PRESET_DURATIONS
                    DurationChip(
                        label = if (isCustom) {
                            stringResource(R.string.duration_minutes_short, durationMinutes)
                        } else {
                            stringResource(R.string.duration_custom)
                        },
                        selected = isCustom,
                        activeColor = CompletedAmber,
                        onClick = { showCustomDuration = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NegativeRose.copy(alpha = 0.14f),
                        contentColor = oneUi.negativeText
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_habit_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_habit),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(stringResource(R.string.btn_delete_habit), style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        onSave(
                            title,
                            selectedType,
                            time,
                            reminderEnabled,
                            durationMinutes,
                            repeatFrequency
                        )
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OneUiBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("edit_habit_save_button")
                ) {
                    Text(stringResource(R.string.btn_save_changes), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showTimePicker) {
        OneUiTimePickerDialog(
            initialTime = time,
            onDismiss = { showTimePicker = false },
            onConfirm = { picked ->
                time = picked
                showTimePicker = false
            }
        )
    }

    if (showCustomDuration) {
        CustomDurationDialog(
            initialMinutes = if (durationMinutes > 0) durationMinutes else 20,
            onDismiss = { showCustomDuration = false },
            onConfirm = { mins ->
                durationMinutes = mins
                if (mins > 0) reminderEnabled = true
                showCustomDuration = false
            }
        )
    }
}

@Composable
fun CustomDurationDialog(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val oneUi = LocalOneUiColors.current
    var text by remember { mutableStateOf(if (initialMinutes > 0) initialMinutes.toString() else "20") }
    val parsedMinutes = text.toIntOrNull()?.coerceIn(1, 720)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = oneUi.surfaceCard,
            shape = MaterialTheme.shapes.extraLarge,
            shadowElevation = 12.dp
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.duration_custom_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = oneUi.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { input ->
                        if (input.length <= 3 && input.all { it.isDigit() }) {
                            text = input
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.duration_custom_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = oneUi.textMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = oneUi.surfaceMuted,
                        unfocusedContainerColor = oneUi.surfaceMuted,
                        focusedBorderColor = OneUiBlue,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_duration_input")
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.btn_cancel), color = oneUi.textSecondary)
                    }
                    TextButton(
                        enabled = parsedMinutes != null,
                        onClick = { parsedMinutes?.let(onConfirm) },
                        modifier = Modifier.testTag("custom_duration_confirm")
                    ) {
                        Text(stringResource(R.string.btn_ok), color = OneUiBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneUiTimePickerDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val parts = initialTime.split(":")
    val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 7
    val initMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

    val pickerState = rememberTimePickerState(
        initialHour = initHour,
        initialMinute = initMinute,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = oneUi.surfaceCard,
            shape = MaterialTheme.shapes.extraLarge,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.time_picker_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = oneUi.textPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
                TimePicker(state = pickerState)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.btn_cancel), color = oneUi.textSecondary)
                    }
                    TextButton(
                        onClick = {
                            val formatted = String.format(
                                java.util.Locale.US,
                                "%02d:%02d",
                                pickerState.hour,
                                pickerState.minute
                            )
                            onConfirm(formatted)
                        }
                    ) {
                        Text(stringResource(R.string.btn_ok), color = OneUiBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
