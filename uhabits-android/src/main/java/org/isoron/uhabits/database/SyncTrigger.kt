package org.isoron.uhabits.database

import android.app.Activity
import android.app.Application
import android.os.Bundle
import org.isoron.uhabits.core.commands.Command
import org.isoron.uhabits.core.commands.CommandRunner

/**
 * Asks for a sync when the app leaves the screen, and after changes made while it is not on
 * screen (widgets, notifications, automation). Both callbacks arrive on the main thread.
 */
class SyncTrigger(private val request: () -> Unit) : Application.ActivityLifecycleCallbacks, CommandRunner.Listener {
    private var startedActivities = 0

    override fun onActivityStarted(activity: Activity) {
        startedActivities++
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivities--
        if (startedActivities == 0 && !activity.isChangingConfigurations) request()
    }

    override fun onCommandFinished(command: Command) {
        if (startedActivities == 0) request()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
