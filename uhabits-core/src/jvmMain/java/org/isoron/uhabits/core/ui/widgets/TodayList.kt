package org.isoron.uhabits.core.ui.widgets

import org.isoron.uhabits.core.models.Habit

/** What the "Today" widget shows: its rows and the day's progress. */
data class TodayList(val rows: List<Habit>, val done: Int, val total: Int)

/**
 * Selects the active habits of a section (all habits if [sectionId] is null), with the
 * unfinished ones first and the given order otherwise kept. Hidden completed habits
 * still count towards the progress.
 */
fun buildTodayList(habits: Iterable<Habit>, sectionId: Long?, hideCompleted: Boolean): TodayList {
    val active = habits.filter { !it.isArchived && (sectionId == null || it.sectionId == sectionId) }
    val (done, pending) = active.partition { it.isCompletedToday() }
    val rows = if (hideCompleted) pending else pending + done
    return TodayList(rows, done.size, active.size)
}
