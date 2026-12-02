package org.phalanx.android.data.model

private const val FAST = 1.5f
private const val FASTER = 2f

/** How fast voice messages play. Kept from one message to the next, as listeners expect. */
enum class VoiceSpeed(val factor: Float) {
    Normal(1f),
    Fast(FAST),
    Faster(FASTER);

    /** The speed a tap on the speed chip moves to, back to normal after the fastest. */
    fun next(): VoiceSpeed = entries[(ordinal + 1) % entries.size]
}
