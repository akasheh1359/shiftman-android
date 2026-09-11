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

class CalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = WidgetDataHelper.getCalendarWidgetData(context)

        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF0F172A))
                        .cornerRadius(16.dp)
                        .padding(10.dp)
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "\u200F${data.jalaliDateString} 📅",
                            modifier = GlanceModifier.fillMaxWidth(),
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(Color.White),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                        )

                        if (!data.holidayTitle.isNullOrEmpty()) {
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = "\u200F${data.holidayTitle} 🎉",
                                modifier = GlanceModifier.fillMaxWidth(),
                                style = TextStyle(
                                    color = androidx.glance.unit.ColorProvider(Color(0xFFF43F5E)),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.height(4.dp))

                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(Color(0xFF1E293B))
                                .cornerRadius(12.dp)
                                .padding(vertical = 6.dp, horizontal = 10.dp)
                        ) {
                            Column(
                                modifier = GlanceModifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "\u200Fامروز: ${data.todayShiftTitle} ${data.todayShiftIcon}",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(Color(0xFF38BDF8)),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End
                                    )
                                )
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                Text(
                                    text = "\u200Fفردا: ${data.tomorrowShiftTitle} ${data.tomorrowShiftIcon}",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(Color(0xFFCBD5E1)),
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.End
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class CalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarWidget()
}

