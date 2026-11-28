package io.github.supermonster003.autojs6.plugin.three.stove.agent.speech

import io.github.supermonster003.autojs6.plugin.three.stove.agent.speech.ResidentNotifications.State
import org.autojs.plugin.speech.api.ISpeechWakeCallback
import org.autojs.plugin.speech.api.SpeechContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Roadmap P26 (D98): how the resident listener opens its wake session, and what it shows while that session yields. */
class ResidentWakeModeTest {
    private val v1 = SpeechContract.FEATURES_V1
    private val v2 = v1 + SpeechContract.FEATURES_V2
    private val v3 = v2 + SpeechContract.FEATURES_V3

    @Test
    fun theStagedContractIsVersionThreeWithThePauseEvents() {
        assertEquals(3, SpeechContract.CONTRACT_VERSION)
        assertEquals(3, SpeechContract.CALL_VERSION_3)
        assertEquals("speechBackgroundWake", SpeechContract.FEATURE_BACKGROUND_WAKE)
        val methods = ISpeechWakeCallback::class.java.methods.map { it.name }.toSet()
        assertTrue(methods.containsAll(listOf("onReady", "onWake", "onWarning", "onError", "onEnd", "onPaused", "onResumed")))
    }

    @Test
    fun macawFromOnePointSixOpensABackgroundSessionOfVersionThree() {
        // 3-Macaw Speech 1.6.0 and later: base 1, highest 3, the three features of version 3.
        val mode = ResidentWakeMode.of(1, 3, v3)
        assertEquals(ResidentWakeMode.BACKGROUND, mode)
        assertEquals(SpeechContract.CALL_VERSION_3, mode!!.callVersion)
        assertTrue(mode.background)
        assertEquals(ResidentWakeMode.BACKGROUND, ResidentWakeMode.of(1, 3, v1 + SpeechContract.FEATURE_BACKGROUND_WAKE))
        // A later 3-Macaw Speech that also advertises a higher base still agrees on 3, this build's highest.
        assertEquals(ResidentWakeMode.BACKGROUND, ResidentWakeMode.of(2, 3, v3))
        assertEquals(ResidentWakeMode.BACKGROUND, ResidentWakeMode.of(1, 4, v3))
    }

    @Test
    fun earlierMacawKeepsTheWakeSessionOfVersionOne() {
        for ((label, mode) in listOf(
            "1.0.0 - 1.2.x (no highest version)" to ResidentWakeMode.of(1, null, v1),
            "1.3.0 - 1.5.x (version 2)" to ResidentWakeMode.of(1, 2, v2),
            "1.6.0 builds of P11.1 (version 3 without the feature)" to ResidentWakeMode.of(1, 3, v2 + SpeechContract.FEATURE_PREPARE),
            // A feature of version 3 does not count when version 2 was agreed.
            "the feature without version 3" to ResidentWakeMode.of(1, 2, v3),
        )) {
            assertEquals(label, ResidentWakeMode.FOREGROUND, mode)
            assertEquals(label, SpeechContract.CALL_VERSION_1, mode!!.callVersion)
            assertFalse(label, mode.background)
        }
        // Never the constant of this AAR (3), which 3-Macaw Speech 1.5.0 and earlier refuse as PLUGIN_INCOMPATIBLE.
        assertTrue(ResidentWakeMode.FOREGROUND.callVersion < SpeechContract.CONTRACT_VERSION)
    }

    @Test
    fun noSharedVersionMeansNoWakeSession() {
        assertNull(ResidentWakeMode.of(null, null, v3))
        assertNull(ResidentWakeMode.of(0, 3, v3))
        assertNull(ResidentWakeMode.of(4, 4, v3))
        assertNull(ResidentWakeMode.of(-1, null, v1))
    }

    @Test
    fun theProbeOffersTheSameModeAndBothAreReady() {
        val old = MacawProbe(installed = true, bound = true, contractVersion = 1, maxContractVersion = 2, features = v2,
            microphoneGranted = true, wakeModels = 1, recognitionModels = 1)
        val new = old.copy(maxContractVersion = 3, features = v3)
        assertEquals(ResidentWakeMode.FOREGROUND, old.wakeMode)
        assertEquals(ResidentWakeMode.BACKGROUND, new.wakeMode)
        assertEquals(ResidentAvailability.READY, ResidentAvailability.of(old))
        assertEquals(ResidentAvailability.READY, ResidentAvailability.of(new))
        assertEquals(ResidentAvailability.MACAW_INCOMPATIBLE, ResidentAvailability.of(new.copy(contractVersion = 4)))
        assertEquals(ResidentAvailability.MACAW_INCOMPATIBLE, ResidentAvailability.of(new.copy(features = v3 - SpeechContract.FEATURE_KWS)))
    }

    @Test
    fun aWaitingListenerShowsThatItYieldedUntilResumed() {
        val pauses = ResidentYield()
        assertEquals(State.WAITING, pauses.shown(State.WAITING))
        pauses.paused("listen")
        assertTrue(pauses.yielded)
        assertEquals("listen", pauses.reason)
        assertEquals(State.YIELDED, pauses.shown(State.WAITING))
        // The power rule, a blocked open and a session still connecting keep their own text.
        assertEquals(State.PAUSED, pauses.shown(State.PAUSED))
        assertEquals(State.BLOCKED, pauses.shown(State.BLOCKED))
        assertEquals(State.CONNECTING, pauses.shown(State.CONNECTING))
        pauses.resumed()
        assertFalse(pauses.yielded)
        assertNull(pauses.reason)
        assertEquals(State.WAITING, pauses.shown(State.WAITING))
    }

    @Test
    fun aPauseThatOvertakesTheEndOfARoundStillShowsOnceTheRoundEnds() {
        // The round's end and the pause come on two callbacks and may arrive in either order.
        val pauses = ResidentYield()
        pauses.paused("plugin")
        assertEquals(State.LISTENING, pauses.shown(State.LISTENING))
        assertEquals(State.YIELDED, pauses.shown(State.WAITING))
        pauses.resumed()
        assertEquals(State.WAITING, pauses.shown(State.WAITING))
    }

    @Test
    fun aNewOrDroppedSessionStartsUnpaused() {
        val pauses = ResidentYield()
        pauses.paused("wake")
        pauses.reset()
        assertFalse(pauses.yielded)
        assertEquals(State.WAITING, pauses.shown(State.WAITING))
        // Each pause is followed by at most one resume; a resume without a pause changes nothing.
        pauses.resumed()
        assertEquals(State.WAITING, pauses.shown(State.WAITING))
    }
}
