package app.ezcall.android

/** Guard the experimental Android 11–12L modem route without relaxing newer platform authorization rules. */
internal object LegacyPstnAudio {
    // CALL_AUDIO_INTERCEPTION was introduced with the Android 13 API; it does not authorize the old port path.
    val permissions = listOf("RECORD_AUDIO", "CAPTURE_AUDIO_OUTPUT", "MODIFY_AUDIO_ROUTING")

    fun allowsRequest(normal: Boolean, defaultMethod: Boolean, systemPath: Boolean, isolation: Boolean,
                      micTrial: Boolean, acoustic: Boolean, digital: Boolean): Boolean =
        normal && defaultMethod && systemPath && !isolation && !micTrial && !acoustic && !digital

    // A route preference is not proof. The existing SimPath.BOTH checks also verify actual routes on activation
    // and before every frame, including after a route changes. Never fall back to the speaker or microphone.
    fun canOpen(authorized: Boolean, rx: Int?, tx: Int?): Boolean = authorized && rx != null && tx != null

    fun mayRelay(testArmed: Boolean, verifiedForReceiverAndBuild: Boolean): Boolean =
        testArmed || verifiedForReceiverAndBuild
}
