package io.github.supermonster003.autojs6.plugin.three.stove.agent.speech

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.SystemClock
import org.autojs.plugin.speech.api.ISpeechPlugin
import org.autojs.plugin.speech.api.ISpeechSession
import org.autojs.plugin.speech.api.ISpeechSessionCallback
import org.autojs.plugin.speech.api.SpeechContract
import org.autojs.plugin.speech.api.SpeechErrorCodes
import org.autojs.plugin.speech.api.SpeechOptionKeys
import org.autojs.plugin.speech.api.SpeechResultKeys
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

/**
 * Another client of 3-Macaw Speech's speech service (roadmap P26, D98): it opens microphone dictation sessions the way an
 * app's voice input does (3-Stone AI's voice conversation opens one per round). 3-Macaw Speech arbitrates the microphone
 * by session, not by caller, so this test process serves as that other app. Recognized text is never read.
 */
internal class MacawDictationClient(private val context: Context) : AutoCloseable {
    private val connected = LinkedBlockingQueue<ISpeechPlugin>(1)
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) { service?.let { connected.offer(ISpeechPlugin.Stub.asInterface(it)) } }
        override fun onServiceDisconnected(name: ComponentName?) = Unit
    }
    private val plugin: ISpeechPlugin

    init {
        // The flags AutoJs6 and 3-Stone AI bind with: the visible test screen lends 3-Macaw Speech its microphone capability.
        val flags = Context.BIND_AUTO_CREATE or (if (Build.VERSION.SDK_INT >= 29) Context.BIND_INCLUDE_CAPABILITIES else 0) or
            (if (Build.VERSION.SDK_INT >= 34) Context.BIND_ALLOW_ACTIVITY_STARTS else 0)
        check(context.bindService(MacawSpeech.intent(), connection, flags)) { "3-Macaw Speech could not be bound" }
        plugin = connected.poll(10, TimeUnit.SECONDS) ?: error("3-Macaw Speech did not connect within 10 s")
    }

    /** Opens one dictation session of version 1; [Dictation.refused] holds the error code when the open is refused. */
    fun dictate(): Dictation {
        val dictation = Dictation()
        val options = Bundle().apply {
            putInt(SpeechContract.KEY_CONTRACT_VERSION, SpeechContract.CALL_VERSION_1)
            putString(SpeechOptionKeys.SOURCE, SpeechContract.SOURCE_MIC)
            putBoolean(SpeechOptionKeys.VAD, true)
            putLong(SpeechOptionKeys.TIMEOUT_MILLIS, 20_000)
            putLong(SpeechOptionKeys.MAX_DURATION_MILLIS, 30_000)
        }
        dictation.opened = SystemClock.elapsedRealtime()
        try {
            dictation.session = plugin.openSession(options, dictation)
        } catch (e: Exception) {
            dictation.refused = SpeechErrorCodes.decode(e.message)?.first ?: e.javaClass.simpleName
        }
        return dictation
    }

    override fun close() { runCatching { context.unbindService(connection) } }

    /** The events of one session; Binder threads write, the test reads. */
    internal class Dictation : ISpeechSessionCallback.Stub() {
        var session: ISpeechSession? = null
        var opened = 0L
        @Volatile var refused: String? = null
        @Volatile var error: String? = null
        @Volatile var endReason: String? = null
        @Volatile var readyAt = 0L
        private val ready = CountDownLatch(1)
        private val ended = CountDownLatch(1)
        override fun onReady(info: Bundle?) { readyAt = SystemClock.elapsedRealtime(); ready.countDown() }
        override fun onPartial(result: Bundle?) = Unit
        override fun onFinal(result: Bundle?) = Unit
        override fun onEndpoint() = Unit
        override fun onVoiceActivity(activity: Bundle?) = Unit
        override fun onWarning(warning: Bundle?) = Unit
        override fun onError(error: Bundle?) { this.error = error?.getString(SpeechContract.KEY_ERROR_CODE) }
        override fun onEnd(end: Bundle?) { endReason = end?.getString(SpeechResultKeys.REASON); ready.countDown(); ended.countDown() }
        /** Waits for the ready event; false when the session ended first or nothing came. */
        fun awaitReady(timeoutMs: Long) = ready.await(timeoutMs, TimeUnit.MILLISECONDS) && readyAt > 0
        fun cancel(timeoutMs: Long): Boolean { runCatching { session?.cancel() }; return ended.await(timeoutMs, TimeUnit.MILLISECONDS) }
    }
}
