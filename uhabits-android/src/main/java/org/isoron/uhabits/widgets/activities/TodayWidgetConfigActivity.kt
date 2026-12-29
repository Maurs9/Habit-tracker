package org.isoron.uhabits.widgets.activities

import android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID
import android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.R
import org.isoron.uhabits.activities.AndroidThemeSwitcher
import org.isoron.uhabits.activities.HabitsActivity
import org.isoron.uhabits.core.preferences.WidgetPreferences

/** Settings of one "Today" widget: the section it shows and how it looks. */
class TodayWidgetConfigActivity : HabitsActivity() {
    override fun onCreateReady(savedInstanceState: Bundle?) {
        val component = (applicationContext as HabitsApplication).component
        AndroidThemeSwitcher(this, component.preferences).apply()
        setResult(RESULT_CANCELED)
        val widgetId = intent.getIntExtra(EXTRA_APPWIDGET_ID, INVALID_APPWIDGET_ID)
        if (widgetId == INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        setContentView(R.layout.widget_today_configure)

        val prefs = component.widgetPreferences
        val options = prefs.getOptions(widgetId)
        val sections = component.sectionList.getAll()
        val section = findViewById<Spinner>(R.id.todaySection)
        section.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf(getString(R.string.widget_all_sections)) + sections.map { it.name }
        )
        // Position 0 is "all sections", which also covers a section that was deleted.
        section.setSelection(sections.indexOfFirst { it.id == prefs.getSectionId(widgetId) } + 1)

        val hideCompleted = findViewById<CheckBox>(R.id.hideCompleted)
        val rounded = findViewById<CheckBox>(R.id.rounded)
        val pureBlack = findViewById<CheckBox>(R.id.pureBlack)
        val showSettings = findViewById<CheckBox>(R.id.showSettings)
        val defaultOpacity = findViewById<CheckBox>(R.id.defaultOpacity)
        val opacity = findViewById<SeekBar>(R.id.widgetOpacity)
        val opacityLabel = findViewById<TextView>(R.id.opacityLabel)
        fun showOpacity() {
            opacity.isEnabled = !defaultOpacity.isChecked
            opacityLabel.text = getString(
                R.string.widget_opacity_percent,
                getString(R.string.widget_opacity_title),
                (opacity.progress * 100 + 127) / 255
            )
        }
        opacity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) = showOpacity()
            override fun onStartTrackingTouch(bar: SeekBar) = Unit
            override fun onStopTrackingTouch(bar: SeekBar) = Unit
        })
        defaultOpacity.setOnCheckedChangeListener { _, checked ->
            if (checked) opacity.progress = component.preferences.widgetOpacity
            showOpacity()
        }
        // Views keep what was typed across rotation; the stored values only fill a new screen.
        if (savedInstanceState == null) {
            hideCompleted.isChecked = options.hideCompleted
            rounded.isChecked = options.rounded
            pureBlack.isChecked = options.pureBlack
            showSettings.isChecked = options.showSettings
            defaultOpacity.isChecked = options.opacity < 0
            opacity.progress =
                if (options.opacity < 0) component.preferences.widgetOpacity else options.opacity
        }
        showOpacity()

        findViewById<View>(R.id.buttonCancel).setOnClickListener { finish() }
        findViewById<Button>(R.id.buttonSave).setOnClickListener {
            prefs.setOptions(
                widgetId,
                WidgetPreferences.Options(
                    opacity = if (defaultOpacity.isChecked) -1 else opacity.progress,
                    rounded = rounded.isChecked,
                    pureBlack = pureBlack.isChecked,
                    hideCompleted = hideCompleted.isChecked,
                    showSettings = showSettings.isChecked
                )
            )
            prefs.setSectionId(widgetId, sections.getOrNull(section.selectedItemPosition - 1)?.id)
            component.widgetUpdater.updateWidget(widgetId)
            setResult(RESULT_OK, Intent().putExtra(EXTRA_APPWIDGET_ID, widgetId))
            finish()
        }
    }
}
