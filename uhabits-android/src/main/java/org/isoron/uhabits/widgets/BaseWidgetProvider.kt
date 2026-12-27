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
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.RemoteViews
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.models.HabitList
import org.isoron.uhabits.core.models.HabitNotFoundException
import org.isoron.uhabits.core.preferences.Preferences
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.isoron.uhabits.receivers.whenHabitsReadyAsync
import org.isoron.uhabits.utils.InterfaceUtils.dpToPixels
import java.util.ArrayList
import java.util.concurrent.Executors

abstract class BaseWidgetProvider : AppWidgetProvider() {
    private var pendingFinish: (() -> Unit)? = null

    override fun onReceive(context: Context, intent: Intent) {
        whenHabitsReadyAsync(context, intent) { finish ->
            pendingFinish = finish
            try {
                super.onReceive(context, intent)
            } finally {
                val remaining = pendingFinish
                pendingFinish = null
                remaining?.invoke()
            }
        }
    }

    private fun takePendingFinish(): (() -> Unit)? {
        val finish = pendingFinish
        pendingFinish = null
        return finish
    }

    private lateinit var habits: HabitList
    lateinit var preferences: Preferences
        private set
    private lateinit var widgetPrefs: WidgetPreferences

    protected open fun isHabitEligible(habit: Habit): Boolean = !habit.isArchived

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
        val themedContext = ContextThemeWrapper(context, R.style.WidgetTheme)
        val finish = takePendingFinish()
        runOnWidgetWorker(finish) {
            update(themedContext, manager, widgetId, options)
        }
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
        val themedContext = ContextThemeWrapper(context, R.style.WidgetTheme)
        val finish = takePendingFinish()
        runOnWidgetWorker(finish) {
            for (id in widgetIds) update(themedContext, manager, id)
        }
    }

    private fun resolveWidgetHabitIds(widgetId: Int): LongArray {
        val saved = widgetPrefs.getHabitIdsFromWidgetId(widgetId)
        if (saved.isNotEmpty()) return saved
        val defaultId = pickDefaultHabitId(habits, ::isHabitEligible) ?: return longArrayOf()
        return longArrayOf(defaultId).also { widgetPrefs.addWidget(widgetId, it) }
    }

    private fun getHabitsFromIds(selectedIds: LongArray, hideCompleted: Boolean): List<Habit> {
        val selectedHabits = ArrayList<Habit>(selectedIds.size)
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
        enableSettings(context, manager, widgetId, errorView, R.id.widgetErrorRoot)
        manager.updateAppWidget(widgetId, errorView)
    }

    private fun update(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        options: Bundle = manager.getAppWidgetOptions(widgetId)
    ) {
        try {
            val widgetOptions = widgetPrefs.getOptions(widgetId)
            val selectedIds = resolveWidgetHabitIds(widgetId)
            val widget = if (selectedIds.isEmpty()) {
                CompletedWidget(
                    context,
                    manager,
                    widgetId,
                    stacked = false,
                    messageRes = R.string.widget_tap_to_configure
                )
            } else {
                val visibleHabits = getHabitsFromIds(selectedIds, widgetOptions.hideCompleted)
                if (visibleHabits.isEmpty() && widgetOptions.hideCompleted) {
                    CompletedWidget(
                        context,
                        manager,
                        widgetId,
                        stacked = selectedIds.size > 1,
                        messageRes = R.string.no_habits_left_to_do
                    )
                } else {
                    buildWidget(context, widgetId, visibleHabits)
                }
            }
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
        private val widgetExecutor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "widget-renderer").apply { isDaemon = true }
        }

        private fun runOnWidgetWorker(finish: (() -> Unit)?, block: () -> Unit) {
            widgetExecutor.execute {
                try {
                    if (Looper.myLooper() == null) Looper.prepare()
                    block()
                } finally {
                    finish?.invoke()
                }
            }
        }

        internal fun pickDefaultHabitId(
            habits: Iterable<Habit>,
            isEligible: (Habit) -> Boolean
        ): Long? = habits.firstOrNull { isEligible(it) && it.id != null }?.id

        internal fun createSettingsIntent(
            context: Context,
            manager: AppWidgetManager,
            id: Int
        ): Intent? {
            val picker = manager.getAppWidgetInfo(id)?.configure ?: return null
            if (picker.packageName != context.packageName) return null
            return Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                .setComponent(picker)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        internal fun createSettingsPendingIntent(
            context: Context,
            manager: AppWidgetManager,
            id: Int
        ): PendingIntent? {
            val intent = createSettingsIntent(context, manager, id) ?: return null
            return PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun enableSettings(
            context: Context,
            manager: AppWidgetManager,
            id: Int,
            views: RemoteViews,
            target: Int = R.id.widgetSettings
        ) {
            val pendingIntent = createSettingsPendingIntent(context, manager, id) ?: return
            views.setViewVisibility(target, View.VISIBLE)
            views.setOnClickPendingIntent(target, pendingIntent)
        }

        fun updateAppWidget(
            manager: AppWidgetManager,
            widget: BaseWidget
        ) {
            val showSettings = (widget.context.applicationContext as HabitsApplication)
                .component.widgetPreferences.getOptions(widget.id).showSettings
            if (widget is StackWidget) {
                val views = widget.portraitRemoteViews
                if (showSettings) enableSettings(widget.context, manager, widget.id, views)
                manager.updateAppWidget(widget.id, views)
                widget.notifyDataChanged(manager)
                return
            }
            val landscape = widget.landscapeRemoteViews
            val portrait = widget.portraitRemoteViews
            if (showSettings) {
                enableSettings(widget.context, manager, widget.id, landscape)
                enableSettings(widget.context, manager, widget.id, portrait)
            }
            val views = RemoteViews(landscape, portrait)
            manager.updateAppWidget(widget.id, views)
        }
    }
}
