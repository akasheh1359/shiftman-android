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

class SalaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = WidgetDataHelper.getSalaryWidgetData(context)
        val c = WidgetThemeHelper.getWidgetColors(context)

        provideContent {
            GlanceTheme {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(c.heroStart)
                        .cornerRadius(18.dp)
                        .padding(10.dp)
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxSize(),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "\u200Fبرآورد حقوق ${data.monthName}",
                            modifier = GlanceModifier.fillMaxWidth(),
                            style = TextStyle(
                                color = androidx.glance.unit.ColorProvider(c.onHero),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End
                            )
                        )

                        Spacer(modifier = GlanceModifier.height(6.dp))

                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .background(c.cardBg)
                                .cornerRadius(12.dp)
                                .padding(vertical = 8.dp, horizontal = 10.dp)
                        ) {
                            Column(
                                modifier = GlanceModifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "\u200F${data.estimatedSalaryFormatted}",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(c.primaryAccent),
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.End
                                    )
                                )
                                Spacer(modifier = GlanceModifier.height(3.dp))
                                Text(
                                    text = "\u200Fکارکرد: ${data.workDaysCount} روز  •  اضافه‌کاری: ${data.overtimeHours} س",
                                    modifier = GlanceModifier.fillMaxWidth(),
                                    style = TextStyle(
                                        color = androidx.glance.unit.ColorProvider(c.textSecondary),
                                        fontSize = 10.5.sp,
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

class SalaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SalaryWidget()
}

