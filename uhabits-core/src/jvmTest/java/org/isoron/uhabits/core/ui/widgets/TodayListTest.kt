package org.isoron.uhabits.core.ui.widgets

import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.MatcherAssert.assertThat
import org.isoron.uhabits.core.BaseUnitTest
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.utils.DateUtils
import org.junit.Test

class TodayListTest : BaseUnitTest() {
    private fun habit(name: String, done: Boolean = false, section: Long? = null): Habit =
        fixtures.createEmptyHabit().apply {
            this.name = name
            sectionId = section
            if (done) originalEntries.add(Entry(DateUtils.getTodayWithOffset(), Entry.YES_MANUAL))
            recompute()
        }

    private fun names(list: TodayList) = list.rows.map { it.name }

    @Test
    fun unfinishedComeFirstKeepingListOrder() {
        val list = buildTodayList(
            listOf(habit("a", done = true), habit("b"), habit("c", done = true), habit("d")),
            sectionId = null,
            hideCompleted = false
        )
        assertThat(names(list), equalTo(listOf("b", "d", "a", "c")))
        assertThat(list.done, equalTo(2))
        assertThat(list.total, equalTo(4))
    }

    @Test
    fun archivedAreExcluded() {
        val list = buildTodayList(
            listOf(habit("a").apply { isArchived = true }, habit("b")),
            sectionId = null,
            hideCompleted = false
        )
        assertThat(names(list), equalTo(listOf("b")))
        assertThat(list.total, equalTo(1))
    }

    @Test
    fun sectionFilterLimitsRowsAndCounts() {
        val list = buildTodayList(
            listOf(habit("a", section = 1L), habit("b", done = true, section = 2L), habit("c")),
            sectionId = 2L,
            hideCompleted = false
        )
        assertThat(names(list), equalTo(listOf("b")))
        assertThat(list.done, equalTo(1))
        assertThat(list.total, equalTo(1))
    }

    @Test
    fun hideCompletedKeepsTotals() {
        val list = buildTodayList(
            listOf(habit("a", done = true), habit("b"), habit("c")),
            sectionId = null,
            hideCompleted = true
        )
        assertThat(names(list), equalTo(listOf("b", "c")))
        assertThat(list.done, equalTo(1))
        assertThat(list.total, equalTo(3))
    }

    @Test
    fun emptyListHasZeroCounts() {
        val list = buildTodayList(emptyList(), sectionId = null, hideCompleted = false)
        assertThat(list, equalTo(TodayList(emptyList(), 0, 0)))
    }
}
