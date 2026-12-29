package org.isoron.uhabits.widgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.common.views.chartEntry
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.utils.DateUtils
import java.text.DecimalFormat
import java.util.concurrent.TimeoutException

class TodayWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = TodayWidgetFactory(
        applicationContext,
        intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
    )
}

class TodayWidgetFactory(
    private val context: Context,
    private val widgetId: Int
) : RemoteViewsService.RemoteViewsFactory {
    private var rows: List<Habit> = emptyList()

    override fun onCreate() {}
    override fun onDestroy() {}

    override fun onDataSetChanged() {
        rows = try {
            (context.applicationContext as HabitsApplication).awaitStartup()
            TodayWidgetProvider.todayList(context, widgetId).rows
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            unavailable(e)
        } catch (e: TimeoutException) {
            unavailable(e)
        } catch (e: IllegalStateException) {
            unavailable(e)
        }
    }

    private fun unavailable(e: Exception): List<Habit> {
        Log.e("TodayWidget", "Habit history is unavailable", e)
        return emptyList()
    }

    override fun getCount() = rows.size

    override fun getViewAt(position: Int): RemoteViews? {
        val habit = rows.getOrNull(position) ?: return null
        val today = habit.computedEntries.get(DateUtils.getTodayWithOffset())
        val entry = today.value
        val value = valueText(habit)
        // A skipped or automatically satisfied day must not look like a manual check, or
        // tapping the row would seem to do nothing.
        val mark = when {
            entry == Entry.SKIP -> "»"
            habit.isCompletedToday() -> "✓"
            else -> "○"
        }
        val automatic = !habit.isNumerical && entry == Entry.YES_AUTO
        val markColor = context.getColor(if (automatic) R.color.white_aa else R.color.white)
        return RemoteViews(context.packageName, R.layout.widget_today_row).apply {
            setTextViewText(R.id.todayRowMark, mark)
            setTextColor(R.id.todayRowMark, markColor)
            setTextViewText(R.id.todayRowName, habit.name)
            setTextViewText(R.id.todayRowValue, value)
            // Without a value the name gets the whole row.
            setViewVisibility(
                R.id.todayRowValue,
                if (value.isEmpty()) View.GONE else View.VISIBLE
            )
            setContentDescription(
                R.id.todayRow,
                listOf(habit.name, value, context.chartEntry(today, habit.isNumerical, habit.unit))
                    .filter { it.isNotEmpty() }
                    .joinToString(", ")
            )
            setOnClickFillInIntent(R.id.todayRow, TodayClick.fillIn(habit))
        }
    }

    private fun valueText(habit: Habit): String {
        if (!habit.isNumerical) return ""
        val raw = habit.computedEntries.get(DateUtils.getTodayWithOffset()).value
        val number = DecimalFormat("0.##")
        val current = number.format(if (raw > 0) raw / 1000.0 else 0.0)
        return "$current/${number.format(habit.targetValue)} ${habit.unit}".trim()
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount() = 1
    override fun getItemId(position: Int) = rows.getOrNull(position)?.id ?: position.toLong()
    override fun hasStableIds() = true
}
