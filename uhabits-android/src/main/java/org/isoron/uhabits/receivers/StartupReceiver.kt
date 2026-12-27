package org.isoron.uhabits.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.core.tasks.StartupCoordinator
import java.util.concurrent.atomic.AtomicBoolean

fun BroadcastReceiver.whenHabitsReady(context: Context, intent: Intent, action: () -> Unit) {
    val startup = (context.applicationContext as HabitsApplication).startup
    if (startup.state == StartupCoordinator.State.Ready) {
        action()
        return
    }
    whenHabitsReadyAsync(context, intent) { finish ->
        try {
            action()
        } finally {
            finish()
        }
    }
}

fun BroadcastReceiver.whenHabitsReadyAsync(
    context: Context,
    intent: Intent,
    action: (finish: () -> Unit) -> Unit
) {
    val startup = (context.applicationContext as HabitsApplication).startup
    if (startup.state == StartupCoordinator.State.Ready) {
        val pending = goAsync()
        val completed = AtomicBoolean(false)
        val finish = {
            if (completed.compareAndSet(false, true)) pending?.finish()
        }
        try {
            action(finish)
        } catch (t: Throwable) {
            finish()
            throw t
        }
        return
    }
    val pending = goAsync()
    val completed = AtomicBoolean(false)
    val finish = {
        if (completed.compareAndSet(false, true)) pending?.finish()
    }
    var subscription: AutoCloseable? = null
    var dispatched = false
    subscription = startup.observe { state ->
        if (state != StartupCoordinator.State.Loading && !dispatched) {
            dispatched = true
            subscription?.close()
            when (state) {
                StartupCoordinator.State.Ready -> {
                    try {
                        action(finish)
                    } catch (t: Throwable) {
                        finish()
                        throw t
                    }
                }
                is StartupCoordinator.State.Failed -> {
                    Log.e("StartupReceiver", "Cannot process ${intent.action}: habit history unavailable", state.cause)
                    finish()
                }
                StartupCoordinator.State.Loading -> Unit
            }
        }
    }
    if (dispatched) subscription?.close()
}
