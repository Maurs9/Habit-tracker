package org.isoron.uhabits.widgets

import org.isoron.uhabits.BaseAndroidJVMTest
import org.isoron.uhabits.core.models.HabitType
import org.isoron.uhabits.widgets.activities.HabitPickerDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetReconfigurationTest : BaseAndroidJVMTest() {
    @Test
    fun defaultOpacityMatchesSingleAndStackedWidgetBehavior() {
        assertEquals(128, HabitPickerDialog.defaultOpacityForSelection(0, 128))
        assertEquals(128, HabitPickerDialog.defaultOpacityForSelection(1, 128))
        assertEquals(255, HabitPickerDialog.defaultOpacityForSelection(2, 128))
        assertEquals(255, HabitPickerDialog.defaultOpacityForSelection(5, 0))
    }

    @Test
    fun pickDefaultHabitIdSkipsArchivedAndRespectsProviderEligibility() {
        val archived = fixtures.createEmptyHabit().apply {
            id = 1L
            isArchived = true
        }
        val numerical = fixtures.createEmptyHabit().apply {
            id = 2L
            type = HabitType.NUMERICAL
        }
        val boolean = fixtures.createEmptyHabit().apply {
            id = 3L
            type = HabitType.YES_NO
        }
        val all = listOf(archived, numerical, boolean)

        assertEquals(2L, BaseWidgetProvider.pickDefaultHabitId(all) { !it.isArchived })
        assertEquals(3L, BaseWidgetProvider.pickDefaultHabitId(all) { !it.isArchived && !it.isNumerical })
        assertEquals(2L, BaseWidgetProvider.pickDefaultHabitId(all) { !it.isArchived && it.isNumerical })
        assertNull(BaseWidgetProvider.pickDefaultHabitId(listOf(archived)) { !it.isArchived })
    }
}
