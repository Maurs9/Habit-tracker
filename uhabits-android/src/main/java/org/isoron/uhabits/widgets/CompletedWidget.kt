package org.isoron.uhabits.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.View
import android.widget.TextView
import org.isoron.uhabits.R
import org.isoron.uhabits.widgets.views.HabitWidgetView

class CompletedWidget(
    context: Context,
    private val manager: AppWidgetManager,
    widgetId: Int,
    stacked: Boolean = false,
    private val messageRes: Int = R.string.no_habits_left_to_do
) : BaseWidget(context, widgetId, stacked) {
    override val defaultHeight: Int = 125
    override val defaultWidth: Int = 125

    override fun getOnClickPendingIntent(context: Context): PendingIntent? =
        BaseWidgetProvider.createSettingsPendingIntent(context, manager, id)

    override fun refreshData(widgetView: View) {
        val view = widgetView as CompletedWidgetView
        view.setBackgroundAlpha(preferedBackgroundAlpha)
        if (preferedBackgroundAlpha >= 255) view.setShadowAlpha(0x4f)
        val message = context.getString(messageRes)
        view.setMessage(message)
        view.contentDescription = "$message. ${context.getString(R.string.settings)}"
    }

    override fun buildView(): View = CompletedWidgetView(context)
}

class CompletedWidgetView(context: Context?) : HabitWidgetView(context) {
    private val label: TextView = findViewById(R.id.label)

    override val innerLayoutId: Int
        get() = R.layout.widget_completed

    fun setMessage(message: CharSequence) {
        label.text = message
    }
}
