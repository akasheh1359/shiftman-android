package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.haptic.rememberHapticManager
import com.example.ui.theme.AppTheme

/**
 * Data spec for a top-level navigation item.
 * Uses official dedicated icons (Outline for normal state, Filled for selected state).
 */
data class NavItemSpec(
    val route: String,
    val title: String,
    @DrawableRes val unselectedIconRes: Int,
    @DrawableRes val selectedIconRes: Int,
    val testTag: String
)

val MainNavItems = listOf(
    NavItemSpec(
        route = "dashboard",
        title = "خانه",
        unselectedIconRes = R.drawable.ic_nav_home,
        selectedIconRes = R.drawable.ic_nav_home_selected,
        testTag = "nav_dashboard"
    ),
    NavItemSpec(
        route = "calendar",
        title = "تقویم",
        unselectedIconRes = R.drawable.ic_nav_calendar,
        selectedIconRes = R.drawable.ic_nav_calendar_selected,
        testTag = "nav_calendar"
    ),
    NavItemSpec(
        route = "shifts",
        title = "نوبت کاری",
        unselectedIconRes = R.drawable.ic_nav_shifts,
        selectedIconRes = R.drawable.ic_nav_shifts_selected,
        testTag = "nav_shifts"
    ),
    NavItemSpec(
        route = "calculator",
        title = "محاسبه‌گر",
        unselectedIconRes = R.drawable.ic_nav_calculator,
        selectedIconRes = R.drawable.ic_nav_calculator_selected,
        testTag = "nav_calculator"
    ),
    NavItemSpec(
        route = "reports",
        title = "گزارش‌ها",
        unselectedIconRes = R.drawable.ic_nav_reports,
        selectedIconRes = R.drawable.ic_nav_reports_selected,
        testTag = "nav_reports"
    ),
    NavItemSpec(
        route = "settings",
        title = "تنظیمات",
        unselectedIconRes = R.drawable.ic_nav_settings,
        selectedIconRes = R.drawable.ic_nav_settings_selected,
        testTag = "nav_settings"
    )
)

/**
 * Standard, modern, delicate, and low-height Navigation Bar for ShiftNeghar.
 * - Extends edge-to-edge horizontally across the entire screen.
 * - Clean, integrated design without heavy floating bubbles or busy cutouts.
 * - Minimal, proportional height (58dp content + navigation bars inset).
 * - Outline icon when unselected, Filled icon when selected.
 * - Preserves ShiftNeghar visual identity and theme palette.
 */
@Composable
fun ModernBottomNavigationBar(
    currentRoute: String,
    items: List<NavItemSpec> = MainNavItems,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val effectiveRoute = when (currentRoute) {
        "user_profile", "app_lock", "account_security", "learning_center", "personalization", "coworkers", "tasks" -> "settings"
        else -> if (items.any { it.route == currentRoute }) currentRoute else "dashboard"
    }
    val hapticManager = rememberHapticManager()
    val appColors = AppTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = appColors.navBarBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = appColors.divider
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = effectiveRoute == item.route

                    val activeIconColor = appColors.navActiveIcon
                    val activeTextColor = appColors.navActiveText
                    val inactiveColor = appColors.navInactiveIcon
                    val inactiveTextColor = appColors.navInactiveText

                    val animatedIconColor by animateColorAsState(
                        targetValue = if (isSelected) activeIconColor else inactiveColor,
                        animationSpec = tween(durationMillis = 180),
                        label = "nav_icon_color"
                    )

                    val animatedTextColor by animateColorAsState(
                        targetValue = if (isSelected) activeTextColor else inactiveTextColor,
                        animationSpec = tween(durationMillis = 180),
                        label = "nav_text_color"
                    )

                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 60.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 28.dp),
                                onClick = {
                                    hapticManager.performNavFeedback()
                                    onNavigate(item.route)
                                }
                            )
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (isSelected) item.selectedIconRes else item.unselectedIconRes
                                ),
                                contentDescription = item.title,
                                tint = animatedIconColor,
                                modifier = Modifier.size(22.dp)
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = item.title,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = animatedTextColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Standard Navigation Rail for expanded/tablet screens.
 */
@Composable
fun ModernNavigationRail(
    currentRoute: String,
    items: List<NavItemSpec> = MainNavItems,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = AppTheme.colors
    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .width(84.dp),
        containerColor = appColors.navBarBg,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            ) {
                Surface(
                    color = appColors.primarySoftBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_nav_home_selected),
                            contentDescription = "شیفت‌نگار",
                            tint = appColors.primaryAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "شیفت‌نگار",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = appColors.primaryAccent
                )
            }
        }
    ) {
        val activeColor = appColors.primaryAccent
        val inactiveColor = appColors.navInactiveIcon
        val effectiveRoute = when (currentRoute) {
            "user_profile", "app_lock", "account_security", "learning_center", "personalization" -> "settings"
            else -> if (items.any { it.route == currentRoute }) currentRoute else "dashboard"
        }
        val hapticManager = rememberHapticManager()

        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEach { item ->
                val isSelected = effectiveRoute == item.route
                NavigationRailItem(
                    selected = isSelected,
                    onClick = {
                        hapticManager.performNavFeedback()
                        onNavigate(item.route)
                    },
                    icon = {
                        Icon(
                            painter = painterResource(
                                id = if (isSelected) item.selectedIconRes else item.unselectedIconRes
                            ),
                            contentDescription = item.title,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = appColors.navActiveIcon,
                        selectedTextColor = appColors.navActiveText,
                        indicatorColor = appColors.navActiveBg,
                        unselectedIconColor = appColors.navInactiveIcon,
                        unselectedTextColor = appColors.navInactiveText
                    ),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .testTag(item.testTag)
                )
            }
        }
    }
}
