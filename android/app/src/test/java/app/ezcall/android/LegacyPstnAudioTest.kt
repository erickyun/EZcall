package app.ezcall.android

import org.junit.Assert.*
import org.junit.Test

class LegacyPstnAudioTest {
    @Test fun onlyNormalDefaultSystemRequestsAreAllowed() {
        for (flags in 0..127) {
            val normal = flags and 1 != 0
            val defaultMethod = flags and 2 != 0
            val systemPath = flags and 4 != 0
            val isolation = flags and 8 != 0
            val micTrial = flags and 16 != 0
            val acoustic = flags and 32 != 0
            val digital = flags and 64 != 0
            assertEquals(flags == 7, LegacyPstnAudio.allowsRequest(normal, defaultMethod, systemPath,
                isolation, micTrial, acoustic, digital))
        }
    }

    @Test fun legacyCallNeedsPermissionAndBothUniqueTelephonyPorts() {
        assertTrue(LegacyPstnAudio.canOpen(true, 10, 11))
        assertFalse(LegacyPstnAudio.canOpen(false, 10, 11))
        assertFalse(LegacyPstnAudio.canOpen(true, null, 11))
        assertFalse(LegacyPstnAudio.canOpen(true, 10, null))
        assertFalse(LegacyPstnAudio.canOpen(true, null, null))
        assertFalse("CALL_AUDIO_INTERCEPTION" in LegacyPstnAudio.permissions)
        assertTrue(SimPath.BOTH.matchesPort(10, 10, true))
        assertFalse(SimPath.BOTH.matchesPort(10, 10, false))
        assertFalse(SimPath.BOTH.acceptsOutput(0, 11, null, false))
        assertFalse(SimPath.BOTH.acceptsOutput(1, 11, 12, true))
        assertTrue(SimPath.BOTH.acceptsOutput(1, 11, 11, true))
    }

    @Test fun onlyAnArmedTestOrPreviouslyVerifiedReceiverCanRelay() {
        assertFalse(LegacyPstnAudio.mayRelay(false, false))
        assertTrue(LegacyPstnAudio.mayRelay(true, false))
        assertTrue(LegacyPstnAudio.mayRelay(false, true))
        assertTrue(LegacyPstnAudio.mayRelay(true, true))
    }
}
