package io.github.supermonster003.autojs6.plugin.three.stove.agent.ui

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.test.core.app.ActivityScenario
import com.google.android.material.checkbox.MaterialCheckBox
import io.github.supermonster003.autojs6.plugin.three.stove.agent.R
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.AgentPalette
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.Kit
import io.github.supermonster003.autojs6.plugin.three.stove.agent.ui.kit.ThemedPopupMenu
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicInteger

class ThemedPopupMenuTest {
    private val main = Handler(Looper.getMainLooper())

    private fun checkbox(root: View): CompoundButton? {
        if (root is CompoundButton) return root
        if (root is ViewGroup) for (index in 0 until root.childCount) checkbox(root.getChildAt(index))?.let { return it }
        return null
    }

    /**
     * Runs [action] on the main thread with a time limit. Instrumentation.waitForIdleSync, and ActivityScenario.onActivity
     * through it, wait without one: a menu that keeps laying itself out on a slow emulator never lets the main thread idle,
     * and the whole suite then hangs until the CI job times out (ROADMAP Q81).
     */
    private fun <T> onMain(what: String, action: () -> T): T {
        val task = FutureTask(action)
        main.post(task)
        try { return task.get(WAIT_MS, TimeUnit.MILLISECONDS) }
        catch (failure: ExecutionException) { throw checkNotNull(failure.cause) }
        catch (_: TimeoutException) { main.removeCallbacks(task); throw AssertionError("$what: the main thread did not respond within $WAIT_MS ms") }
    }

    private fun await(what: String, timeout: Long = WAIT_MS, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + timeout
        while (!onMain(what, condition)) {
            if (SystemClock.elapsedRealtime() >= deadline) throw AssertionError("$what: not within $timeout ms")
            SystemClock.sleep(16)
        }
    }

    /** Launches the activity (nothing is laid out repeatedly yet, so onActivity may wait for idle) and always closes the menu. */
    private fun withMenu(dark: Boolean, build: ThemedPopupMenu.() -> Unit, block: (ThemedPopupMenu, Kit) -> Unit) {
        ActivityScenario.launch(AboutActivity::class.java).use { scenario ->
            lateinit var activity: AboutActivity
            scenario.onActivity { activity = it }
            lateinit var popup: ThemedPopupMenu
            val kit = onMain("Menu kit") {
                Kit(activity, AgentPalette.resolve(activity, HostAppearance("en", dark, 0xff7b1fa2.toInt(), 0xff7b1fa2.toInt()))).also { kit ->
                    // A full-screen anchor leaves no vertical space for popup rows on some APIs.
                    popup = ThemedPopupMenu(kit, activity.scaffold.toolbar).apply(build)
                }
            }
            try { block(popup, kit) } finally { onMain("Menu closed") { popup.dismiss() } }
        }
    }

    @Test fun checkedMenuItemUsesRuntimeAccentForLightAndDarkPalettes() {
        for (dark in listOf(false, true)) {
            var clicked = false
            withMenu(dark, {
                menu.add(0, R.id.workbench_floating, 0, R.string.settings_floating).setCheckable(true).isChecked = true
                setOnMenuItemClickListener { clicked = it.itemId == R.id.workbench_floating; true }
                show()
            }) { popup, kit ->
                await("Menu contains a checkbox after layout") { popup.listView?.let(::checkbox) != null }
                onMain("Menu checkbox") {
                    val control = checkNotNull(checkbox(checkNotNull(popup.listView)))
                    assertTrue(control.isChecked)
                    val checked = intArrayOf(android.R.attr.state_enabled, android.R.attr.state_checked)
                    assertEquals(kit.palette.accent, control.buttonTintList!!.getColorForState(checked, 0))
                    assertEquals(kit.palette.onAccent, (control as MaterialCheckBox).buttonIconTintList!!.defaultColor)
                    popup.menu.performIdentifierAction(R.id.workbench_floating, 0)
                    assertTrue(clicked)
                }
            }
        }
    }

    /**
     * Tinting the rows must not request another layout once they have their colors: the menu tints them after each layout,
     * so a request from there repeats in every frame for as long as the menu stays open (ROADMAP Q81).
     */
    @Test fun openMenuSettlesInsteadOfLayingOutInEveryFrame() {
        val layouts = AtomicInteger()
        withMenu(dark = false, {
            for (index in 0 until 4) menu.add(0, View.generateViewId(), index, "Row $index")
            menu.add(0, R.id.workbench_floating, 4, R.string.settings_floating).setCheckable(true).isChecked = true
            show()
            checkNotNull(listView).addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> layouts.incrementAndGet() }
        }) { popup, kit ->
            await("Menu contains a checkbox after layout") { popup.listView?.let(::checkbox)?.isLaidOut == true }
            val start = SystemClock.elapsedRealtime()
            var seen = 0
            var changed = start
            do {
                val elapsed = SystemClock.elapsedRealtime() - start
                assertTrue("The open menu was laid out $seen times and has not settled after $elapsed ms", elapsed < WAIT_MS)
                SystemClock.sleep(20)
                // A stalled emulator is quiet too, but then a layout is still pending.
                val pending = onMain("Pending layout") { checkNotNull(checkbox(checkNotNull(popup.listView))).isLayoutRequested }
                val count = layouts.get()
                if (pending || count != seen) { seen = count; changed = SystemClock.elapsedRealtime() }
            } while (SystemClock.elapsedRealtime() - changed < QUIET_MS)
            Log.i("ThemedPopupMenuTest", "The open menu settled after $seen layouts")
            onMain("Tinting again") {
                val list = checkNotNull(popup.listView)
                kit.applyThemeToControls(list)
                assertFalse("Tinting a tinted row requests no layout", checkNotNull(checkbox(list)).isLayoutRequested)
            }
        }
    }

    private companion object {
        const val WAIT_MS = 20_000L
        const val QUIET_MS = 1_500L
    }
}
