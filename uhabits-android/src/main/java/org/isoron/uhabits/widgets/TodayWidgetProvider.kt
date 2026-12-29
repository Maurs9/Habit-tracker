package org.isoron.uhabits.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.RemoteViews
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.habits.list.ListHabitsActivity
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.isoron.uhabits.core.ui.widgets.TodayList
import org.isoron.uhabits.core.ui.widgets.buildTodayList
import org.isoron.uhabits.receivers.whenHabitsReady
import org.isoron.uhabits.utils.StyledResources
import org.isoron.uhabits.widgets.activities.TodayWidgetClickActivity

class TodayWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        whenHabitsReady(context, intent) { super.onReceive(context, intent) }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, widgetIds: IntArray) {
        widgetIds.forEach { render(context, manager, it) }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        val app = context.applicationContext as HabitsApplication
        ids.forEach(app.component.widgetPreferences::removeWidget)
    }

    companion object {
        fun render(context: Context, manager: AppWidgetManager, widgetId: Int) {
            manager.updateAppWidget(widgetId, buildViews(context, widgetId))
            manager.notifyAppWidgetViewDataChanged(widgetId, R.id.todayList)
        }

        /** The rows a widget currently shows, after its section and hiding options. */
        internal fun todayList(context: Context, widgetId: Int): TodayList {
            val component = (context.applicationContext as HabitsApplication).component
            val prefs = component.widgetPreferences
            val sectionId = prefs.getSectionId(widgetId)
                ?.takeIf { component.sectionList.getById(it) != null }
            return buildTodayList(
                component.habitList,
                sectionId,
                prefs.getOptions(widgetId).hideCompleted
            )
        }

        internal fun buildViews(context: Context, widgetId: Int): RemoteViews {
            val component = (context.applicationContext as HabitsApplication).component
            val options: WidgetPreferences.Options = component.widgetPreferences.getOptions(widgetId)
            val list = todayList(context, widgetId)
            val views = RemoteViews(context.packageName, R.layout.widget_today)

            val themed = ContextThemeWrapper(context, R.style.WidgetTheme)
            val color = if (options.pureBlack) {
                Color.BLACK
            } else {
                StyledResources(themed).getColor(R.attr.cardBgColor)
            }
            views.setImageViewResource(
                R.id.todayBackground,
                if (options.rounded) R.drawable.widget_today_rounded else R.drawable.widget_today_square
            )
            views.setInt(R.id.todayBackground, "setColorFilter", color)
            views.setInt(
                R.id.todayBackground,
                "setImageAlpha",
                if (options.opacity >= 0) options.opacity else component.preferences.widgetOpacity
            )

            views.setTextViewText(R.id.todayCount, "${list.done}/${list.total}")
            val emptyText = if (list.total == 0) R.string.no_habits else R.string.no_habits_left_to_do
            views.setTextViewText(R.id.todayEmpty, context.getString(emptyText))
            views.setViewVisibility(
                R.id.todayEmpty,
                if (list.rows.isEmpty()) View.VISIBLE else View.GONE
            )

            views.setOnClickPendingIntent(
                R.id.todayHeader,
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, ListHabitsActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )

            val adapter = Intent(context, TodayWidgetService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                // Makes the intent unique, so that widgets do not share one factory.
                .setData(Uri.parse("content://org.isoron.uhabits/today/$widgetId"))
            @Suppress("DEPRECATION")
            views.setRemoteAdapter(R.id.todayList, adapter)

            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags = flags or PendingIntent.FLAG_MUTABLE
            views.setPendingIntentTemplate(
                R.id.todayList,
                PendingIntent.getActivity(
                    context,
                    widgetId,
                    Intent(context, TodayWidgetClickActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    flags
                )
            )

            val settings = if (options.showSettings) {
                BaseWidgetProvider.createSettingsPendingIntent(
                    context,
                    AppWidgetManager.getInstance(context),
                    widgetId
                )
            } else {
                null
            }
            // Set both ways: an update is applied onto the views already on screen.
            views.setViewVisibility(
                R.id.widgetSettings,
                if (settings != null) View.VISIBLE else View.GONE
            )
            if (settings != null) views.setOnClickPendingIntent(R.id.widgetSettings, settings)
            return views
        }

        fun widgetIds(context: Context): IntArray = AppWidgetManager.getInstance(context)
            .getAppWidgetIds(ComponentName(context, TodayWidgetProvider::class.java))
    }
}
