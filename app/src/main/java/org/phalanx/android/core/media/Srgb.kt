package org.phalanx.android.core.media

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.withSign

/** The sRGB transfer curve: 8-bit screen channels to linear light and back, as BlurHash averages. */
internal object Srgb {
    fun toLinear(channel: Int): Float {
        val value = channel / BYTE_F
        return if (value <= SRGB_KNEE) {
            value / SRGB_SLOPE
        } else {
            ((value + SRGB_OFFSET) / (1 + SRGB_OFFSET)).pow(SRGB_GAMMA)
        }
    }

    fun fromLinear(linear: Float): Int {
        val value = linear.coerceIn(0f, 1f)
        val srgb = if (value <= LINEAR_KNEE) {
            value * SRGB_SLOPE
        } else {
            (1 + SRGB_OFFSET) * value.pow(1 / SRGB_GAMMA) - SRGB_OFFSET
        }
        return (srgb * BYTE_F + HALF).toInt().coerceIn(0, BYTE)
    }

    /** A power that keeps the sign, for the colour terms that swing either side of zero. */
    fun signedPow(value: Float, exponent: Float) = abs(value).pow(exponent).withSign(value.sign)

    private const val BYTE = 255
    private const val BYTE_F = 255f
    private const val HALF = 0.5f
    private const val SRGB_KNEE = 0.04045f
    private const val LINEAR_KNEE = 0.0031308f
    private const val SRGB_SLOPE = 12.92f
    private const val SRGB_OFFSET = 0.055f
    private const val SRGB_GAMMA = 2.4f
}
