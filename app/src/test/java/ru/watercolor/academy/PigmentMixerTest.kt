package ru.watercolor.academy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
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
    fun threePigmentsCanBeMixedUsingRelativeParts() {
        val two = PigmentMixer.mixMany(
            listOf(
                PigmentMixer.Component("#FF0000", 1f),
                PigmentMixer.Component("#0000FF", 1f)
            )
        )
        val three = PigmentMixer.mixMany(
            listOf(
                PigmentMixer.Component("#FF0000", 1f),
                PigmentMixer.Component("#0000FF", 1f),
                PigmentMixer.Component("#FFFF00", 1f)
            )
        )
        assertTrue(two != three)
    }

    @Test
    fun zeroWaterKeepsPigmentMixtureAndFullDilutionBecomesWhite() {
        val components = listOf(
            PigmentMixer.Component("#9D294B", 2f),
            PigmentMixer.Component("#344A9A", 1f),
            PigmentMixer.Component("#B9823B", 1f)
        )
        assertEquals(PigmentMixer.mixMany(components, 0f), PigmentMixer.mixMany(components, -1f))
        assertEquals(0xFFFFFFFF.toInt(), PigmentMixer.mixMany(components, 1f))
    }

    @Test
    fun relativePartsAreNormalized() {
        val oneToTwo = PigmentMixer.mixMany(
            listOf(PigmentMixer.Component("#F3D34A", 1f), PigmentMixer.Component("#344A9A", 2f))
        )
        val twoToFour = PigmentMixer.mixMany(
            listOf(PigmentMixer.Component("#F3D34A", 2f), PigmentMixer.Component("#344A9A", 4f))
        )
        assertEquals(oneToTwo, twoToFour)
    }

    @Test
    fun invalidMultiPigmentWeightsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PigmentMixer.mixMany(listOf(PigmentMixer.Component("#F3D34A", 0f)))
        }
        assertThrows(IllegalArgumentException::class.java) {
            PigmentMixer.mixMany(listOf(PigmentMixer.Component("#F3D34A", -1f)))
        }
    }

    @Test
    fun pigmentCatalogueContainsUsableNamesAndProperties() {
        assertTrue(PigmentMixer.pigments.size >= 8)
        PigmentMixer.pigments.forEach { pigment ->
            assertTrue(pigment.name.isNotBlank())
            assertTrue(pigment.transparency.isNotBlank())
            assertTrue(pigment.granulation.isNotBlank())
            assertTrue(pigment.staining.isNotBlank())
        }
    }

    @Test
    fun invalidPigmentHexIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            PigmentMixer.mix("red", "#0000FF", 0.5f)
        }
    }
}
