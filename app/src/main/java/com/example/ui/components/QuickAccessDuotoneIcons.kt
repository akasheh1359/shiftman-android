package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Handcrafted uniform duotone outline icons for the Home screen Quick Access dock.
 * - Zero surrounding boxes, frames, or circular backgrounds.
 * - Cohesive rounded stroke weight and translucent duotone interior accent.
 * - Theme-adaptive readability across all 7 light & dark themes.
 */
@Composable
fun QuickAccessDuotoneIcon(
    id: String,
    accentColor: Color,
    isDark: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 25.dp
) {
    val fillAlpha = if (isDark) 0.24f else 0.16f
    val softFill = accentColor.copy(alpha = fillAlpha)
    val crispStroke = accentColor

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription }
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.078f
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (id) {
            "leave" -> {
                // Calendar outline with subtle minus dash (مرخصی)
                val top = h * 0.23f
                val calH = h * 0.65f
                drawRoundRect(
                    color = softFill,
                    topLeft = Offset(w * 0.13f, top),
                    size = Size(w * 0.74f, calH),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = Fill
                )
                drawRoundRect(
                    color = crispStroke,
                    topLeft = Offset(w * 0.13f, top),
                    size = Size(w * 0.74f, calH),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke
                )
                // Header divider line
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.15f, h * 0.42f),
                    end = Offset(w * 0.85f, h * 0.42f),
                    strokeWidth = strokeWidth * 0.88f,
                    cap = StrokeCap.Round
                )
                // Top binding rings
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.34f, h * 0.12f),
                    end = Offset(w * 0.34f, h * 0.29f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.66f, h * 0.12f),
                    end = Offset(w * 0.66f, h * 0.29f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                // Bold leave dash
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.36f, h * 0.64f),
                    end = Offset(w * 0.64f, h * 0.64f),
                    strokeWidth = strokeWidth * 1.1f,
                    cap = StrokeCap.Round
                )
            }

            "overtime" -> {
                // Clock with crisp plus accent (اضافه‌کاری)
                val center = Offset(w * 0.45f, h * 0.53f)
                val radius = w * 0.33f
                drawCircle(color = softFill, radius = radius, center = center)
                drawCircle(color = crispStroke, radius = radius, center = center, style = stroke)
                // Hands
                drawLine(
                    color = crispStroke,
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.54f),
                    strokeWidth = strokeWidth * 0.95f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = center,
                    end = Offset(center.x + radius * 0.40f, center.y + radius * 0.20f),
                    strokeWidth = strokeWidth * 0.95f,
                    cap = StrokeCap.Round
                )
                // Duotone solid plus badge
                val px = w * 0.78f
                val py = h * 0.23f
                val arm = w * 0.11f
                drawCircle(color = softFill, radius = w * 0.16f, center = Offset(px, py))
                drawLine(
                    color = crispStroke,
                    start = Offset(px - arm, py),
                    end = Offset(px + arm, py),
                    strokeWidth = strokeWidth * 1.05f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(px, py - arm),
                    end = Offset(px, py + arm),
                    strokeWidth = strokeWidth * 1.05f,
                    cap = StrokeCap.Round
                )
            }

            "rest" -> {
                // Crescent moon + tiny star (استراحت)
                val moonPath = Path().apply {
                    moveTo(w * 0.58f, h * 0.15f)
                    cubicTo(w * 0.32f, h * 0.16f, w * 0.14f, h * 0.37f, w * 0.18f, h * 0.62f)
                    cubicTo(w * 0.22f, h * 0.84f, w * 0.45f, h * 0.94f, w * 0.67f, h * 0.85f)
                    cubicTo(w * 0.75f, h * 0.82f, w * 0.81f, h * 0.76f, w * 0.84f, h * 0.70f)
                    cubicTo(w * 0.61f, h * 0.74f, w * 0.41f, h * 0.57f, w * 0.43f, h * 0.34f)
                    cubicTo(w * 0.44f, h * 0.26f, w * 0.50f, h * 0.19f, w * 0.58f, h * 0.15f)
                    close()
                }
                drawPath(moonPath, color = softFill, style = Fill)
                drawPath(moonPath, color = crispStroke, style = stroke)
                // Small sparkle dot/star
                val sx = w * 0.74f
                val sy = h * 0.27f
                drawLine(
                    color = crispStroke,
                    start = Offset(sx - w * 0.08f, sy),
                    end = Offset(sx + w * 0.08f, sy),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(sx, sy - h * 0.08f),
                    end = Offset(sx, sy + h * 0.08f),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
            }

            "swap" -> {
                // Soft circle + opposing horizontal swap arrows (تعویض شیفت)
                drawCircle(
                    color = softFill,
                    radius = w * 0.39f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                // Top arrow (right-pointing)
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.24f, h * 0.36f),
                    end = Offset(w * 0.74f, h * 0.36f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                val topHead = Path().apply {
                    moveTo(w * 0.60f, h * 0.22f)
                    lineTo(w * 0.75f, h * 0.36f)
                    lineTo(w * 0.60f, h * 0.50f)
                }
                drawPath(topHead, color = crispStroke, style = stroke)
                // Bottom arrow (left-pointing)
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.76f, h * 0.65f),
                    end = Offset(w * 0.26f, h * 0.65f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                val botHead = Path().apply {
                    moveTo(w * 0.40f, h * 0.52f)
                    lineTo(w * 0.25f, h * 0.65f)
                    lineTo(w * 0.40f, h * 0.79f)
                }
                drawPath(botHead, color = crispStroke, style = stroke)
            }

            "note" -> {
                // Note card with lines & subtle pencil accent (یادداشت)
                drawRoundRect(
                    color = softFill,
                    topLeft = Offset(w * 0.16f, h * 0.15f),
                    size = Size(w * 0.60f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = Fill
                )
                drawRoundRect(
                    color = crispStroke,
                    topLeft = Offset(w * 0.16f, h * 0.15f),
                    size = Size(w * 0.60f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.29f, h * 0.34f),
                    end = Offset(w * 0.60f, h * 0.34f),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.29f, h * 0.50f),
                    end = Offset(w * 0.52f, h * 0.50f),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.29f, h * 0.66f),
                    end = Offset(w * 0.44f, h * 0.66f),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
                // Diagonal pen accent
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.57f, h * 0.72f),
                    end = Offset(w * 0.84f, h * 0.44f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = crispStroke, radius = strokeWidth * 0.62f, center = Offset(w * 0.54f, h * 0.75f))
            }

            "reports" -> {
                // Bar chart report sheet (گزارش کارکرد)
                drawRoundRect(
                    color = softFill,
                    topLeft = Offset(w * 0.16f, h * 0.14f),
                    size = Size(w * 0.68f, h * 0.74f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = Fill
                )
                drawRoundRect(
                    color = crispStroke,
                    topLeft = Offset(w * 0.16f, h * 0.14f),
                    size = Size(w * 0.68f, h * 0.74f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = stroke
                )
                // 3 neat mini bars
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.34f, h * 0.71f),
                    end = Offset(w * 0.34f, h * 0.54f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.50f, h * 0.71f),
                    end = Offset(w * 0.50f, h * 0.36f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.66f, h * 0.71f),
                    end = Offset(w * 0.66f, h * 0.46f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
            }

            "tasks" -> {
                // Rounded check badge + task line (مدیریت کارها)
                drawRoundRect(
                    color = softFill,
                    topLeft = Offset(w * 0.14f, h * 0.16f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = Fill
                )
                drawRoundRect(
                    color = crispStroke,
                    topLeft = Offset(w * 0.14f, h * 0.16f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = stroke
                )
                val checkPath = Path().apply {
                    moveTo(w * 0.28f, h * 0.44f)
                    lineTo(w * 0.38f, h * 0.54f)
                    lineTo(w * 0.53f, h * 0.36f)
                }
                drawPath(checkPath, color = crispStroke, style = stroke)
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.58f, h * 0.45f),
                    end = Offset(w * 0.72f, h * 0.45f),
                    strokeWidth = strokeWidth * 0.9f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.30f, h * 0.67f),
                    end = Offset(w * 0.70f, h * 0.67f),
                    strokeWidth = strokeWidth * 0.9f,
                    cap = StrokeCap.Round
                )
            }

            "pattern" -> {
                // 2x2 shift pattern dots/tiles with duotone accent (الگوی شیفت)
                val s = w * 0.27f
                val r = CornerRadius(w * 0.08f, w * 0.08f)
                val positions = listOf(
                    Offset(w * 0.17f, h * 0.17f),
                    Offset(w * 0.56f, h * 0.17f),
                    Offset(w * 0.17f, h * 0.56f),
                    Offset(w * 0.56f, h * 0.56f)
                )
                positions.forEachIndexed { idx, pos ->
                    val isSolid = idx == 0 || idx == 3
                    drawRoundRect(
                        color = if (isSolid) crispStroke.copy(alpha = if (isDark) 0.40f else 0.28f) else softFill,
                        topLeft = pos,
                        size = Size(s, s),
                        cornerRadius = r,
                        style = Fill
                    )
                    drawRoundRect(
                        color = crispStroke,
                        topLeft = pos,
                        size = Size(s, s),
                        cornerRadius = r,
                        style = stroke
                    )
                }
            }

            "backup" -> {
                // Soft cloud outline with crisp vertical sync arrow (پشتیبان‌گیری)
                val cloudPath = Path().apply {
                    moveTo(w * 0.27f, h * 0.74f)
                    lineTo(w * 0.74f, h * 0.74f)
                    cubicTo(w * 0.87f, h * 0.74f, w * 0.90f, h * 0.54f, w * 0.76f, h * 0.50f)
                    cubicTo(w * 0.76f, h * 0.30f, w * 0.54f, h * 0.20f, w * 0.40f, h * 0.33f)
                    cubicTo(w * 0.32f, h * 0.31f, w * 0.23f, h * 0.38f, w * 0.24f, h * 0.49f)
                    cubicTo(w * 0.11f, h * 0.52f, w * 0.12f, h * 0.74f, w * 0.27f, h * 0.74f)
                    close()
                }
                drawPath(cloudPath, color = softFill, style = Fill)
                drawPath(cloudPath, color = crispStroke, style = stroke)
                // Crisp upward arrow inside cloud
                drawLine(
                    color = crispStroke,
                    start = Offset(w * 0.50f, h * 0.65f),
                    end = Offset(w * 0.50f, h * 0.44f),
                    strokeWidth = strokeWidth * 0.95f,
                    cap = StrokeCap.Round
                )
                val arrowHead = Path().apply {
                    moveTo(w * 0.39f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.43f)
                    lineTo(w * 0.61f, h * 0.54f)
                }
                drawPath(arrowHead, color = crispStroke, style = stroke)
            }

            else -> {
                drawCircle(color = softFill, radius = w * 0.36f)
                drawCircle(color = crispStroke, radius = w * 0.36f, style = stroke)
            }
        }
    }
}
