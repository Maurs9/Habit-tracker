package org.isoron.uhabits.widgets.activities

import android.app.Activity
import android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID
import android.content.Intent
import android.widget.Button
import android.widget.CheckBox
import android.widget.Spinner
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import org.isoron.uhabits.BaseAndroidTest
import org.isoron.uhabits.R
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@MediumTest
class TodayWidgetConfigActivityTest : BaseAndroidTest() {
    private val widgetId = 4242

    private fun open(): ActivityScenario<TodayWidgetConfigActivity> =
        ActivityScenario.launchActivityForResult(
            Intent(targetContext, TodayWidgetConfigActivity::class.java)
                .putExtra(EXTRA_APPWIDGET_ID, widgetId)
        )

    @Test
    fun savingStoresSectionAndOptions() {
        appComponent.sectionList.add("Morning")
        val evening = appComponent.sectionList.add("Evening")
        open().use { scenario ->
            scenario.onActivity {
                it.findViewById<Spinner>(R.id.todaySection).setSelection(2)
            }
            sleep(300)
            scenario.onActivity {
                it.findViewById<CheckBox>(R.id.hideCompleted).isChecked = true
                it.findViewById<CheckBox>(R.id.pureBlack).isChecked = true
                it.findViewById<Button>(R.id.buttonSave).performClick()
            }
            assertEquals(Activity.RESULT_OK, scenario.result.resultCode)
        }
        val prefs = appComponent.widgetPreferences
        assertEquals(evening.id, prefs.getSectionId(widgetId))
        assertEquals(
            WidgetPreferences.Options(hideCompleted = true, pureBlack = true),
            prefs.getOptions(widgetId)
        )
    }

    @Test
    fun cancellingStoresNothing() {
        open().use { scenario ->
            scenario.onActivity {
                it.findViewById<CheckBox>(R.id.hideCompleted).isChecked = true
                it.findViewById<Button>(R.id.buttonCancel).performClick()
            }
            assertEquals(Activity.RESULT_CANCELED, scenario.result.resultCode)
        }
        val prefs = appComponent.widgetPreferences
        assertNull(prefs.getSectionId(widgetId))
        assertEquals(WidgetPreferences.Options(), prefs.getOptions(widgetId))
    }
}
