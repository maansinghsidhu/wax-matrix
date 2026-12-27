package com.northfield.waxmatrix.widget

import android.content.Context
import androidx.compose.runtime.Composable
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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.waxmatrix.MainActivity
import com.northfield.waxmatrix.data.local.PreferencesStore
import java.util.Locale

class NowSpinningGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesStore(context).snapshot()
        provideContent {
            GlanceTheme {
                NowSpinningWidgetContent(
                    nowTitle = prefs.nowSpinningTitle,
                    nowMeta = prefs.nowSpinningMeta,
                    crateCount = prefs.crateCount,
                    crateValueUsd = prefs.crateTotalValueUsd,
                )
            }
        }
    }
}

@Composable
private fun NowSpinningWidgetContent(
    nowTitle: String,
    nowMeta: String,
    crateCount: Int,
    crateValueUsd: Double,
) {
    val bg = ColorProvider(Color(0xFF14110F))
    val cream = ColorProvider(Color(0xFFF5EFE6))
    val muted = ColorProvider(Color(0xFFC7BCB0))
    val terracotta = ColorProvider(Color(0xFFF07840))
    val teal = ColorProvider(Color(0xFF5AC2B0))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .cornerRadius(20.dp)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NOW SPINNING · WAXMATRIX",
                style = TextStyle(color = terracotta, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "$crateCount LPs",
                style = TextStyle(color = teal, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = nowTitle,
            maxLines = 1,
            style = TextStyle(color = cream, fontSize = 15.sp, fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = nowMeta,
            maxLines = 1,
            style = TextStyle(color = muted, fontSize = 12.sp),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Text(
            text = "Crate Value: \$${String.format(Locale.US, "%.2f", crateValueUsd)}",
            style = TextStyle(color = teal, fontSize = 13.sp, fontWeight = FontWeight.Bold),
        )
    }
}

class NowSpinningGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NowSpinningGlanceWidget()
}
