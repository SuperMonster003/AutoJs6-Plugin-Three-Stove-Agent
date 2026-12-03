package io.github.supermonster003.autojs6.plugin.three.stove.agent.speech

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build

/**
 * The resume of the resident listener by a visible screen (D67) with the user's presence (D102). A screen may start while
 * the user is away: the system starts the screen on top behind the lock screen, for example when it brings back the
 * process it ended, and an activity started with the screen off runs its start briefly before it stops. Such a start
 * opens nothing; while the screen stays started, the next window focus or the dismissed lock screen
 * (`ACTION_USER_PRESENT`), whichever comes first, asks again.
 */
internal class ResidentScreen(private val activity: Activity) {
    private var waiting: BroadcastReceiver? = null

    fun onStart() = resume()

    /** A start during the unlock may still see the lock screen; the resume and the focus that follow ask again. */
    fun onResume() { if (waiting != null) resume() }

    fun onWindowFocusChanged(hasFocus: Boolean) { if (hasFocus && waiting != null) resume() }

    fun onStop() = stopWaiting()

    private fun resume() { if (ResidentListener.resume(activity)) stopWaiting() else waitForTheUser() }

    private fun waitForTheUser() {
        if (waiting != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { if (waiting === this) resume() }
        }
        waiting = receiver
        // Without the broadcast the window focus still asks again.
        val filter = IntentFilter(Intent.ACTION_USER_PRESENT)
        runCatching {
            if (Build.VERSION.SDK_INT >= 33) activity.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            else activity.registerReceiver(receiver, filter)
        }
    }

    private fun stopWaiting() {
        val receiver = waiting ?: return
        waiting = null
        runCatching { activity.unregisterReceiver(receiver) }
    }
}
