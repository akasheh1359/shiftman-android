package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.theme.isAppInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.shift.ShiftCategory
import com.example.core.shift.ShiftType
import com.example.ui.theme.AppIcons
import com.example.ui.theme.ShiftHolidayColor

/**
 * 3D Soft-Gradient Palette for Modern Layered Depth Icons.
 */
data class Modern3DPalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val iconColor: Color = Color.White,
    val shadowColor: Color,
    val highlightColor: Color = Color.White.copy(alpha = 0.35f)
)

object Modern3DIcons {
    val Calendar = Modern3DPalette(
        gradientStart = Color(0xFF3B82F6),
        gradientEnd = Color(0xFF1D4ED8),
        shadowColor = Color(0xFF1E40AF).copy(alpha = 0.35f)
    )
    val Cardex = Modern3DPalette(
        gradientStart = Color(0xFF06B6D4),
        gradientEnd = Color(0xFF0E7490),
        shadowColor = Color(0xFF155E75).copy(alpha = 0.35f)
    )
    val ShiftDay = Modern3DPalette(
        gradientStart = Color(0xFFFBBF24),
        gradientEnd = Color(0xFFD97706),
        shadowColor = Color(0xFFB45309).copy(alpha = 0.35f)
    )
    val ShiftEvening = Modern3DPalette(
        gradientStart = Color(0xFFFB923C),
        gradientEnd = Color(0xFFEA580C),
        shadowColor = Color(0xFFC2410C).copy(alpha = 0.35f)
    )
    val ShiftNight = Modern3DPalette(
        gradientStart = Color(0xFF6366F1),
        gradientEnd = Color(0xFF4338CA),
        shadowColor = Color(0xFF3730A3).copy(alpha = 0.35f)
    )
    val ShiftRest = Modern3DPalette(
        gradientStart = Color(0xFF38BDF8),
        gradientEnd = Color(0xFF0284C7),
        shadowColor = Color(0xFF0369A1).copy(alpha = 0.35f)
    )
    val Overtime = Modern3DPalette(
        gradientStart = Color(0xFF10B981),
        gradientEnd = Color(0xFF047857),
        shadowColor = Color(0xFF065F46).copy(alpha = 0.35f)
    )
    val Leave = Modern3DPalette(
        gradientStart = Color(0xFFF97316),
        gradientEnd = Color(0xFFC2410C),
        shadowColor = Color(0xFF9A3412).copy(alpha = 0.35f)
    )
    val RestDay = Modern3DPalette(
        gradientStart = Color(0xFF0EA5E9),
        gradientEnd = Color(0xFF0369A1),
        shadowColor = Color(0xFF075985).copy(alpha = 0.35f)
    )
    val SwapShift = Modern3DPalette(
        gradientStart = Color(0xFFA855F7),
        gradientEnd = Color(0xFF7E22CE),
        shadowColor = Color(0xFF6B21A8).copy(alpha = 0.35f)
    )
    val Note = Modern3DPalette(
        gradientStart = Color(0xFFF59E0B),
        gradientEnd = Color(0xFFB45309),
        shadowColor = Color(0xFF92400E).copy(alpha = 0.35f)
    )
    val Reports = Modern3DPalette(
        gradientStart = Color(0xFF8B5CF6),
        gradientEnd = Color(0xFF6D28D9),
        shadowColor = Color(0xFF5B21B6).copy(alpha = 0.35f)
    )
    val Calculator = Modern3DPalette(
        gradientStart = Color(0xFFF59E0B),
        gradientEnd = Color(0xFFD97706),
        shadowColor = Color(0xFFB45309).copy(alpha = 0.35f)
    )
    val Settings = Modern3DPalette(
        gradientStart = Color(0xFF64748B),
        gradientEnd = Color(0xFF334155),
        shadowColor = Color(0xFF1E293B).copy(alpha = 0.35f)
    )
    val Tasks = Modern3DPalette(
        gradientStart = Color(0xFF6366F1),
        gradientEnd = Color(0xFF4338CA),
        shadowColor = Color(0xFF312E81).copy(alpha = 0.35f)
    )
}

/**
 * Premium 3D Layered Depth Icon.
 * Features rounded forms, subtle gradients, soft ambient shadow, and an elegant inner specular rim.
 */
@Composable
fun Modern3DIcon(
    icon: ImageVector,
    palette: Modern3DPalette,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    shapeRadius: Dp = 14.dp,
    contentDescription: String? = null
) {
    Surface(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(shapeRadius)),
        shape = RoundedCornerShape(shapeRadius),
        shadowElevation = 5.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.gradientStart, palette.gradientEnd),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .drawBehind {
                    // Soft top-inner specular lighting arc
                    drawCircle(
                        color = palette.highlightColor,
                        radius = this.size.width * 0.7f,
                        center = Offset(this.size.width * 0.3f, -this.size.height * 0.1f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.iconColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Returns the corresponding vector icon for a ShiftCategory.
 */
fun getShiftCategoryIcon(category: ShiftCategory): ImageVector {
    return when (category) {
        ShiftCategory.DAY -> AppIcons.ShiftDay
        ShiftCategory.EVENING -> AppIcons.ShiftEvening
        ShiftCategory.NIGHT -> AppIcons.ShiftNight
        ShiftCategory.REST -> AppIcons.ShiftRest
    }
}

/**
 * Modern vector icon composable for Shift Categories.
 */
@Composable
fun ShiftCategoryIcon(
    category: ShiftCategory,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    tint: Color = Color.Unspecified
) {
    val icon = getShiftCategoryIcon(category)
    val defaultTint = when (category) {
        ShiftCategory.DAY -> Color(0xFFF59E0B)
        ShiftCategory.EVENING -> Color(0xFFEA580C)
        ShiftCategory.NIGHT -> Color(0xFF818CF8)
        ShiftCategory.REST -> Color(0xFF38BDF8)
    }
    Icon(
        imageVector = icon,
        contentDescription = category.titleFa,
        tint = if (tint == Color.Unspecified) defaultTint else tint,
        modifier = modifier.size(size)
    )
}

/**
 * High-end, cohesive ShiftTypeBadge with a clean vector icon, soft rounded container,
 * and high-contrast typography. Replaces old emoji strings.
 */
@Composable
fun ShiftTypeBadge(
    shiftType: ShiftType,
    modifier: Modifier = Modifier,
    showIcon: Boolean = true,
    compact: Boolean = false,
    elevation: Dp = 0.dp
) {
    val isRest = shiftType.category == ShiftCategory.REST
    val textColor = if (isRest) Color(0xFF075985) else Color.White
    val iconColor = if (isRest) Color(0xFF0284C7) else Color.White.copy(alpha = 0.95f)

    Surface(
        shape = RoundedCornerShape(if (compact) 8.dp else 12.dp),
        color = shiftType.color,
        shadowElevation = elevation,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 6.dp else 8.dp,
                    vertical = if (compact) 4.dp else 6.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showIcon) {
                Icon(
                    imageVector = getShiftCategoryIcon(shiftType.category),
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                )
                Spacer(modifier = Modifier.width(if (compact) 4.dp else 5.dp))
            }
            Text(
                text = shiftType.title,
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 10.sp else 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Event Types for Calendar actions (Overtime, Leave, Rest, Swap, Note, Holiday)
 */
enum class EventChipType(
    val title: String,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color
) {
    OVERTIME("اضافه کاری", AppIcons.Overtime, Color(0xFFDCFCE7), Color(0xFF166534)),
    LEAVE("مرخصی", AppIcons.Leave, Color(0xFFFFEDD5), Color(0xFFC2410C)),
    REST("استراحت", AppIcons.RestDay, Color(0xFFE0F2FE), Color(0xFF0369A1)),
    SWAP("تعویض شیفت", AppIcons.SwapShift, Color(0xFFF3E8FF), Color(0xFF7E22CE)),
    NOTE("یادداشت", AppIcons.DailyNote, Color(0xFFFEF3C7), Color(0xFFB45309)),
    HOLIDAY("تعطیل رسمی", AppIcons.OfficialHoliday, Color(0xFFFEE2E2), Color(0xFF991B1B)),
    TASKS("وظایف", AppIcons.Tasks, Color(0xFFE0E7FF), Color(0xFF3730A3))
}

/**
 * Modern Event Chip with vector icon, high-contrast readable color palette and rounded container.
 */
@Composable
fun EventChip(
    type: EventChipType,
    text: String = "",
    label: String = text,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 10.sp
) {
    val isDark = isAppInDarkTheme()
    val containerColor = if (isDark) when (type) {
        EventChipType.OVERTIME -> Color(0xFF143825)
        EventChipType.LEAVE -> Color(0xFF3B2314)
        EventChipType.REST -> Color(0xFF0C2E42)
        EventChipType.SWAP -> Color(0xFF2C1A42)
        EventChipType.NOTE -> Color(0xFF382E12)
        EventChipType.HOLIDAY -> Color(0xFF401818)
        EventChipType.TASKS -> Color(0xFF1E2548)
    } else type.containerColor

    val contentColor = if (isDark) when (type) {
        EventChipType.OVERTIME -> Color(0xFF86EFAC)
        EventChipType.LEAVE -> Color(0xFFFDBA74)
        EventChipType.REST -> Color(0xFF7DD3FC)
        EventChipType.SWAP -> Color(0xFFD8B4FE)
        EventChipType.NOTE -> Color(0xFFFDE047)
        EventChipType.HOLIDAY -> Color(0xFFFCA5A5)
        EventChipType.TASKS -> Color(0xFFA5B4FC)
    } else type.contentColor

    val displayText = if (label.isNotBlank()) label else if (text.isNotBlank()) text else type.title
    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = containerColor,
            shape = RoundedCornerShape(6.dp),
            modifier = modifier
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = type.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = displayText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    } else {
        Surface(
            color = containerColor,
            shape = RoundedCornerShape(6.dp),
            modifier = modifier
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = type.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = displayText,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Reusable Section Header with colorful icon container, title, and optional subtitle.
 */
@Composable
fun ModernSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            if (action != null) {
                action()
            }
        }
    }
}
