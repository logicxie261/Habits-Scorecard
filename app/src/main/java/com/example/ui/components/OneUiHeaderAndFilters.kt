package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HabitFilter
import com.example.data.model.SortMode
import com.example.ui.theme.CompletedAmber
import com.example.ui.theme.LocalOneUiColors
import com.example.ui.theme.NegativeRose
import com.example.ui.theme.NeutralSlate
import com.example.ui.theme.OneUiBlue
import com.example.ui.theme.OneUiReminderIndigo
import com.example.ui.theme.PositiveEmerald

@Composable
fun ReminderTopBar(
    activeFilter: HabitFilter,
    dailyScore: Int,
    isSearchActive: Boolean,
    searchQuery: String,
    isDarkTheme: Boolean,
    hasNotificationPermission: Boolean,
    onOpenMenu: () -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenReset: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current
    var showOverflowMenu by remember { mutableStateOf(false) }

    val activeTitle = when (activeFilter) {
        HabitFilter.ALL -> stringResource(R.string.filter_all)
        HabitFilter.POSITIVE -> stringResource(R.string.filter_positive)
        HabitFilter.NEUTRAL -> stringResource(R.string.filter_neutral)
        HabitFilter.NEGATIVE -> stringResource(R.string.filter_negative)
        HabitFilter.COMPLETED -> stringResource(R.string.filter_completed)
    }

    val formattedScore = if (dailyScore > 0) "+$dailyScore" else dailyScore.toString()
    val scoreColor = when {
        dailyScore > 0 -> oneUi.positiveText
        dailyScore < 0 -> oneUi.negativeText
        else -> OneUiBlue
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("top_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_open_menu),
                        tint = oneUi.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = activeTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = oneUi.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    color = scoreColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = stringResource(R.string.sticky_score_format, formattedScore),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = scoreColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onToggleSearch(!isSearchActive) },
                    modifier = Modifier.testTag("top_search_button")
                ) {
                    Icon(
                        imageVector = if (isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = stringResource(
                            if (isSearchActive) R.string.cd_clear_search else R.string.cd_search
                        ),
                        tint = if (isSearchActive) OneUiBlue else oneUi.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { showOverflowMenu = true },
                        modifier = Modifier.testTag("top_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_options),
                            tint = oneUi.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        containerColor = oneUi.surfaceCard,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.cd_notifications_center),
                                    color = oneUi.textPrimary
                                )
                            },
                            leadingIcon = {
                                Box {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = OneUiBlue
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (hasNotificationPermission) PositiveEmerald else CompletedAmber
                                            )
                                    )
                                }
                            },
                            onClick = {
                                showOverflowMenu = false
                                onOpenNotifications()
                            },
                            modifier = Modifier.testTag("menu_notifications_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.cd_reset_today),
                                    color = oneUi.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = oneUi.textSecondary
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onOpenReset()
                            },
                            modifier = Modifier.testTag("menu_reset_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.cd_toggle_theme),
                                    color = oneUi.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    tint = if (isDarkTheme) CompletedAmber else oneUi.textSecondary
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onToggleTheme()
                            },
                            modifier = Modifier.testTag("menu_theme_item")
                        )

                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.cd_habit_guide),
                                    color = oneUi.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = oneUi.textSecondary
                                )
                            },
                            onClick = {
                                showOverflowMenu = false
                                onOpenInfo()
                            },
                            modifier = Modifier.testTag("menu_info_item")
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isSearchActive,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = oneUi.surfaceCard,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = oneUi.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = oneUi.textMuted
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = oneUi.textPrimary),
                            cursorBrush = SolidColor(OneUiBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {}),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("top_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onSearchQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = oneUi.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HorizontalCategoryStrip(
    selectedFilter: HabitFilter,
    activeReminderCount: Int,
    totalCount: Int,
    positiveCount: Int,
    neutralCount: Int,
    negativeCount: Int,
    completedCount: Int,
    onSelectFilter: (HabitFilter) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            QuickStripCard(
                label = stringResource(R.string.filter_reminders_card),
                count = activeReminderCount,
                isSelected = false,
                badgeBackground = OneUiReminderIndigo,
                badgeContentColor = Color.White,
                leadingSymbol = null,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("strip_card_reminders")
            )
        }

        item {
            QuickStripCard(
                label = stringResource(R.string.filter_all_card),
                count = totalCount,
                isSelected = selectedFilter == HabitFilter.ALL,
                badgeBackground = if (selectedFilter == HabitFilter.ALL) OneUiBlue else oneUi.surfaceMuted,
                badgeContentColor = if (selectedFilter == HabitFilter.ALL) Color.White else oneUi.textSecondary,
                leadingSymbol = null,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = null,
                        tint = if (selectedFilter == HabitFilter.ALL) Color.White else oneUi.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = { onSelectFilter(HabitFilter.ALL) },
                modifier = Modifier.testTag("filter_card_all")
            )
        }

        item {
            QuickStripCard(
                label = stringResource(R.string.filter_positive),
                count = positiveCount,
                isSelected = selectedFilter == HabitFilter.POSITIVE,
                badgeBackground = PositiveEmerald.copy(alpha = 0.16f),
                badgeContentColor = oneUi.positiveText,
                leadingSymbol = "+",
                leadingIcon = null,
                onClick = { onSelectFilter(HabitFilter.POSITIVE) },
                modifier = Modifier.testTag("filter_card_positive")
            )
        }

        item {
            QuickStripCard(
                label = stringResource(R.string.filter_neutral),
                count = neutralCount,
                isSelected = selectedFilter == HabitFilter.NEUTRAL,
                badgeBackground = NeutralSlate.copy(alpha = 0.16f),
                badgeContentColor = oneUi.neutralText,
                leadingSymbol = "=",
                leadingIcon = null,
                onClick = { onSelectFilter(HabitFilter.NEUTRAL) },
                modifier = Modifier.testTag("filter_card_neutral")
            )
        }

        item {
            QuickStripCard(
                label = stringResource(R.string.filter_negative),
                count = negativeCount,
                isSelected = selectedFilter == HabitFilter.NEGATIVE,
                badgeBackground = NegativeRose.copy(alpha = 0.16f),
                badgeContentColor = oneUi.negativeText,
                leadingSymbol = "−",
                leadingIcon = null,
                onClick = { onSelectFilter(HabitFilter.NEGATIVE) },
                modifier = Modifier.testTag("filter_card_negative")
            )
        }

        item {
            QuickStripCard(
                label = stringResource(R.string.filter_completed),
                count = completedCount,
                isSelected = selectedFilter == HabitFilter.COMPLETED,
                badgeBackground = CompletedAmber.copy(alpha = 0.16f),
                badgeContentColor = oneUi.completedText,
                leadingSymbol = null,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = oneUi.completedText,
                        modifier = Modifier.size(16.dp)
                    )
                },
                onClick = { onSelectFilter(HabitFilter.COMPLETED) },
                modifier = Modifier.testTag("filter_card_completed")
            )
        }
    }
}

@Composable
private fun QuickStripCard(
    label: String,
    count: Int,
    isSelected: Boolean,
    badgeBackground: Color,
    badgeContentColor: Color,
    leadingSymbol: String?,
    leadingIcon: (@Composable () -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Surface(
        color = oneUi.surfaceCard,
        shape = RoundedCornerShape(20.dp),
        border = if (isSelected) BorderStroke(1.8.dp, OneUiBlue) else null,
        shadowElevation = if (oneUi.isDark) 0.dp else 0.5.dp,
        modifier = modifier
            .width(114.dp)
            .clip(RoundedCornerShape(20.dp))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    ),
                    color = if (isSelected) oneUi.textPrimary else oneUi.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = oneUi.textMuted
                )
            }
        }
    }
}

@Composable
fun SortControlRow(
    sortMode: SortMode,
    sortAscending: Boolean,
    onCycleSortMode: () -> Unit,
    onToggleDirection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val oneUi = LocalOneUiColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .minimumInteractiveComponentSize()
                .clickable(onClick = onCycleSortMode)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("sort_mode_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = null,
                tint = oneUi.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(sortMode.labelRes),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = oneUi.textSecondary
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(14.dp)
                .background(oneUi.divider)
        )

        IconButton(
            onClick = onToggleDirection,
            modifier = Modifier
                .size(40.dp)
                .testTag("sort_direction_button")
        ) {
            Icon(
                imageVector = if (sortAscending) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                contentDescription = stringResource(R.string.cd_sort_direction),
                tint = oneUi.textSecondary,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun OneUiNavigationDrawerContent(
    selectedFilter: HabitFilter,
    dailyScore: Int,
    completedCount: Int,
    totalCount: Int,
    positiveCount: Int,
    neutralCount: Int,
    negativeCount: Int,
    isDarkTheme: Boolean,
    notificationSoundTitle: String,
    onSelectFilter: (HabitFilter) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenReset: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenInfo: () -> Unit
) {
    val oneUi = LocalOneUiColors.current
    val formattedScore = if (dailyScore > 0) "+$dailyScore" else dailyScore.toString()

    ModalDrawerSheet(
        drawerContainerColor = oneUi.surfaceCard,
        drawerContentColor = oneUi.textPrimary,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.habit_scorecard_logo_icon),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.header_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = oneUi.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.drawer_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = oneUi.textSecondary,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = OneUiBlue.copy(alpha = 0.1f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.filter_score_card),
                            style = MaterialTheme.typography.labelMedium,
                            color = oneUi.textSecondary
                        )
                        Text(
                            text = stringResource(R.string.completed_summary_format, completedCount, totalCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = oneUi.textMuted
                        )
                    }
                    Text(
                        text = formattedScore,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = OneUiBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = oneUi.divider)
            Spacer(modifier = Modifier.height(8.dp))

            val itemColors = NavigationDrawerItemDefaults.colors(
                selectedContainerColor = OneUiBlue.copy(alpha = 0.12f),
                selectedIconColor = OneUiBlue,
                selectedTextColor = OneUiBlue,
                unselectedContainerColor = Color.Transparent,
                unselectedIconColor = oneUi.textSecondary,
                unselectedTextColor = oneUi.textPrimary
            )

            DrawerCategoryRow(
                label = stringResource(R.string.filter_all),
                count = totalCount,
                selected = selectedFilter == HabitFilter.ALL,
                colors = itemColors,
                onClick = { onSelectFilter(HabitFilter.ALL) }
            )
            DrawerCategoryRow(
                label = stringResource(R.string.filter_positive),
                count = positiveCount,
                selected = selectedFilter == HabitFilter.POSITIVE,
                colors = itemColors,
                onClick = { onSelectFilter(HabitFilter.POSITIVE) }
            )
            DrawerCategoryRow(
                label = stringResource(R.string.filter_neutral),
                count = neutralCount,
                selected = selectedFilter == HabitFilter.NEUTRAL,
                colors = itemColors,
                onClick = { onSelectFilter(HabitFilter.NEUTRAL) }
            )
            DrawerCategoryRow(
                label = stringResource(R.string.filter_negative),
                count = negativeCount,
                selected = selectedFilter == HabitFilter.NEGATIVE,
                colors = itemColors,
                onClick = { onSelectFilter(HabitFilter.NEGATIVE) }
            )
            DrawerCategoryRow(
                label = stringResource(R.string.filter_completed),
                count = completedCount,
                selected = selectedFilter == HabitFilter.COMPLETED,
                colors = itemColors,
                onClick = { onSelectFilter(HabitFilter.COMPLETED) }
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = oneUi.divider)
            Spacer(modifier = Modifier.height(8.dp))

            NavigationDrawerItem(
                label = {
                    Column {
                        Text(stringResource(R.string.cd_notifications_center), style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = notificationSoundTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = oneUi.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                icon = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
                selected = false,
                colors = itemColors,
                onClick = onOpenNotifications
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.cd_reset_today), style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
                selected = false,
                colors = itemColors,
                onClick = onOpenReset
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.cd_toggle_theme), style = MaterialTheme.typography.labelLarge) },
                icon = {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = null
                    )
                },
                selected = false,
                colors = itemColors,
                onClick = onToggleTheme
            )

            NavigationDrawerItem(
                label = { Text(stringResource(R.string.cd_habit_guide), style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                selected = false,
                colors = itemColors,
                onClick = onOpenInfo
            )
        }
    }
}

@Composable
private fun DrawerCategoryRow(
    label: String,
    count: Int,
    selected: Boolean,
    colors: androidx.compose.material3.NavigationDrawerItemColors,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        badge = { Text(count.toString(), style = MaterialTheme.typography.labelMedium) },
        selected = selected,
        colors = colors,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp)
    )
}
