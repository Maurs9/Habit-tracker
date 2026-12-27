/*
 * Copyright (C) 2016-2021 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.widget.RemoteViews
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.models.HabitList
import org.isoron.uhabits.core.models.HabitNotFoundException
import org.isoron.uhabits.core.preferences.Preferences
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.isoron.uhabits.receivers.whenHabitsReady
import org.isoron.uhabits.utils.InterfaceUtils.dpToPixels
import java.util.ArrayList

abstract class BaseWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        whenHabitsReady(context, intent) { super.onReceive(context, intent) }
    }

    private lateinit var habits: HabitList
    lateinit var preferences: Preferences
        private set
    private lateinit var widgetPrefs: WidgetPreferences
    fun getDimensionsFromOptions(
        ctx: Context,
        options: Bundle
    ): WidgetDimensions {
        val maxWidth = dpToPixels(
            ctx,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH).toFloat()
        ).toInt()
        val maxHeight = dpToPixels(
            ctx,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).toFloat()
        ).toInt()
        val minWidth = dpToPixels(
            ctx,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).toFloat()
        ).toInt()
        val minHeight = dpToPixels(
            ctx,
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).toFloat()
        ).toInt()
        return WidgetDimensions(minWidth, maxHeight, maxWidth, minHeight)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        options: Bundle
    ) {
        updateDependencies(context)
        context.setTheme(R.style.WidgetTheme)
        update(context, manager, widgetId, options)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        updateDependencies(context)
        ids.forEach(widgetPrefs::removeWidget)
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        widgetIds: IntArray
    ) {
        updateDependencies(context)
        context.setTheme(R.style.WidgetTheme)
        Thread {
            Looper.prepare()
            for (id in widgetIds) update(context, manager, id)
        }.start()
    }

    private fun getHabitsFromWidgetId(widgetId: Int): List<Habit> {
        val selectedIds = widgetPrefs.getHabitIdsFromWidgetId(widgetId)
        val selectedHabits = ArrayList<Habit>(selectedIds.size)
        val hideCompleted = widgetPrefs.getOptions(widgetId).hideCompleted
        for (id in selectedIds) {
            val h = habits.getById(id) ?: throw HabitNotFoundException()
            if (!hideCompleted || !h.isCompletedToday()) selectedHabits.add(h)
        }
        return selectedHabits
    }

    protected abstract fun buildWidget(context: Context, id: Int, habits: List<Habit>): BaseWidget

    private fun drawErrorWidget(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        e: RuntimeException
    ) {
        val errorView = RemoteViews(context.packageName, R.layout.widget_error)
        if (e is HabitNotFoundException) {
            errorView.setCharSequence(
                R.id.label,
                "setText",
                context.getString(R.string.habit_not_found)
            )
        }
        enableSettings(context, manager, widgetId, errorView, R.id.label)
        manager.updateAppWidget(widgetId, errorView)
    }

    private fun update(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        options: Bundle = manager.getAppWidgetOptions(widgetId)
    ) {
        try {
            val visibleHabits = getHabitsFromWidgetId(widgetId)
            if (visibleHabits.isEmpty() && widgetPrefs.getOptions(widgetId).hideCompleted) {
                val done = RemoteViews(context.packageName, R.layout.widget_error)
                done.setTextViewText(R.id.label, context.getString(R.string.no_habits_left_to_do) + " ⚙")
                enableSettings(context, manager, widgetId, done, R.id.label)
                manager.updateAppWidget(widgetId, done)
                return
            }
            val widget = buildWidget(context, widgetId, visibleHabits)
            widget.setDimensions(getDimensionsFromOptions(context, options))
            updateAppWidget(manager, widget)
        } catch (e: RuntimeException) {
            drawErrorWidget(context, manager, widgetId, e)
            e.printStackTrace()
        }
    }

    private fun updateDependencies(context: Context) {
        val app = context.applicationContext as HabitsApplication
        habits = app.component.habitList
        preferences = app.component.preferences
        widgetPrefs = app.component.widgetPreferences
    }

    companion object {
        private fun enableSettings(
            context: Context,
            manager: AppWidgetManager,
            id: Int,
            views: RemoteViews,
            target: Int = R.id.widgetSettings
        ) {
            val picker = manager.getAppWidgetInfo(id)?.configure ?: return
            if (picker.packageName != context.packageName) return
            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                .setComponent(picker)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            views.setViewVisibility(target, View.VISIBLE)
            views.setOnClickPendingIntent(target, PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_IMMUTABLE))
        }

        fun updateAppWidget(
            manager: AppWidgetManager,
            widget: BaseWidget
        ) {
            val landscape = widget.landscapeRemoteViews
            val portrait = widget.portraitRemoteViews
            enableSettings(widget.context, manager, widget.id, landscape)
            enableSettings(widget.context, manager, widget.id, portrait)
            val views = RemoteViews(landscape, portrait)
            manager.updateAppWidget(widget.id, views)
        }
    }
}
