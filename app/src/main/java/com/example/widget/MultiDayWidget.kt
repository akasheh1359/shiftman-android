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

class MultiDayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val items = WidgetDataHelper.getMultiDayWidgetData(context)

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
                            text = "\u200Fبرنامه چند روز آینده 📅",
                            modifier = GlanceModifier.fillMaxWidth(),
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(Color.White),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                        )

                        Spacer(modifier = GlanceModifier.height(6.dp))

                        Column(
                            modifier = GlanceModifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            items.take(5).forEach { item ->
                                Row(
                                    modifier = GlanceModifier
                                        .fillMaxWidth()
                                        .background(if (item.isWorkDay) Color(0xFF1E293B) else Color(0xFF020617))
                                        .cornerRadius(6.dp)
                                        .padding(vertical = 3.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Left side: Shift title and icon
                                    Text(
                                        text = "\u200F${item.shiftTitle} ${item.shiftIcon}",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(
                                                if (item.isWorkDay) Color(0xFF38BDF8) else Color(0xFF4ADE80)
                                            ),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Start
                                        )
                                    )
                                    Spacer(modifier = GlanceModifier.defaultWeight())
                                    // Right side: Day label
                                    Text(
                                        text = "\u200F${item.dayLabel}",
                                        style = TextStyle(
                                            color = androidx.glance.unit.ColorProvider(Color(0xFF94A3B8)),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End
                                        )
                                    )
                                }
                                Spacer(modifier = GlanceModifier.height(3.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

class MultiDayWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MultiDayWidget()
}

