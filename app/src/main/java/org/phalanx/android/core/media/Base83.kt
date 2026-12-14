package org.phalanx.android.core.media

/** BlurHash's digits: whole numbers written in base 83, most significant digit first. */
internal object Base83 {
    fun encode(value: Int, length: Int) = buildString {
        var place = 1
        repeat(length - 1) { place *= BASE }
        repeat(length) {
            append(DIGITS[value / place % BASE])
            place /= BASE
        }
    }

    /** The number written in [text] from [from] to [to], or null at the first character not a digit. */
    fun decode(text: String, from: Int, to: Int): Int? {
        var value = 0
        for (index in from until to) {
            val digit = DIGITS.indexOf(text[index])
            if (digit < 0) return null
            value = value * BASE + digit
        }
        return value
    }

    private const val DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz#$%*+,-.:;=?@[]^_{|}~"
    private const val BASE = 83
}
