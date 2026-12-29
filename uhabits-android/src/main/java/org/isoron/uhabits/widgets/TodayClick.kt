package org.isoron.uhabits.widgets

import android.content.Intent
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.models.HabitList

/** What tapping a row of the "Today" widget should do. */
sealed class TodayClick {
    data class Toggle(val habit: Habit) : TodayClick()
    data class EnterValue(val habit: Habit) : TodayClick()
    object Ignore : TodayClick()

    companion object {
        private const val HABIT_ID = "todayHabit"

        /** Carries no date: a tap always acts on the day it happens. */
        fun fillIn(habit: Habit): Intent = Intent().putExtra(HABIT_ID, habit.id)

        internal fun habitId(intent: Intent) = intent.getLongExtra(HABIT_ID, -1)
    }
}

fun resolveTodayClick(intent: Intent, habits: HabitList): TodayClick {
    val habit = habits.getById(TodayClick.habitId(intent))
    return when {
        habit == null || habit.isArchived -> TodayClick.Ignore
        habit.isNumerical -> TodayClick.EnterValue(habit)
        else -> TodayClick.Toggle(habit)
    }
}
