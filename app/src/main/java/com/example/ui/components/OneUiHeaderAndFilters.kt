package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HabitFilter
import com.example.ui.theme.CompletedAmber
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.NegativeRose
import com.example.ui.theme.NeutralSlate
import com.example.ui.theme.OneUiBlue
import com.example.ui.theme.PositiveEmerald

@Composable
fun TopUtilityBar(
    dateLabel: String,
    isDarkTheme: Boolean,
    hasNotificationPermission: Boolean,
    onOpenNotifications: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenReset: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dateLabel.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = oneUi.textMuted,
            modifier = Modifier.padding(start = 8.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("top_notifications_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications_center),
                        tint = oneUi.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 11.dp, end = 11.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (hasNotificationPermission) PositiveEmerald else CompletedAmber)
                )
            }

            IconButton(
                onClick = onOpenInfo,
                modifier = Modifier.testTag("top_info_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.cd_habit_guide),
                    tint = oneUi.textSecondary
                )
            }

            IconButton(
                onClick = onOpenReset,
                modifier = Modifier.testTag("top_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.cd_reset_today),
                    tint = oneUi.textSecondary
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("top_theme_button")
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = stringResource(R.string.cd_toggle_theme),
                    tint = if (isDarkTheme) CompletedAmber else oneUi.textSecondary
                )
            }
        }
    }
}

@Composable
fun StickyCompactHeader(
    visible: Boolean,
    formattedScore: String,
    isDarkTheme: Boolean,
    hasNotificationPermission: Boolean,
    onOpenNotifications: () -> Unit,
    onOpenReset: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = oneUi.textPrimary
                    )
                    Surface(
                        color = OneUiBlue.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = stringResource(R.string.sticky_score_format, formattedScore),
                            style = MaterialTheme.typography.labelMedium,
                            color = OneUiBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = onOpenNotifications) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications_center),
                                tint = oneUi.textSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 11.dp, end = 11.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (hasNotificationPermission) PositiveEmerald else CompletedAmber)
                        )
                    }
                    IconButton(onClick = onOpenReset) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_reset_today),
                            tint = oneUi.textSecondary
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = if (isDarkTheme) CompletedAmber else oneUi.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroScoreHeader(
    dailyScore: Int,
    completedCount: Int,
    totalCount: Int,
    collapseFraction: Float,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    val formattedScore = if (dailyScore > 0) "+$dailyScore" else dailyScore.toString()
    val scoreColor = when {
        dailyScore > 0 -> oneUi.positiveText
        dailyScore < 0 -> oneUi.negativeText
        else -> OneUiBlue
    }
    val visualAlpha = (1f - collapseFraction * 0.75f).coerceIn(0.25f, 1f)
    val visualScale = (1f - collapseFraction * 0.05f).coerceIn(0.95f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 24.dp, start = 8.dp, end = 8.dp)
            .alpha(visualAlpha)
            .scale(visualScale),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.header_title),
            style = MaterialTheme.typography.displaySmall,
            color = oneUi.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        val subtitle = buildAnnotatedString {
            append(stringResource(R.string.score_today_prefix))
            withStyle(SpanStyle(color = scoreColor, fontWeight = FontWeight.Bold)) {
                append(formattedScore)
            }
            append(" • ")
            append(stringResource(R.string.completed_summary_format, completedCount, totalCount))
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = oneUi.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CategorySummaryGrid(
    selectedFilter: HabitFilter,
    totalCount: Int,
    positiveCount: Int,
    neutralCount: Int,
    negativeCount: Int,
    completedCount: Int,
    onSelectFilter: (HabitFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Surface(
        color = oneUi.surfaceCard,
        shape = MaterialTheme.shapes.large,
        shadowElevation = if (oneUi.isDark) 0.dp else 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryFilterCard(
                    label = stringResource(R.string.filter_all),
                    count = totalCount,
                    isSelected = selectedFilter == HabitFilter.ALL,
                    badgeBackground = OneUiBlue,
                    badgeContentColor = Color.White,
                    countColor = oneUi.textPrimary,
                    leadingSymbol = null,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.FormatListBulleted,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = { onSelectFilter(HabitFilter.ALL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_card_all")
                )

                CategoryFilterCard(
                    label = stringResource(R.string.filter_positive),
                    count = positiveCount,
                    isSelected = selectedFilter == HabitFilter.POSITIVE,
                    badgeBackground = PositiveEmerald.copy(alpha = 0.16f),
                    badgeContentColor = oneUi.positiveText,
                    countColor = oneUi.positiveText,
                    leadingSymbol = "+",
                    leadingIcon = null,
                    onClick = { onSelectFilter(HabitFilter.POSITIVE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_card_positive")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryFilterCard(
                    label = stringResource(R.string.filter_neutral),
                    count = neutralCount,
                    isSelected = selectedFilter == HabitFilter.NEUTRAL,
                    badgeBackground = NeutralSlate.copy(alpha = 0.16f),
                    badgeContentColor = oneUi.neutralText,
                    countColor = oneUi.neutralText,
                    leadingSymbol = "=",
                    leadingIcon = null,
                    onClick = { onSelectFilter(HabitFilter.NEUTRAL) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_card_neutral")
                )

                CategoryFilterCard(
                    label = stringResource(R.string.filter_negative),
                    count = negativeCount,
                    isSelected = selectedFilter == HabitFilter.NEGATIVE,
                    badgeBackground = NegativeRose.copy(alpha = 0.16f),
                    badgeContentColor = oneUi.negativeText,
                    countColor = oneUi.negativeText,
                    leadingSymbol = "−",
                    leadingIcon = null,
                    onClick = { onSelectFilter(HabitFilter.NEGATIVE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("filter_card_negative")
                )
            }

            // Full-width "Selesai Hari Ini" card matching HTML prototype
            val completedSelected = selectedFilter == HabitFilter.COMPLETED
            Surface(
                color = if (completedSelected) OneUiBlue.copy(alpha = 0.11f) else oneUi.surfaceMuted.copy(alpha = 0.72f),
                shape = MaterialTheme.shapes.medium,
                border = if (completedSelected) BorderStroke(2.dp, OneUiBlue) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectFilter(HabitFilter.COMPLETED) }
                    .testTag("filter_card_completed")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CompletedAmber.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = oneUi.completedText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.filter_completed),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = oneUi.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.filter_completed_subtitle),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = oneUi.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = completedCount.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = oneUi.completedText
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterCard(
    label: String,
    count: Int,
    isSelected: Boolean,
    badgeBackground: Color,
    badgeContentColor: Color,
    countColor: Color,
    leadingSymbol: String?,
    leadingIcon: (@Composable () -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Surface(
        color = if (isSelected) OneUiBlue.copy(alpha = 0.11f) else oneUi.surfaceMuted.copy(alpha = 0.72f),
        shape = MaterialTheme.shapes.medium,
        border = if (isSelected) BorderStroke(2.dp, OneUiBlue) else null,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(badgeBackground),
                    contentAlignment = Alignment.Center
                ) {
                    if (leadingIcon != null) {
                        leadingIcon()
                    } else if (leadingSymbol != null) {
                        Text(
                            text = leadingSymbol,
                            color = badgeContentColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                    color = oneUi.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = countColor
            )
        }
    }
}
