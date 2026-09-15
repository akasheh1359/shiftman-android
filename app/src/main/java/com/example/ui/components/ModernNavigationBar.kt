package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.isAppInDarkTheme

data class NavItemSpec(
    val route: String,
    val title: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector,
    val accentColor: Color,
    val testTag: String
)

val MainNavItems = listOf(
    NavItemSpec(
        route = "dashboard",
        title = "صفحه اصلی",
        unselectedIcon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
        accentColor = Color(0xFF245447),
        testTag = "nav_dashboard"
    ),
    NavItemSpec(
        route = "calendar",
        title = "تقویم",
        unselectedIcon = Icons.Outlined.CalendarMonth,
        selectedIcon = Icons.Filled.CalendarMonth,
        accentColor = Color(0xFF245447),
        testTag = "nav_calendar"
    ),
    NavItemSpec(
        route = "shifts",
        title = "نوبت کاری",
        unselectedIcon = Icons.Outlined.Schedule,
        selectedIcon = Icons.Filled.Schedule,
        accentColor = Color(0xFF245447),
        testTag = "nav_shifts"
    ),
    NavItemSpec(
        route = "calculator",
        title = "محاسبه‌گر",
        unselectedIcon = Icons.Outlined.Calculate,
        selectedIcon = Icons.Filled.Calculate,
        accentColor = Color(0xFF245447),
        testTag = "nav_calculator"
    ),
    NavItemSpec(
        route = "reports",
        title = "گزارش‌ها",
        unselectedIcon = Icons.Outlined.Analytics,
        selectedIcon = Icons.Filled.Analytics,
        accentColor = Color(0xFF245447),
        testTag = "nav_reports"
    ),
    NavItemSpec(
        route = "settings",
        title = "تنظیمات",
        unselectedIcon = Icons.Outlined.Settings,
        selectedIcon = Icons.Filled.Settings,
        accentColor = Color(0xFF245447),
        testTag = "nav_settings"
    )
)

@Composable
fun ModernBottomNavigationBar(
    currentRoute: String,
    items: List<NavItemSpec> = MainNavItems,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val effectiveRoute = when (currentRoute) {
        "account_security", "learning_center" -> "settings"
        else -> if (items.any { it.route == currentRoute }) currentRoute else "dashboard"
    }
    var itemPositions by remember { mutableStateOf(mapOf<String, Float>()) }
    val animatedCutoutX = remember { Animatable(0f) }
    
    LaunchedEffect(effectiveRoute, itemPositions) {
        val targetX = itemPositions[effectiveRoute]
        if (targetX != null) {
            if (animatedCutoutX.value == 0f) {
                animatedCutoutX.snapTo(targetX)
            } else {
                animatedCutoutX.animateTo(
                    targetValue = targetX,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 80f)
                )
            }
        }
    }
    
    val selectedItem = items.find { it.route == effectiveRoute }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .height(96.dp)
    ) {
        val barColor = MaterialTheme.colorScheme.surface
        val isDark = isAppInDarkTheme()
        val unselectedTextColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF1E293B)
        val selectedTextColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4338CA)
        val unselectedIconTint = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f) else Color(0xFF64748B)
        
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .align(Alignment.BottomCenter)
            .shadow(16.dp, RoundedCornerShape(24.dp), clip = false)
        ) {
            val width = size.width
            val height = size.height
            val radius = 24.dp.toPx()
            
            val cutoutRadius = 36.dp.toPx()
            val dipDepth = 30.dp.toPx()
            val cutoutCenterX = animatedCutoutX.value
            
            val path = Path().apply {
                moveTo(0f, radius)
                quadraticBezierTo(0f, 0f, radius, 0f)
                
                if (cutoutCenterX > 0f && selectedItem != null) {
                    val p1x = cutoutCenterX - cutoutRadius * 1.3f
                    val p1y = 0f
                    
                    val p2x = cutoutCenterX - cutoutRadius * 0.7f
                    val p2y = 0f
                    
                    val p3x = cutoutCenterX - cutoutRadius * 0.8f
                    val p3y = dipDepth
                    
                    val p4x = cutoutCenterX
                    val p4y = dipDepth
                    
                    lineTo(p1x, p1y)
                    cubicTo(p2x, p2y, p3x, p3y, p4x, p4y)
                    
                    val p5x = cutoutCenterX + cutoutRadius * 0.8f
                    val p5y = dipDepth
                    
                    val p6x = cutoutCenterX + cutoutRadius * 0.7f
                    val p6y = 0f
                    
                    val p7x = cutoutCenterX + cutoutRadius * 1.3f
                    val p7y = 0f
                    
                    cubicTo(p5x, p5y, p6x, p6y, p7x, p7y)
                }
                
                lineTo(width - radius, 0f)
                quadraticBezierTo(width, 0f, width, radius)
                lineTo(width, height - radius)
                quadraticBezierTo(width, height, width - radius, height)
                lineTo(radius, height)
                quadraticBezierTo(0f, height, 0f, height - radius)
                close()
            }
            drawPath(path, color = barColor)
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = effectiveRoute == item.route
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onGloballyPositioned { coordinates ->
                            val centerX = coordinates.positionInParent().x + coordinates.size.width / 2f
                            if (itemPositions[item.route] != centerX) {
                                itemPositions = itemPositions.toMutableMap().apply {
                                    put(item.route, centerX)
                                }
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onNavigate(item.route) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!isSelected) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.unselectedIcon,
                                contentDescription = item.title,
                                tint = unselectedIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = unselectedTextColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight().padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = item.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = selectedTextColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        
        if (selectedItem != null && animatedCutoutX.value > 0f) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.AbsoluteAlignment.TopLeft
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .graphicsLayer {
                            translationX = animatedCutoutX.value - 30.dp.toPx()
                            translationY = 0f
                        }
                        .shadow(8.dp, CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onNavigate(selectedItem.route) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))
                    )
                    Icon(
                        imageVector = selectedItem.selectedIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer(alpha = 0.99f)
                            .drawWithCache {
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = gradient,
                                        blendMode = BlendMode.SrcAtop
                                    )
                                }
                            },
                        tint = Color.Unspecified
                    )
                }
            }
        }
    }
}

@Composable
fun ModernNavigationRail(
    currentRoute: String,
    items: List<NavItemSpec> = MainNavItems,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
            .width(84.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = AppIcons.DashboardNav,
                            contentDescription = "شیفت‌نگار",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "شیفت‌نگار",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) {
        val activeColor = MaterialTheme.colorScheme.primary
        val inactiveColor = Color(0xFF89918D)
        val effectiveRoute = when (currentRoute) {
            "account_security", "learning_center" -> "settings"
            else -> if (items.any { it.route == currentRoute }) currentRoute else "dashboard"
        }
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEach { item ->
                val isSelected = effectiveRoute == item.route
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onNavigate(item.route) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = activeColor,
                        selectedTextColor = activeColor,
                        indicatorColor = activeColor.copy(alpha = 0.08f),
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor
                    ),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
