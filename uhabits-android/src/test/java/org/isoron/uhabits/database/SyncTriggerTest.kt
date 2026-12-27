package org.isoron.uhabits.database

import android.app.Activity
import org.isoron.uhabits.core.commands.Command
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class SyncTriggerTest {
    private var requests = 0
    private val trigger = SyncTrigger { requests++ }
    private val command: Command = mock()

    @Test
    fun requestsSyncWhenTheLastActivityStops() {
        val activity = activity()
        trigger.onActivityStarted(activity)
        assertEquals(0, requests)
        trigger.onActivityStopped(activity)
        assertEquals(1, requests)
    }

    @Test
    fun doesNotRequestSyncWhileMovingBetweenScreens() {
        val list = activity()
        val settings = activity()
        trigger.onActivityStarted(list)
        trigger.onActivityStarted(settings)
        trigger.onActivityStopped(list)
        assertEquals(0, requests)
    }

    @Test
    fun doesNotRequestSyncDuringRotation() {
        val activity = activity(changingConfigurations = true)
        trigger.onActivityStarted(activity)
        trigger.onActivityStopped(activity)
        assertEquals(0, requests)
    }

    @Test
    fun requestsSyncForChangesMadeWhileNoScreenIsVisible() {
        // Widget and notification check-ins never open an activity.
        trigger.onCommandFinished(command)
        assertEquals(1, requests)
    }

    @Test
    fun leavesChangesMadeOnScreenForWhenTheAppIsClosed() {
        trigger.onActivityStarted(activity())
        trigger.onCommandFinished(command)
        assertEquals(0, requests)
    }

    private fun activity(changingConfigurations: Boolean = false): Activity {
        val activity: Activity = mock()
        whenever(activity.isChangingConfigurations).thenReturn(changingConfigurations)
        return activity
    }
}
