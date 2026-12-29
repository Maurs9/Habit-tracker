package org.isoron.uhabits.widgets

import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import org.isoron.uhabits.BaseAndroidTest
import org.isoron.uhabits.R
import org.isoron.uhabits.core.models.Entry
import org.isoron.uhabits.core.models.Habit
import org.isoron.uhabits.core.models.HabitType
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.isoron.uhabits.core.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@MediumTest
class TodayWidgetTest : BaseAndroidTest() {
    private fun habit(name: String, done: Boolean = false, numerical: Boolean = false): Habit {
        val habit = modelFactory.buildHabit()
        habit.name = name
        if (numerical) {
            habit.type = HabitType.NUMERICAL
            habit.targetValue = 8.0
        }
        habitList.add(habit)
        if (done) habit.originalEntries.add(Entry(DateUtils.getTodayWithOffset(), Entry.YES_MANUAL))
        habit.recompute()
        return habit
    }

    private fun clear() = habitList.toList().forEach(habitList::remove)

    private fun apply(views: RemoteViews): View =
        views.apply(targetContext, FrameLayout(targetContext))

    private fun View.text(id: Int) = findViewById<TextView>(id).text.toString()

    @Test
    fun headerShowsDoneOverTotal() {
        clear()
        habit("a", done = true)
        habit("b")
        val view = apply(TodayWidgetProvider.buildViews(targetContext, 1))
        assertEquals("1/2", view.text(R.id.todayCount))
    }

    @Test
    fun rowsFollowTodayListOrder() {
        clear()
        habit("a", done = true)
        habit("b")
        val factory = TodayWidgetFactory(targetContext, 1).apply { onDataSetChanged() }
        val rows = (0 until factory.count).map { apply(factory.getViewAt(it)!!) }
        assertEquals(listOf("b", "a"), rows.map { it.text(R.id.todayRowName) })
        assertEquals(listOf("○", "✓"), rows.map { it.text(R.id.todayRowMark) })
    }

    @Test
    fun hidingTheSettingsButtonAlsoHidesAShownOne() {
        val view = apply(TodayWidgetProvider.buildViews(targetContext, 1))
        view.findViewById<View>(R.id.widgetSettings).visibility = View.VISIBLE
        appComponent.widgetPreferences.setOptions(1, WidgetPreferences.Options(showSettings = false))
        // Launchers reapply an update onto the views they already have.
        TodayWidgetProvider.buildViews(targetContext, 1).reapply(targetContext, view)
        assertEquals(View.GONE, view.findViewById<View>(R.id.widgetSettings).visibility)
    }

    @Test
    fun skippedDaysDoNotLookChecked() {
        clear()
        val skipped = habit("a")
        skipped.originalEntries.add(Entry(DateUtils.getTodayWithOffset(), Entry.SKIP))
        skipped.recompute()
        val factory = TodayWidgetFactory(targetContext, 1).apply { onDataSetChanged() }
        assertEquals("»", apply(factory.getViewAt(0)!!).text(R.id.todayRowMark))
    }

    @Test
    fun longValueLeavesRoomForTheName() {
        clear()
        habit("Steps", numerical = true).apply {
            targetValue = 100000.0
            unit = "steps walked outside"
        }
        val factory = TodayWidgetFactory(targetContext, 1).apply { onDataSetChanged() }
        val row = apply(factory.getViewAt(0)!!)
        val width = 180 // the narrowest widget, without its padding
        row.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        row.layout(0, 0, width, row.measuredHeight)
        val name = row.findViewById<View>(R.id.todayRowName)
        assertTrue("name is ${name.width}px wide", name.width >= 60)
    }

    @Test
    fun emptyListShowsMessage() {
        clear()
        val view = apply(TodayWidgetProvider.buildViews(targetContext, 1))
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.todayEmpty).visibility)
        assertEquals("0/0", view.text(R.id.todayCount))
    }

    @Test
    fun booleanRowTogglesAndNumericalRowAsksForValue() {
        clear()
        val yesNo = habit("a")
        val numeric = habit("b", numerical = true)
        assertEquals(TodayClick.Toggle(yesNo), resolveTodayClick(TodayClick.fillIn(yesNo), habitList))
        assertEquals(
            TodayClick.EnterValue(numeric),
            resolveTodayClick(TodayClick.fillIn(numeric), habitList)
        )
    }

    @Test
    fun rowClickCarriesNoDateSoItAlwaysActsOnToday() {
        clear()
        assertEquals(false, TodayClick.fillIn(habit("a")).hasExtra("timestamp"))
    }

    @Test
    fun deletedOrArchivedHabitClickDoesNothing() {
        clear()
        val gone = habit("a")
        val archived = habit("b")
        val goneClick = TodayClick.fillIn(gone)
        habitList.remove(gone)
        archived.isArchived = true
        assertEquals(TodayClick.Ignore, resolveTodayClick(goneClick, habitList))
        assertEquals(TodayClick.Ignore, resolveTodayClick(TodayClick.fillIn(archived), habitList))
    }
}
