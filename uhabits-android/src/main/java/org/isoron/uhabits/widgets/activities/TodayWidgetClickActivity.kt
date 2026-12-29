package org.isoron.uhabits.widgets.activities

import android.os.Bundle
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.activities.HabitsActivity
import org.isoron.uhabits.core.utils.DateUtils
import org.isoron.uhabits.widgets.TodayClick
import org.isoron.uhabits.widgets.resolveTodayClick

/**
 * Shows nothing. A widget list has a single click template, while its rows need either a
 * broadcast or an activity; this dispatches to the right one.
 */
class TodayWidgetClickActivity : HabitsActivity() {
    override val showsStartupPanel = false

    override fun onCreateReady(savedInstanceState: Bundle?) {
        val component = (application as HabitsApplication).component
        val today = DateUtils.getTodayWithOffset()
        val factory = component.pendingIntentFactory
        when (val click = resolveTodayClick(intent, component.habitList)) {
            is TodayClick.Toggle -> factory.toggleCheckmark(click.habit, today.unixTime).send()
            is TodayClick.EnterValue -> factory.showNumberPickerFromWidget(click.habit, today).send()
            // The row is out of date.
            TodayClick.Ignore -> component.widgetUpdater.updateWidgets()
        }
        finish()
    }
}
