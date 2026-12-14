package org.phalanx.android.core.media

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.withSign

/**
 * BlurHash (https://blurha.sh), the few characters Matrix clients put in a picture's info so the
 * receiver can paint its colours before a single byte of it arrives. Pixels are ARGB ints, as an
 * Android bitmap gives and takes them; alpha is ignored when encoding and opaque when decoding.
 */
internal object Blurhash {
    /** Four across and three down: the detail other Matrix clients send. */
    fun encode(pixels: IntArray, width: Int, height: Int, componentsX: Int = 4, componentsY: Int = 3): String {
        require(componentsX in 1..MAX_COMPONENTS && componentsY in 1..MAX_COMPONENTS)
        require(pixels.size == width * height)
        val factors = Array(componentsX * componentsY) { index ->
            component(pixels, width, height, index % componentsX, index / componentsX)
        }
        val ac = factors.drop(1)
        val actualMax = ac.maxOfOrNull { color -> color.maxOf(::abs) } ?: 0f
        val quantisedMax = if (ac.isEmpty()) 0 else (actualMax * MAX_STEPS - HALF).toInt().coerceIn(0, MAX_STEPS_INDEX)
        val maxValue = if (ac.isEmpty()) 1f else (quantisedMax + 1) / MAX_STEPS
        return buildString {
            append(base83(componentsX - 1 + (componentsY - 1) * MAX_COMPONENTS, 1))
            append(base83(quantisedMax, 1))
            append(base83(encodeDc(factors[0]), DC_LENGTH))
            ac.forEach { append(base83(encodeAc(it, maxValue), AC_LENGTH)) }
        }
    }

    /** [width] × [height] pixels painted from [hash], or null when it isn't a well-formed one. */
    fun decode(hash: String, width: Int, height: Int): IntArray? {
        val colors = if (width > 0 && height > 0) colorsOf(hash) else null
        return colors?.let { (componentsX, values) ->
            paint(values, componentsX, values.size / componentsX, width, height)
        }
    }

    /** How many components go across, and each one's colour, the average first. */
    private fun colorsOf(hash: String): Pair<Int, List<FloatArray>>? {
        if (hash.length < MIN_LENGTH) return null
        val size = decode83(hash, 0, 1) ?: 0
        val componentsX = size % MAX_COMPONENTS + 1
        val count = componentsX * (size / MAX_COMPONENTS + 1)
        val maxValue = decode83(hash, 1, 2)?.let { (it + 1) / MAX_STEPS }
        val colors = if (maxValue == null || hash.length != DC_END + AC_LENGTH * (count - 1)) {
            emptyList()
        } else {
            List(count) { index ->
                val start = DC_END + (index - 1) * AC_LENGTH
                if (index == 0) {
                    decode83(hash, 2, DC_END)?.let(::decodeDc)
                } else {
                    decode83(hash, start, start + AC_LENGTH)?.let { decodeAc(it, maxValue) }
                }
            }
        }
        return if (colors.isEmpty() || colors.any { it == null }) null else componentsX to colors.filterNotNull()
    }

    private fun component(pixels: IntArray, width: Int, height: Int, i: Int, j: Int): FloatArray {
        val sum = FloatArray(CHANNELS)
        for (y in 0 until height) {
            val basisY = cos(PI * j * y / height)
            for (x in 0 until width) {
                val basis = (cos(PI * i * x / width) * basisY).toFloat()
                val pixel = pixels[y * width + x]
                sum[0] += basis * toLinear(pixel shr RED_SHIFT and BYTE)
                sum[1] += basis * toLinear(pixel shr GREEN_SHIFT and BYTE)
                sum[2] += basis * toLinear(pixel and BYTE)
            }
        }
        val scale = (if (i == 0 && j == 0) 1f else 2f) / (width * height)
        return FloatArray(CHANNELS) { sum[it] * scale }
    }

    private fun paint(colors: List<FloatArray>, componentsX: Int, componentsY: Int, width: Int, height: Int) =
        IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            val rgb = FloatArray(CHANNELS)
            for (j in 0 until componentsY) {
                val basisY = cos(PI * y * j / height)
                for (i in 0 until componentsX) {
                    val basis = (cos(PI * x * i / width) * basisY).toFloat()
                    val color = colors[j * componentsX + i]
                    rgb[0] += color[0] * basis
                    rgb[1] += color[1] * basis
                    rgb[2] += color[2] * basis
                }
            }
            OPAQUE or (toSrgb(rgb[0]) shl RED_SHIFT) or (toSrgb(rgb[1]) shl GREEN_SHIFT) or toSrgb(rgb[2])
        }

    private fun encodeDc(color: FloatArray) =
        (toSrgb(color[0]) shl RED_SHIFT) + (toSrgb(color[1]) shl GREEN_SHIFT) + toSrgb(color[2])

    private fun decodeDc(value: Int) = floatArrayOf(
        toLinear(value shr RED_SHIFT and BYTE),
        toLinear(value shr GREEN_SHIFT and BYTE),
        toLinear(value and BYTE)
    )

    private fun encodeAc(color: FloatArray, maxValue: Float): Int {
        val quantised = color.map {
            (signedPow(it / maxValue, HALF) * AC_HALF + AC_HALF + HALF).toInt().coerceIn(0, AC_STEPS - 1)
        }
        return quantised[0] * AC_STEPS * AC_STEPS + quantised[1] * AC_STEPS + quantised[2]
    }

    private fun decodeAc(value: Int, maxValue: Float) = floatArrayOf(
        signedPow((value / (AC_STEPS * AC_STEPS) - AC_HALF) / AC_HALF, 2f) * maxValue,
        signedPow((value / AC_STEPS % AC_STEPS - AC_HALF) / AC_HALF, 2f) * maxValue,
        signedPow((value % AC_STEPS - AC_HALF) / AC_HALF, 2f) * maxValue
    )

    private fun toLinear(channel: Int): Float {
        val value = channel / BYTE_F
        return if (value <= SRGB_KNEE) {
            value / SRGB_SLOPE
        } else {
            ((value + SRGB_OFFSET) / (1 + SRGB_OFFSET)).pow(SRGB_GAMMA)
        }
    }

    private fun toSrgb(linear: Float): Int {
        val value = linear.coerceIn(0f, 1f)
        val srgb = if (value <= LINEAR_KNEE) {
            value * SRGB_SLOPE
        } else {
            (1 + SRGB_OFFSET) * value.pow(1 / SRGB_GAMMA) - SRGB_OFFSET
        }
        return (srgb * BYTE_F + HALF).toInt().coerceIn(0, BYTE)
    }

    private fun signedPow(value: Float, exponent: Float) = abs(value).pow(exponent).withSign(value.sign)

    private fun base83(value: Int, length: Int) = buildString {
        var place = 1
        repeat(length - 1) { place *= BASE }
        repeat(length) {
            append(DIGITS[value / place % BASE])
            place /= BASE
        }
    }

    private fun decode83(hash: String, from: Int, to: Int): Int? {
        var value = 0
        for (index in from until to) {
            val digit = DIGITS.indexOf(hash[index])
            if (digit < 0) return null
            value = value * BASE + digit
        }
        return value
    }

    private const val DIGITS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz#$%*+,-.:;=?@[]^_{|}~"
    private const val BASE = 83
    private const val MAX_COMPONENTS = 9
    private const val MAX_STEPS = 166f
    private const val MAX_STEPS_INDEX = 82
    private const val AC_STEPS = 19
    private const val AC_HALF = 9f
    private const val HALF = 0.5f
    private const val DC_LENGTH = 4
    private const val DC_END = 6
    private const val AC_LENGTH = 2
    private const val MIN_LENGTH = 6
    private const val CHANNELS = 3
    private const val BYTE = 255
    private const val BYTE_F = 255f
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8
    private const val OPAQUE = -0x1000000
    private const val SRGB_KNEE = 0.04045f
    private const val LINEAR_KNEE = 0.0031308f
    private const val SRGB_SLOPE = 12.92f
    private const val SRGB_OFFSET = 0.055f
    private const val SRGB_GAMMA = 2.4f
}
