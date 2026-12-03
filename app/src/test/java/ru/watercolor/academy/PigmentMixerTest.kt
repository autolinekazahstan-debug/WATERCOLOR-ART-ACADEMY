package ru.watercolor.academy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PigmentMixerTest {
    @Test
    fun firstPigmentAtFullRatioIsReturnedExactly() {
        assertEquals(0xFFFF0000.toInt(), PigmentMixer.mix("#FF0000", "#0000FF", 1f))
    }

    @Test
    fun secondPigmentAtZeroRatioIsReturnedExactly() {
        assertEquals(0xFF0000FF.toInt(), PigmentMixer.mix("#FF0000", "#0000FF", 0f))
    }

    @Test
    fun ratioIsClampedToValidRange() {
        assertEquals(
            PigmentMixer.mix("#FF0000", "#0000FF", 1f),
            PigmentMixer.mix("#FF0000", "#0000FF", 2f)
        )
        assertEquals(
            PigmentMixer.mix("#FF0000", "#0000FF", 0f),
            PigmentMixer.mix("#FF0000", "#0000FF", -1f)
        )
    }

    @Test
    fun invalidPigmentHexIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PigmentMixer.mix("red", "#0000FF", 0.5f)
        }
    }
}
