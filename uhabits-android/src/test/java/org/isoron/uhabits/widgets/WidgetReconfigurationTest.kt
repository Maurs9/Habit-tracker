package org.isoron.uhabits.widgets

import org.isoron.uhabits.BaseAndroidJVMTest
import org.isoron.uhabits.widgets.activities.HabitPickerDialog
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetReconfigurationTest : BaseAndroidJVMTest() {
    @Test
    fun defaultOpacityMatchesSingleAndStackedWidgetBehavior() {
        assertEquals(128, HabitPickerDialog.defaultOpacityForSelection(0, 128))
        assertEquals(128, HabitPickerDialog.defaultOpacityForSelection(1, 128))
        assertEquals(255, HabitPickerDialog.defaultOpacityForSelection(2, 128))
        assertEquals(255, HabitPickerDialog.defaultOpacityForSelection(5, 0))
    }
}
