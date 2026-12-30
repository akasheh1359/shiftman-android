package com.example.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.MainActivity

class TodayShiftWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = WidgetDataHelper.getTodayWidgetData(context)
        val c = WidgetThemeHelper.getWidgetColors(context)

        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(c.screenBg)
                        .cornerRadius(18.dp)
                        .padding(10.dp)
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        horizontalAlignment = Alignment.End
                    ) {
                        // Header Row: brand label pill + jalali date
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = GlanceModifier
                                    .background(c.primarySoftBg)
                                    .cornerRadius(8.dp)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "\u200Fشیفت امروز",
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(c.primaryAccent),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            Text(
                                text = "\u200F${data.dayOfWeekName} ${data.dateString}",
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(c.textPrimary),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.height(7.dp))

                        // Main Card Content
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(c.cardBg)
                                .cornerRadius(12.dp)
                                .padding(vertical = 7.dp, horizontal = 10.dp)
                        ) {
                            Column(
                                modifier = GlanceModifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "\u200F${data.shiftTitle} ${data.shiftIcon}",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(c.primaryAccent),
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End
                                    )
                                )
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                Text(
                                    text = "\u200F${data.shiftTimeRange}",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(c.textSecondary),
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.End
                                    )
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.height(6.dp))

                        // Footer countdown pill
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(c.cardSubtleBg)
                                .cornerRadius(8.dp)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "\u200F${data.countdownText}",
                                modifier = GlanceModifier.fillMaxWidth(),
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(c.tertiaryAccent),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class TodayShiftWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayShiftWidget()
}

